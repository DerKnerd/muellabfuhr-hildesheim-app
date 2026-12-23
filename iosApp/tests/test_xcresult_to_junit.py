import importlib.util
import unittest
from pathlib import Path
from xml.etree import ElementTree as ET


MODULE_PATH = Path(__file__).parents[1] / "xcresult_to_junit.py"
SPEC = importlib.util.spec_from_file_location("xcresult_to_junit", MODULE_PATH)
converter = importlib.util.module_from_spec(SPEC)
SPEC.loader.exec_module(converter)


class XcresultToJunitTests(unittest.TestCase):
    def test_test_cases_generate_pass_failure_and_skip_entries(self):
        data = {
            "devices": [{"deviceName": "iPhone Test"}],
            "testNodes": [
                {
                    "nodeType": "UI test bundle",
                    "name": "iosAppUITests.xctest",
                    "children": [
                        {
                            "nodeType": "Test Suite",
                            "name": "LovingReaperAppUITests",
                            "children": [
                                {
                                    "nodeType": "Test Case",
                                    "name": "testPass",
                                    "result": "Passed",
                                    "durationInSeconds": 1.25,
                                },
                                {
                                    "nodeType": "Test Case",
                                    "name": "testFail",
                                    "result": "Failed",
                                    "children": [
                                        {
                                            "nodeType": "Failure Message",
                                            "name": "Assertion failed",
                                            "details": "Expected screen to load",
                                        }
                                    ],
                                },
                                {"nodeType": "Test Case", "name": "testSkip", "result": "Skipped"},
                            ],
                        }
                    ],
                }
            ],
        }
        root = ET.Element("testsuites")

        totals = converter.add_result_bundle_from_data(root, data, "iPhone-Test.xcresult")

        suite = root.find("testsuite")
        cases = suite.findall("testcase")
        self.assertEqual(totals, {"tests": 3, "failures": 1, "skipped": 1, "time": 1.25})
        self.assertEqual(suite.get("name"), "iOS E2E on iPhone Test")
        self.assertEqual(cases[1].find("failure").text, "Expected screen to load")
        self.assertIsNotNone(cases[2].find("skipped"))
        self.assertEqual(cases[0].get("classname"), "iosAppUITests.xctest.LovingReaperAppUITests")


if __name__ == "__main__":
    unittest.main()