#!/bin/sh
# Regenerates src/*.html and renders out/*.png (feature 1024x500, screenshots 1080x1920, 24-bit).
cd "$(dirname "$0")" && python3 build.py && echo rendered: && ls out
