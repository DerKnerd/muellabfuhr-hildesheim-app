#!/usr/bin/env python3

import json
import subprocess
import sys
import xml.etree.ElementTree as ET
from pathlib import Path


def descendants(node):
    for child in node.get("children", []):
        yield child
        yield from descendants(child)


def test_cases(nodes, parents=()):
    for node in nodes:
        node_type = node.get("nodeType")
        ancestors = parents + (node,)
        if node_type == "Test Case":
            yield node, ancestors[:-1]
        else:
            yield from test_cases(node.get("children", []), ancestors)


def case_result(node):
    results = [node.get("result", "unknown")]
    for child in descendants(node):
        results.append(child.get("result", "unknown"))

    if "Failed" in results:
        return "Failed"
    if "Skipped" in results:
        return "Skipped"
    if "Passed" in results or "Expected Failure" in results:
        return "Passed"
    return "Failed"


def failure_details(node):
    messages = []
    for child in descendants(node):
        if child.get("nodeType") == "Failure Message":
            detail = child.get("details") or child.get("name")
            if detail:
                messages.append(detail)
    if not messages and node.get("details"):
        messages.append(node["details"])
    return "\n".join(messages) or "Test failed; see the attached Xcode result bundle."


def add_result_bundle(root, result_path):
    command = [
        "xcrun",
        "xcresulttool",
        "get",
        "test-results",
        "tests",
        "--path",
        str(result_path),
        "--compact",
    ]
    output = subprocess.run(command, check=True, capture_output=True, text=True)
    data = json.loads(output.stdout)
    return add_result_bundle_from_data(root, data, result_path)


def add_result_bundle_from_data(root, data, result_path):
    result_path = Path(result_path)
    devices = data.get("devices", [])
    device_name = devices[0].get("deviceName") if devices else result_path.stem
    suite = ET.SubElement(root, "testsuite", name=f"iOS E2E on {device_name}")
    totals = {"tests": 0, "failures": 0, "skipped": 0, "time": 0.0}

    for node, ancestors in test_cases(data.get("testNodes", [])):
        result = case_result(node)
        duration = float(node.get("durationInSeconds", 0) or 0)
        class_names = [
            ancestor.get("name", "")
            for ancestor in ancestors
            if ancestor.get("nodeType") in ("UI test bundle", "Test Suite")
        ]
        testcase = ET.SubElement(
            suite,
            "testcase",
            name=node.get("name", "Unnamed test"),
            classname=".".join(class_names) or "iosAppUITests",
            time=f"{duration:.3f}",
        )
        totals["tests"] += 1
        totals["time"] += duration

        if result == "Skipped":
            ET.SubElement(testcase, "skipped", message=node.get("details", "Test skipped"))
            totals["skipped"] += 1
        elif result == "Failed":
            failure = ET.SubElement(testcase, "failure", message="Test failed", type="XCTestFailure")
            failure.text = failure_details(node)
            totals["failures"] += 1

    suite.attrib.update(
        tests=str(totals["tests"]),
        failures=str(totals["failures"]),
        skipped=str(totals["skipped"]),
        errors="0",
        time=f"{totals['time']:.3f}",
    )
    return totals


def main(argv):
    if len(argv) != 3:
        print(f"Usage: {Path(argv[0]).name} RESULTS_DIR OUTPUT_XML", file=sys.stderr)
        return 2

    results_dir = Path(argv[1])
    output_path = Path(argv[2])
    root = ET.Element("testsuites")
    totals = {"tests": 0, "failures": 0, "skipped": 0, "time": 0.0}

    for result_path in sorted(results_dir.glob("*.xcresult")):
        bundle_totals = add_result_bundle(root, result_path)
        for key in totals:
            totals[key] += bundle_totals[key]

    root.attrib.update(
        tests=str(totals["tests"]),
        failures=str(totals["failures"]),
        skipped=str(totals["skipped"]),
        time=f"{totals['time']:.3f}",
    )
    output_path.parent.mkdir(parents=True, exist_ok=True)
    ET.ElementTree(root).write(output_path, encoding="utf-8", xml_declaration=True)
    print(f"Wrote {totals['tests']} tests to {output_path}")
    return 0


if __name__ == "__main__":
    sys.exit(main(sys.argv))