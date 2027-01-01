#!/usr/bin/env bash
# الاستخدام: ضع فيديوك باسم input.mp4 بجانب هذا السكربت ثم شغّله من جذر المشروع.
# ينتج فيديو صامتاً قصيراً؛ جرّب المقطع الناتج واضبط نقطة البداية إذا لم تكن الحلقة سلسة.
set -euo pipefail
input="${1:-input.mp4}"
output="app/src/main/res/raw/character_loop.mp4"
mkdir -p "$(dirname "$output")"
ffmpeg -y -i "$input" -an -vf "loop=loop=-1:size=250,trim=duration=8" -c:v libx264 -pix_fmt yuv420p -movflags +faststart "$output"

# نسخة مربعة اختيارية للقص من الوسط:
# ffmpeg -y -i "$input" -an -vf "crop='min(iw,ih)':'min(iw,ih)',scale=720:720,loop=loop=-1:size=250,trim=duration=8" -c:v libx264 -pix_fmt yuv420p -movflags +faststart app/src/main/res/raw/character_loop_square.mp4
