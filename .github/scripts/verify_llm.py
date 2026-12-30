"""Verify the LLM regression or diagnostic reports from one clean Actions job."""
import os
import xml.etree.ElementTree as ET
from pathlib import Path

REPORTS = Path("openjpa-kernel/target/surefire-reports")
RS = "org.apache.openjpa.kernel.ResultShapeLLM"
IH = "org.apache.openjpa.util.ImplHelperLLM"
L1, L2, L3, L4 = "DocumentationZeroShotTest", "SourceCodeZeroShotTest", "FewShotTest", "GuidedToTTest"
REGRESSIONS = {
    "ResultShape": {RS + L1: 13, RS + L2: 26, RS + L3: 24, RS + L4: 25},
    "ImplHelper": {IH + L1: 28, IH + L2: 45, IH + L3: 47, IH + L4: 40},
}

ASSERTION = "org.opentest4j.AssertionFailedError"
MOCKITO = "Argument(s) are different! Wanted"
TRUE_FALSE = ("failure", ASSERTION, "expected: <true> but was: <false>")


def alias(expected, actual):
    return ("failure", ASSERTION, f"array contents differ at index [0], expected: <{expected}> but was: <{actual}>")


def primitive(name):
    return ("error", "java.lang.UnsupportedOperationException", f"Can not add/nest shape to primitive shape {name}")


# Keep the nested class in the key: Surefire groups its cases under the outer XML file.
DIAGNOSTICS = {
    RS + L1: {
        "explicitCompoundStrategyReceivesValuesTypesAndAliasesInOrder": alias("label", "null"),
        "classBasedNestReturnsNewChildAndSeparatesDirectFromFlattenedTypes": primitive("Object[]"),
        "existingShapeCanBeNestedAndThenExtendedToAnotherLevel": TRUE_FALSE,
        "sharedChildTracksBothImmediateParentsWithoutMakingThemAncestorsOfEachOther": TRUE_FALSE,
        "mapPackingUsesAliasesAsKeys": ("failure", ASSERTION, "expected: <{color=blue, quantity=12}> but was: <{null=12}>"),
        "nestedPackingConsumesExactlyTheInputsForEachChildAndResumesAtNextSibling": primitive("Entry"),
    },
    RS + L4 + "$Specification": {
        "classBasedNestCreatesAndReturnsACompoundChildWithTheSpecifiedArguments": primitive("Row"),
        "classBasedNestAlsoAcceptsNoArgumentClasses": primitive("String"),
        "isParentRecognizesTheGivenParentAndGrandparentOfTheReceiver": TRUE_FALSE,
        "packKeepsEachAliasAlignedWithItsOwnValue": alias("name", "quantity"),
        "packUsesParallelAliasesForChildrenAddedByType": alias("product", "null"),
    },
    IH + L1: {
        "forceLoadAllIncludesFieldsOutsideTheFetchGroup": TRUE_FALSE,
    },
    IH + L4 + "$BulkLoading": {
        "forceAllIncludesFieldsExcludedByTheCurrentFetchConfiguration": (
            "failure", MOCKITO, "storeManager.load(", "{1, 4, 70}", "{1}", "ImplHelper.loadAll("),
    },
    IH + L4 + "$ValueGeneration": {
        "fieldSequenceReceivesNullClassBecauseItIsNotADatastoreIdentitySequence": (
            "failure", MOCKITO, "seq.next(", "null", "Mock for ClassMetaData", "ImplHelper.generateValue("),
    },
}


def matches(method, problem, signature):
    tag, kind, expected, *extra = signature
    if problem.tag != tag or problem.get("type") != kind:
        return False
    message = problem.get("message", "")
    if kind == MOCKITO:
        # Match both sides of the comparison independently of mock hashes and line numbers.
        wanted, actual, origin = extra
        before, separator, after = message.partition("Actual invocations have different arguments:")
        return bool(separator and expected in before and wanted in before
                    and expected in after and actual in after and origin in after)
    if method == "mapPackingUsesAliasesAsKeys":
        # Map.of has no iteration order guarantee.
        message = message.replace("expected: <{quantity=12, color=blue}>", "expected: <{color=blue, quantity=12}>")
    if tag == "error":
        frames = [line.strip() for line in (problem.text or "").splitlines()
                  if line.strip().startswith("at org.apache.openjpa.kernel.ResultShape.")]
        if not frames or not frames[0].startswith("at org.apache.openjpa.kernel.ResultShape.assertNotPrimitive("):
            return False
    return message == expected


def verify(group, out):
    diagnostics = group == "diagnostics"
    if diagnostics != (os.environ["MONITOR"] == "true"):
        raise SystemExit("Incorrect Maven failure policy for this LLM job")
    if diagnostics:
        counts = {}
        for name, methods in DIAGNOSTICS.items():
            outer = name.split("$")[0]
            counts[outer] = counts.get(outer, 0) + len(methods)
    else:
        counts = REGRESSIONS[group]

    reports = {p.stem[5:]: p for p in REPORTS.glob("TEST-*LLM*Test.xml")}
    if reports.keys() != counts.keys():
        raise SystemExit(f"Missing or unexpected LLM reports: {sorted(reports.keys() ^ counts.keys())}")

    total = failures = errors = 0
    for name, count in counts.items():
        root = ET.parse(reports[name]).getroot()
        cases = root.findall("testcase")
        if root.get("name") != name or len(cases) != count or int(root.attrib["tests"]) != count:
            raise SystemExit(f"Expected {count} tests in {name}")
        for tag, counter in (("failure", "failures"), ("error", "errors"), ("skipped", "skipped")):
            if int(root.attrib[counter]) != len(root.findall("testcase/" + tag)):
                raise SystemExit(f"Inconsistent {counter} count in {name}")
        seen = set()
        for case in cases:
            owner, method = case.attrib["classname"], case.attrib["name"]
            if owner.split("$")[0] != name or not method or (owner, method) in seen:
                raise SystemExit(f"Wrong or duplicate test in {name}: {owner}.{method}")
            seen.add((owner, method))
            signature = DIAGNOSTICS.get(owner, {}).get(method)
            if diagnostics != bool(signature) or case.find("skipped") is not None:
                raise SystemExit(f"Unexpected selection or skipped test: {owner}.{method}")
            problems = case.findall("failure") + case.findall("error")
            if problems and (not diagnostics or len(problems) != 1 or not matches(method, problems[0], signature)):
                raise SystemExit(f"Unexpected failure or error: {owner}.{method}")
            if diagnostics:
                if problems:
                    print(f"::warning::{method} reproduced the known {problems[0].tag}.")
                else:
                    print(f"::notice::{method} passed. Review its diagnostic tag.")
                    print(f"- {method} passed. Review its diagnostic tag.", file=out)
        total += count
        failures += int(root.attrib["failures"])
        errors += int(root.attrib["errors"])
        print(f"- {name.rsplit('.', 1)[1]}: {count} executed", file=out)

    summary = f"LLM {group}: {total} executed, 0 skipped, {failures} failed, {errors} errors"
    print(summary)
    print(summary, file=out)


if __name__ == "__main__":
    with open(os.environ["GITHUB_STEP_SUMMARY"], "a", encoding="utf-8") as output:
        verify(os.environ["LLM"], output)
