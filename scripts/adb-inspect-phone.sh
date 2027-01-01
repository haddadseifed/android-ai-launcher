#!/usr/bin/env bash
set -uo pipefail
date_tag="$(date +%Y-%m-%d_%H-%M-%S)"
report="phone-inspection-report-${date_tag}.txt"
if ! command -v adb >/dev/null 2>&1; then
  echo "ADB is not installed or not on PATH. Install Android platform-tools first. / أداة ADB غير مثبتة أو غير موجودة في PATH." >&2
  exit 1
fi
devices="$(adb devices 2>&1)"
if ! printf '%s\n' "$devices" | awk 'NR>1 && $2=="device" {found=1} END {exit !found}'; then
  printf 'No authorized phone is connected. Connect by USB, enable USB debugging, and accept the prompt. / لا يوجد هاتف متصل ومصرح به. وصّل الهاتف عبر USB وفعّل تصحيح USB ووافق على رسالة السماح.\n\n%s\n' "$devices" | tee "$report"
  echo "Report saved: $report"
  exit 0
fi
{
  echo "NotDollar AI Launcher — Phone Inspection Report"
  echo "Date: $(date -Is)"
  echo
  echo "## adb devices"; printf '%s\n' "$devices"
  echo; echo "## Device properties"
  for prop in ro.product.model ro.product.manufacturer ro.build.version.release ro.build.version.sdk; do
    printf '%s: ' "$prop"; adb shell getprop "$prop" 2>&1
  done
  echo; echo "## Battery"; adb shell dumpsys battery 2>&1
  echo; echo "## User-installed packages"; adb shell pm list packages -3 2>&1
  echo; echo "## System packages (first 30)"; adb shell pm list packages -s 2>&1 | head -30
  echo; echo "## Disk space"; adb shell df -h 2>&1
  echo; echo "## Memory info"; adb shell dumpsys meminfo 2>&1
  echo; echo "## Screen size"; adb shell wm size 2>&1
  echo; echo "## Enabled accessibility services"; adb shell settings get secure enabled_accessibility_services 2>&1
} | tee "$report"
echo "Report saved: $report"
