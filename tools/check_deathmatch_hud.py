"""Validate the native geometry and available glyphs for the v0.41 Deathmatch HUD.
This is a geometry/asset check, not an Android render test."""
import json
from pathlib import Path
from itertools import product
root=Path(__file__).resolve().parents[1]
assets=root/'app/src/main/assets'
meta=json.loads((assets/'anim/meta.json').read_text())
for name,size in [('hud_cup',(8,8)),('hud_team_panel',(40,8)),('hud_timer',(40,12))]:
    assert (meta[name]['w'],meta[name]['h'])==size
assert meta['hud_cup']['frames']>=2
font=json.loads((assets/'bitmap_text/game_0.json').read_text())
def bounds(text, center, scale, maxw, font):
    glyphs=[font['glyphs'][ord(c)-32] for c in text]
    advances=[g['advance']+font.get('spacing',0) for g in glyphs]
    k=min(scale,maxw/max(1,sum(advances)))
    left=center-sum(advances)*k/2
    result=[left]
    for g,a in zip(glyphs,advances):
        result.append(left+g['width']*k); left+=a*k
    return min(result),max(result)
count=0
for n,cups in product((2,3,4),(1,3,5)):
    centers=[22+132*i/(n-1) for i in range(n)]
    assert all(20<=x<=156 for x in centers)
    assert all(b-a>=40 for a,b in zip(centers,centers[1:]))
    for i,x in enumerate(centers):
        for txt,k,w in [('Player1' if i==0 else f'Bot{i}',.85,39),('-999',1,40),('999',1,40)]:
            l,r=bounds(txt,x,k,w,font)
            assert x-20<=l<=r<=x+20, (txt,l,r,x)
        first=x-(cups-1)*4
        assert first-4>=x-20 and first+(cups-1)*8+4<=x+20
    count+=1
for points,cups in product((5,10,15,20),(1,3,5)):
    for name in ('menu_1','menu_1_pink'):
        f=json.loads((assets/'bitmap_text'/f'{name}.json').read_text())
        for text,x,lo,hi in [(f'POINTS: {points}',44,0,88),(f'CUPS: {cups}',132,88,176)]:
            l,r=bounds(text,x,.76,82,f); assert lo<=l<=r<=hi
print(f'PASS {count} HUD geometries with 2–4 players and 1/3/5 cups; 24 split-setting font combinations')
