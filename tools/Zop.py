#!/usr/bin/env python3
"""Rewrite a zip with zopfli-compressed deflate entries (smaller than 7z). usage: Zop.py in.zip out.zip [iterations]
Needs the zopfli python package (pip install zopfli, or put it on PYTHONPATH). Stored entries stay stored."""
import struct, sys, zipfile, zlib
from zopfli.zlib import compress

src, dst = sys.argv[1], sys.argv[2]
it = int(sys.argv[3]) if len(sys.argv) > 3 else 300
out = open(dst, 'wb'); cd = b''; n = 0
for i in zipfile.ZipFile(src).infolist():
    data = zipfile.ZipFile(src).read(i.filename)
    comp, m = data, 0
    if i.compress_type and data:
        z = compress(data, numiterations=it, blocksplitting=True)[2:-4]
        if len(z) < len(data): comp, m = z, 8
    off = out.tell(); name = i.filename.encode(); crc = zlib.crc32(data) & 0xffffffff
    out.write(struct.pack('<IHHHHHIIIHH', 0x04034b50, 20, 0, m, 0, 0x21, crc, len(comp), len(data), len(name), 0) + name + comp)
    cd += struct.pack('<IHHHHHHIIIHHHHHII', 0x02014b50, 20, 20, 0, m, 0, 0x21, crc, len(comp), len(data), len(name), 0, 0, 0, 0, 0, off) + name
    n += 1
co = out.tell(); out.write(cd)
out.write(struct.pack('<IHHHHIIH', 0x06054b50, 0, 0, n, n, len(cd), co, 0))
