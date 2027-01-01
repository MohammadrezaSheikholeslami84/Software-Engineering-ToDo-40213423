"""Generate independent editable SVG domain stories from structured scenarios."""
import json
import textwrap
from pathlib import Path
from xml.sax.saxutils import escape

folder=Path(__file__).resolve().parents[1]/'docs/domain'
for s in json.loads((folder/'stories.json').read_text()):
    steps=s['steps']
    h=68+len(steps)*100
    def t(x,y,txt,size=16,weight='normal'):
        return f'<text x="{x}" y="{y}" text-anchor="middle" font-family="DejaVu Sans" font-size="{size}" font-weight="{weight}" fill="#15283a">{escape(txt)}</text>'
    out=[f'<svg xmlns="http://www.w3.org/2000/svg" width="880" height="{h}" viewBox="0 0 880 {h}"><defs><marker id="arrow" markerWidth="8" markerHeight="8" refX="7" refY="3" orient="auto"><path d="M0 0 L8 3 L0 6 Z" fill="#334155"/></marker></defs><rect x="1" y="1" width="878" height="{h-2}" rx="14" fill="white" stroke="#b6c6d6"/>',t(440,29,'US'+s['id']+' — '+s['title'],21,'bold')]
    cy=(h+50)/2
    # Actor roles appear only once. The human and software actor have distinct icons.
    out += [f'<circle cx="74" cy="{cy-18}" r="12" fill="none" stroke="#173d61" stroke-width="3"/><path d="M50 {cy+15} Q50 {cy-1} 74 {cy-1} Q98 {cy-1} 98 {cy+15} Z" fill="none" stroke="#173d61" stroke-width="3"/>', t(74,cy+38,s['role'],16,'bold'),
            f'<rect x="772" y="{cy-31}" width="68" height="44" rx="3" fill="none" stroke="#173d61" stroke-width="3"/><path d="M760 {cy+22} H852 L840 {cy+13} H772 Z" fill="none" stroke="#173d61" stroke-width="3"/>',t(806,cy+42,'ToDo system',16,'bold')]
    for i,(actor,verb,obj) in enumerate(steps,1):
        y=82+(i-1)*100
        left=actor!='System'
        ax=105 if left else 760; bend=165 if left else 715; end=282 if left else 598; mid=(bend+end)/2
        # The arrow lands on the boundary of the work object; the number denotes the activity.
        out += [f'<path d="M{ax} {cy} L{bend} {y} H{end}" stroke="#334155" stroke-width="1.8" fill="none" marker-end="url(#arrow)"/>',
                f'<circle cx="{mid}" cy="{y-15}" r="12" stroke="#173d61" fill="white"/>',t(mid,y-10,str(i),14,'bold'),t(mid,y+21,verb,15),
                f'<rect x="282" y="{y-34}" width="316" height="68" rx="7" fill="#eef4f8" stroke="#90a8bd" stroke-width="1.3"/>',
                f'<path d="M297 {y-20} H320 L331 {y-9} V{y+20} H297 Z M320 {y-20} V{y-9} H331 M304 {y-1} H324 M304 {y+8} H324" stroke="#173d61" stroke-width="2" fill="white"/>']
        lines=textwrap.wrap(obj,28)
        for j,line in enumerate(lines):
            out.append(t(464,y+5+(j-(len(lines)-1)/2)*18,line,16))
    out.append('</svg>')
    (folder/('US'+s['id']+'.svg')).write_text(''.join(out)+'\n')
