#!/bin/sh
# Regenerates src/*.html and renders out/*.png (feature 1024x500, og 1200x630 also copied to site/img/og.png, screenshots 1080x1920, 24-bit). `python3 build.py og` builds only the og card..
cd "$(dirname "$0")" && python3 build.py && echo rendered: && ls out
