#!/usr/bin/env python3
"""Builds res/drawable-nodpi/widget_preview.png (widget picker image before Android 12)
from the Paparazzi black/white snapshot pair, recovering exact alpha by difference matting.
Run after ./gradlew recordPaparazziDebug."""
import os
from PIL import Image

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
SNAP = os.path.join(ROOT, "app/src/test/snapshots/images/dev.instrument.search_WidgetSnapshotTest_pickerPreview_on{}.png")
b = Image.open(SNAP.format("Black")).convert("RGB")
w = Image.open(SNAP.format("White")).convert("RGB")
out = Image.new("RGBA", b.size)
bp, wp, op = b.load(), w.load(), out.load()
for y in range(b.size[1]):
    for x in range(b.size[0]):
        bk, wh = bp[x, y], wp[x, y]
        a = 255 - round(sum(wh[i] - bk[i] for i in range(3)) / 3)
        a = max(0, min(255, a))
        op[x, y] = (0, 0, 0, 0) if a == 0 else tuple(min(255, round(bk[i] * 255 / a)) for i in range(3)) + (a,)
out = out.crop(out.getbbox())
dst = os.path.join(ROOT, "app/src/main/res/drawable-nodpi/widget_preview.png")
os.makedirs(os.path.dirname(dst), exist_ok=True)
out.save(dst, optimize=True)
print(dst, out.size)
