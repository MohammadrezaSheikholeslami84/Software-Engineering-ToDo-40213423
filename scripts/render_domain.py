"""Generate one independent, editable SVG per domain scenario.
Each actor is drawn once; each step has its own document work object.
"""
import json
from pathlib import Path
from xml.sax.saxutils import escape
root=Path(__file__).resolve().parents[1]
folder=root/'docs/domain'
for s in json.loads((folder/'stories.json').read_text()):
    steps=s['steps']; h=100+len(steps)*96
    def t(x,y,txt,size=16,weight='normal'):
        return f'<text x="{x}" y="{y}" text-anchor="middle" font-family="DejaVu Sans" font-size="{size}" font-weight="{weight}" fill="#15283a">{escape(txt)}</text>'
    out=[f'<svg xmlns="http://www.w3.org/2000/svg" width="1000" height="{h}" viewBox="0 0 1000 {h}"><defs><marker id="arrow" markerWidth="8" markerHeight="8" refX="7" refY="3" orient="auto"><path d="M0 0 L8 3 L0 6 Z" fill="#334155"/></marker></defs><rect x="1" y="1" width="998" height="{h-2}" rx="14" fill="white" stroke="#b6c6d6"/>',t(500,29,'US'+s['id']+' — '+s['title'],19,'bold')]
    cy=h/2
    # Person icon; software actor icon.
    out += [f'<circle cx="100" cy="{cy-18}" r="12" fill="none" stroke="#173d61" stroke-width="3"/><path d="M76 {cy+15} Q76 {cy-1} 100 {cy-1} Q124 {cy-1} 124 {cy+15} Z" fill="none" stroke="#173d61" stroke-width="3"/>', t(100,cy+38,s['role'],15,'bold'),
            f'<rect x="866" y="{cy-33}" width="68" height="44" rx="3" fill="none" stroke="#173d61" stroke-width="3"/><path d="M854 {cy+20} H946 L934 {cy+11} H866 Z" fill="none" stroke="#173d61" stroke-width="3"/>',t(900,cy+38,'ToDo system',15,'bold')]
    for i,(actor,verb,obj) in enumerate(steps,1):
        y=85+(i-1)*96
        left=actor!='System'; ax=130 if left else 854
        end=370 if left else 630
        start=145 if left else 855
        bend=270 if left else 730
        # Arrow begins at actual role; target is a separate document for each activity.
        out += [f'<path d="M{ax} {cy} L{bend} {y} H{end}" stroke="#334155" stroke-width="1.7" fill="none" marker-end="url(#arrow)"/>',
                f'<circle cx="{(bend+end)/2}" cy="{y-15}" r="12" stroke="#173d61" fill="white"/>',t((bend+end)/2,y-11,str(i),12,'bold'),t((bend+end)/2,y+20,verb,12),
                f'<path d="M479 {y-24} H508 L521 {y-11} V{y+14} H479 Z M508 {y-24} V{y-11} H521 M487 {y-2} H513 M487 {y+5} H513" stroke="#173d61" stroke-width="2" fill="#f1f5f9"/>',
                f'<rect x="373" y="{y+22}" width="254" height="42" rx="6" fill="#eef4f8" stroke="#d3e2ed"/>']
        # Word wrap object names without overlap.
        import textwrap
        for j,line in enumerate(textwrap.wrap(obj,29)):
            out.append(t(500,y+39+j*15,line,13))
    out.append('</svg>')
    (folder/('US'+s['id']+'.svg')).write_text(''.join(out))
