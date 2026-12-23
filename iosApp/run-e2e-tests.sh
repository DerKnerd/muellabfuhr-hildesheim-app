#!/bin/bash
set -euo pipefail

project_root="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
timestamp="$(date +%Y%m%d-%H%M%S)-$$"
results_dir="$project_root/iosApp/build/e2e-results/$timestamp"
report_dir="$project_root/iosApp/build/e2e-reports"
report_path="$report_dir/junit.xml"
derived_data_dir="$project_root/iosApp/build/e2e-derived-data"

mkdir -p "$results_dir"
mkdir -p "$report_dir"
rm -f "$report_path"

test_status=0

for device in "iPhone Duo" "iPhone 18 Pro" "iPad Pro 11-inch (M5)"; do
    result_name="${device// /-}"
    echo "Running iOS UI tests on $device"
    if ! xcodebuild test \
        -project "$project_root/iosApp/iosApp.xcodeproj" \
        -scheme iOSE2E \
        -destination "platform=iOS Simulator,name=$device,OS=latest" \
        -derivedDataPath "$derived_data_dir" \
        -resultBundlePath "$results_dir/$result_name.xcresult" \
        -parallel-testing-enabled NO \
        CODE_SIGNING_ALLOWED=NO; then
        test_status=1
    fi
done

if ! python3 "$project_root/iosApp/xcresult_to_junit.py" "$results_dir" "$report_path"; then
    echo "Failed to create the GitLab JUnit report" >&2
    exit 1
fi

echo "Test results: $results_dir"
echo "GitLab JUnit report: $report_path"
exit "$test_status"