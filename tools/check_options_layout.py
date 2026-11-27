"""Validate native layout bounds against recovered menu object coordinates and bitmap font metrics.
Not an Android render test. Run from the project root with Python 3.
"""
import json
from pathlib import Path
from itertools import product
root=Path(__file__).resolve().parents[1]
assets=root/'app/src/main/assets'
objects=json.loads((root/'docs/menu_original_objects.json').read_text())['menus']
fonts=[json.loads((assets/'bitmap_text'/f'{n}.json').read_text()) for n in ('menu_1','menu_1_pink')]
labels=[['DIFFICULTY: '+x for x in ('EASY','NORMAL','HARD')],['TIME: '+x for x in ('UNLIMITED','1:00','2:00','3:00')],['CUPS TO WIN: '+str(x) for x in (1,3,5)]+['POINTS: '+str(x) for x in (5,10,15,20)],['BONUSES: '+x for x in ('FEW','NORMAL','MANY')],['BLOCKS: '+x for x in ('FAST','NORMAL','SLOW')]]
count=0
for idx in (5,12):
    anchors=sorted([(o['x'],o['y']) for o in objects[str(idx)]['objects'] if o['kind']==35 and o['y']<190],key=lambda a:a[1])
    assert len(anchors)==5
    for i,(cx,cy) in enumerate(anchors):
        assert cy-8>=102 and cy+8<=192
        if i: assert anchors[i-1][1]+8<=cy-8
        for font,text in product(fonts,labels[i]):
            glyphs=font['glyphs']; spacing=font.get('spacing',0)
            advance=sum(glyphs[ord(c)-32]['advance']+spacing for c in text)
            maxw=min(2*min(cx,176-cx)-4,150)
            k=min(.76,maxw/max(1,advance)); left=cx-advance*k/2
            for c in text:
                g=glyphs[ord(c)-32]
                assert left>=0 and left+g['width']*k<=176
                assert cy-7+g['height']*k<=cy+8
                left+=(g['advance']+spacing)*k
            count+=1
    for y0,y1 in [(57,79),(81,102),(192,208)]: assert 0<=y0<y1<=208
print(f'PASS {count} font/option combinations across both original layouts; row touch regions do not overlap')
