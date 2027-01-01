"""Generate editable, numbered Domain Storytelling SVGs.
Grammar: actor -> activity -> work object [-> recipient]. Each alternate is independent.
"""
import json
import textwrap
from PIL import ImageFont
font_measure=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',17)
def wrap_pixels(text,width):
    lines=[]
    line=''
    for word in text.split():
        candidate=(line+' '+word).strip()
        if line and font_measure.getlength(candidate)>width:
            lines.append(line);line=word
        else:line=candidate
    return lines+[line]
from pathlib import Path
from xml.sax.saxutils import escape

folder=Path(__file__).resolve().parents[1]/'docs/domain'
for s in json.loads((folder/'stories.json').read_text()):
    steps=s['steps']
    W=1000
    note=s.get('annotation')
    h=64+len(steps)*91+(40 if note else 0)
    cy=(64+len(steps)*91)/2
    def t(x,y,txt,size=16,weight='normal'):
        return f'<text x="{x}" y="{y}" text-anchor="middle" font-family="DejaVu Sans" font-size="{size}" font-weight="{weight}" fill="#000000">{escape(txt)}</text>'
    out=[f'<svg xmlns="http://www.w3.org/2000/svg" width="{W}" height="{h}" viewBox="0 0 {W} {h}"><defs><marker id="arrow" markerWidth="8" markerHeight="8" refX="7" refY="3" orient="auto" markerUnits="strokeWidth"><path d="M0 0 L8 3 L0 6 Z" fill="#334155"/></marker></defs><rect x="1" y="1" width="{W-2}" height="{h-2}" rx="14" fill="white" stroke="#b6c6d6"/>',t(500,28,'US'+s['id']+' — '+s['title'],22,'bold')]
    # One actor icon per role; all source/recipient arrows fan from the same actor.
    out += [f'<circle cx="65" cy="{cy-18}" r="12" fill="none" stroke="#173d61" stroke-width="3"/><path d="M41 {cy+15} Q41 {cy-1} 65 {cy-1} Q89 {cy-1} 89 {cy+15} Z" fill="none" stroke="#173d61" stroke-width="3"/>', t(65,cy+38,s['role'],17,'bold'),
            f'<rect x="901" y="{cy-31}" width="68" height="44" rx="3" fill="none" stroke="#173d61" stroke-width="3"/><path d="M891 {cy+22} H979 L969 {cy+13} H901 Z" fill="none" stroke="#173d61" stroke-width="3"/>',t(935,cy+40,'ToDo',17,'bold'),t(935,cy+57,'system',17,'bold')]
    ports={}
    for role,left in [(s['role'],True),('System',False)]:
        inc=[(i,kind) for i,(actor,_,_,recipient) in enumerate(steps,1) for kind in ('from','to') if (kind=='from' and actor==role) or (kind=='to' and recipient==role)]
        for j,key in enumerate(inc):
            ports[key]=cy+ (j-(len(inc)-1)/2)*min(6,29/max(1,len(inc)-1))
    def path(d):
        return f'<path d="{d}" stroke="#334155" stroke-width="1.7" fill="none" marker-end="url(#arrow)"/>'
    for i,(actor,verb,obj,recipient) in enumerate(steps,1):
        y=82+(i-1)*91
        left=actor!='System'
        ax=105 if left else 895; bend=190 if left else 810; end=350 if left else 650; mid=(bend+end)/2
        out += [path(f'M{ax} {ports[i,"from"]} L{bend} {y} H{end-4 if left else end+4}'),
                f'<circle cx="{mid}" cy="{y-15}" r="12" stroke="#173d61" fill="white"/>',t(mid,y-10,str(i),14,'bold'),t(mid,y+22,verb,17)]
        # A transferred work object has a second, unnumbered recipient arrow.
        if recipient:
            rleft=recipient!='System'
            rx=105 if rleft else 895; rb=190 if rleft else 810; start=350 if rleft else 650
            out += [path(f'M{start} {y} H{rb} L{rx+(4 if rleft else -4)} {ports[i,"to"]}'),t((start+rb)/2,y+22,'to',15)]
        out += [f'<rect x="350" y="{y-36}" width="300" height="72" rx="7" fill="#eef4f8" stroke="#90a8bd" stroke-width="1.3"/>']
        # Work object icons (document or list) are distinct from both actor types.
        if any(k in obj.lower() for k in ('password','credential','hash','account')):
            out.append(f'<path d="M371 {y-4} V{y-13} Q380 {y-27} 389 {y-13} V{y-4}" stroke="#173d61" stroke-width="2" fill="none"/><rect x="365" y="{y-4}" width="30" height="23" rx="3" stroke="#173d61" stroke-width="2" fill="white"/><circle cx="380" cy="{y+7}" r="2" fill="#173d61"/>')
        elif any(k in obj.lower() for k in ('date','deadline')):
            out.append(f'<rect x="363" y="{y-17}" width="34" height="35" rx="3" stroke="#173d61" stroke-width="2" fill="white"/><path d="M363 {y-7} H397 M372 {y-21} V{y-12} M388 {y-21} V{y-12} M371 {y+2} H388 M371 {y+10} H388" stroke="#173d61" stroke-width="2"/>')
        elif any(k in obj.lower() for k in ('error','reject','invalid','message','confirmation','result')):
            out.append(f'<path d="M363 {y-18} H397 V{y+12} H380 L369 {y+23} V{y+12} H363 Z M371 {y-7} H389 M371 {y+2} H389" stroke="#173d61" stroke-width="2" fill="white"/>')
        elif any(k in obj.lower() for k in ('list','count','tasks')):
            out.append(f'<path d="M363 {y-20} H393 V{y+20} H363 Z M363 {y-7} H393 M363 {y+7} H393 M376 {y-20} V{y+20}" stroke="#173d61" stroke-width="2" fill="white"/>')
        else:
            out.append(f'<path d="M363 {y-20} H386 L397 {y-9} V{y+20} H363 Z M386 {y-20} V{y-9} H397 M370 {y-1} H390 M370 {y+8} H390" stroke="#173d61" stroke-width="2" fill="white"/>')
        lines=wrap_pixels(obj,235)
        assert len(lines)<=4,(s['id'],obj,lines)
        for j,line in enumerate(lines):
            out.append(t(524,y+5+(j-(len(lines)-1)/2)*17,line,17))
    if note:
        out.append(f'<path d="M145 {h-34} H855" stroke="#c2d0db" stroke-dasharray="4 3"/>')
        for k,line in enumerate(textwrap.wrap(note,105)):
            out.append(t(500,h-17+k*14,line,14))
    out.append('</svg>')
    (folder/('US'+s['id']+'.svg')).write_text(''.join(out)+'\n')
