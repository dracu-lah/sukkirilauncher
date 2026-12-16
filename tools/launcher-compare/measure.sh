#!/usr/bin/env bash
# Measure launcher RAM (TOTAL PSS) and cold start on a connected device. Writes results.tsv.
# Usage: tools/launcher-compare/measure.sh [out.tsv]     (set ANDROID_SERIAL to pick a device)
# Sukkiri (app.sukkiri) is measured first. If it is not installed, set SUKKIRI_APK=/path/to/apk.
# Cold start is the median of 5; pss_kb_launch is the median of 5 samples, 3 s after each cold start.
# Only packages this script installed are uninstalled; the previous HOME app is restored on exit.
set -u
HERE=$(cd "$(dirname "$0")" && pwd)
OUT=${1:-$HERE/results.tsv}
ADB=(adb ${ANDROID_SERIAL:+-s "$ANDROID_SERIAL"})
HOME_ROLE=android.app.role.HOME
SUKKIRI_PKG=app.sukkiri
sh() { "${ADB[@]}" shell "$@" </dev/null | tr -d '\r'; }

installed_here=()
TMP=$(mktemp -d)
prev_home=$(sh cmd role get-role-holders "$HOME_ROLE" | head -n1 | tr -d '[:space:]')
echo "previous HOME holder: ${prev_home:-none}" >&2

restore() {
  if [ -n "$prev_home" ]; then
    sh cmd role add-role-holder "$HOME_ROLE" "$prev_home" 0 >/dev/null
  fi
  for p in "${installed_here[@]:-}"; do
    [ -n "$p" ] && "${ADB[@]}" uninstall "$p" </dev/null >/dev/null 2>&1
  done
  sh input keyevent KEYCODE_HOME >/dev/null
}
trap 'restore; rm -rf "$TMP"' EXIT
trap 'exit 130' INT TERM HUP

is_installed() { sh pm list packages "$1" | grep -qx "package:$1"; }

# The first dumpsys meminfo call on a fresh process reads a transient (about 55 MB for Sukkiri, 20-30 MB high for
# the others) that the call itself provokes and that is gone on the next call. So every sample is the SECOND read.
pss() { sh dumpsys meminfo "$1" >/dev/null; sh dumpsys meminfo "$1" | awk '/^ *TOTAL/ { for (i = 2; i <= NF; i++) if ($i ~ /^[0-9]+$/) { print $i; exit } }'; }

median3() { printf '%s\n' "$@" | sort -n | sed -n 2p; }
median() { printf '%s\n' "$@" | sort -n | awk '{a[NR]=$1} END{print a[int((NR+1)/2)]}'; }

measure() { # slug name pkg apk
  local slug=$1 pkg=$3 apk=$4 pre=0
  if is_installed "$pkg"; then pre=1
  elif [ -n "$apk" ] && [ -f "$apk" ]; then
    "${ADB[@]}" install -r "$apk" </dev/null >/dev/null 2>&1 || { echo "install failed: $pkg" >&2; return; }
    installed_here+=("$pkg")
  else echo "skip $pkg: not installed and no APK" >&2; return; fi
  sh cmd role add-role-holder "$HOME_ROLE" "$pkg" 0 >/dev/null
  sh input keyevent KEYCODE_HOME; sleep 10
  local a b c; a=$(pss "$pkg"); sleep 5; b=$(pss "$pkg"); sleep 5; c=$(pss "$pkg")
  local med; med=$(median3 "$a" "$b" "$c")
  # installed size: size of the app's code directory (empty when the shell user cannot read it)
  local codedir kb=""
  codedir=$(sh pm path "$pkg" | head -n1 | sed 's/^package://; s#/[^/]*$##')
  local apkb=0 ap
  for ap in $(sh pm path "$pkg" | sed 's/^package://'); do apkb=$(( apkb + $(sh stat -c%s "$ap" 2>/dev/null || echo 0) )); done
  [ -n "$codedir" ] && kb=$(sh du -sk "$codedir" 2>/dev/null | awk '{print $1}')
  # cold start x5: stop the app, start the HOME intent, record am's TotalTime and wall time.
  # The launch PSS is sampled 3 s after am start returns, after each of the 5 cold starts (median).
  local i t0 t1 tot lpss="" tots=() walls=() lpsss=()
  for i in 1 2 3 4 5; do
    sh am start -W -n com.android.settings/.Settings >/dev/null; sleep 2   # another app in front, so HOME really cold-starts
    sh am force-stop "$pkg"; sleep 3
    t0=$(date +%s%N)
    tot=$(sh am start -W -a android.intent.action.MAIN -c android.intent.category.HOME | awk '/TotalTime/ {print $2}')
    t1=$(date +%s%N)
    tots+=("${tot:-0}"); walls+=("$(( (t1 - t0) / 1000000 ))")
    sleep 3; lpsss+=("$(pss "$pkg")")   # PSS 3 s after every cold start
  done
  lpss=$(median "${lpsss[@]}")
  tot=$(median "${tots[@]}"); local wall; wall=$(median "${walls[@]}")
  printf '%s\t%s\t%s\t%s\t%s\t%s\t%s\t%s\t%s\n' "$slug" "$pkg" "$a" "$b" "$c" "$med" "${tot:-}" "$wall" "${lpss:-}" >"$TMP/row.$slug"
  printf '%s\t%s\t%s\n' "$slug" "${kb:-}" "$apkb" >>"$TMP/sizes"
  echo "$slug pss_kb=$a/$b/$c cold_ms=${tot:-?}" >&2
}

: >"$TMP/sizes"
measure sukkiri Sukkiri "$SUKKIRI_PKG" "${SUKKIRI_APK:-}"
while IFS=$'\t' read -r slug name pkg ver lic apk bytes icon src inet fd; do
  [ "$slug" = slug ] && continue
  measure "$slug" "$name" "$pkg" "$apk"
done <"$HERE/launchers.tsv"

model=$(sh getprop ro.product.model); rel=$(sh getprop ro.build.version.release); sdk=$(sh getprop ro.build.version.sdk)
{
  printf 'slug\tpackage\tpss_kb_1\tpss_kb_2\tpss_kb_3\tpss_kb_median\tcold_start_ms_am\tcold_start_ms_wall\tpss_kb_launch\tinstalled_kb\tapk_bytes\tdevice\tandroid\tsdk\tdate\n'
  for f in "$TMP"/row.*; do
    [ -f "$f" ] || continue
    s=${f##*/row.}; kb=$(awk -F'\t' -v s="$s" '$1==s {print $2}' "$TMP/sizes"); ab=$(awk -F'\t' -v s="$s" '$1==s {print $3}' "$TMP/sizes")
    awk -F'\t' -v kb="$kb" -v ab="$ab" -v m="$model" -v r="$rel" -v k="$sdk" -v d="$(date +%F)" 'BEGIN{OFS="\t"} {print $1,$2,$3,$4,$5,$6,$7,$8,$9,kb,ab,m,r,k,d}' "$f"
    rm -f "$f"
  done
} >"$OUT"
rm -f "$TMP/sizes"
echo "wrote $OUT" >&2
