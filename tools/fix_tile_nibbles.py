"""One-time migration from v0.16 tilesets. Run only on original high-nibble-first PNGs.
Each PNG already has its palette/alpha applied. Swapping adjacent RGBA pixels
is equivalent to decoding each packed byte low nibble first. Never run twice.
"""
from pathlib import Path
from PIL import Image
import argparse
p=argparse.ArgumentParser();p.add_argument('--input-dir',type=Path,required=True);p.add_argument('--output-dir',type=Path,required=True);args=p.parse_args()
assert args.input_dir.resolve()!=args.output_dir.resolve(), 'Use separate input and output directories'
args.output_dir.mkdir(parents=True,exist_ok=True)
for name in ('tiles_menu.png','tiles_arena.png'):
    im=Image.open(args.input_dir/name).convert('RGBA'); w,h=im.size
    assert w%8==h%8==0
    pixels=im.load(); out=Image.new('RGBA',im.size); dst=out.load()
    for y in range(h):
        for x in range(w): dst[x,y]=pixels[x^1,y]
    out.save(args.output_dir/name)
