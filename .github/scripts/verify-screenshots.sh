#!/usr/bin/env bash
# Copy screenshots captured on the emulator into docs/screenshots and verify
# that this run produced a complete set. Invoked from the screenshots workflow.
set -euo pipefail

has_coui="${1:-false}"

mkdir -p docs/screenshots

# Failure evidence screenshots (fail_*.png) only go to the artifact, never docs.
for png in build/screenshots/*.png; do
  [ -e "$png" ] || continue
  case "$(basename "$png")" in
    fail_*) echo "跳过失败取证图: $(basename "$png")" ;;
    *) cp "$png" docs/screenshots/ ;;
  esac
done

ls -l build/screenshots || true
if [ -z "$(find build/screenshots -name '*.png' -type f -print -quit)" ]; then
  echo "::error::没有拿到任何截图，对照上面的 ls 与 logcat 判断是没跑起来还是没落盘"
  exit 1
fi
echo "本轮拉到 $(find build/screenshots -name '*.png' -type f | wc -l) 张"

# Verification is based on this run's build/screenshots, not on possibly stale
# images already in docs/. A ref with COUI must produce the complete 44-image set
# (four engines × light/dark × home/locks/lock_detail/unlock_records/settings,
# plus COUI's about page).
if [ "${has_coui}" = "true" ]; then
  missing=""
  for prefix in miuix_light miuix_dark material_light material_dark; do
    for page in home locks lock_detail unlock_records settings; do
      [ -f "build/screenshots/${prefix}_${page}.png" ] || missing="${missing} ${prefix}_${page}.png"
    done
  done
  for prefix in coui_light coui_dark coui_itos_light coui_itos_dark; do
    for page in home locks lock_detail unlock_records settings about; do
      [ -f "build/screenshots/${prefix}_${page}.png" ] || missing="${missing} ${prefix}_${page}.png"
    done
  done
  if [ -n "${missing}" ]; then
    echo "::error::该 ref 已包含 COUI，但本轮缺少截图:${missing}（见 instrumentation.log 与 artifact）"
    exit 1
  fi
  echo "四引擎截图齐全：44 张（Material/Miuix 各 10 张，COUI-suqi8 与 COUI-ItosEO 各 12 张）"
else
  echo "该 ref 不含 COUI（UiMode.kt 没有 Coui(\"coui\")），跳过 COUI 截图校验"
fi
