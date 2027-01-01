"""Generate an editable component diagram with UML interface stereotype notation."""
from pathlib import Path
from xml.sax.saxutils import escape

W,H=930,1110
out=[f'<svg xmlns="http://www.w3.org/2000/svg" width="{W}" height="{H}" viewBox="0 0 {W} {H}"><rect width="{W}" height="{H}" fill="white"/>']
def t(x,y,txt,size=18,bold=False,anchor='middle'):
    out.append(f'<text x="{x}" y="{y}" text-anchor="{anchor}" font-family="DejaVu Sans" font-size="{size}" font-weight="{"bold" if bold else "normal"}" fill="#000000">{escape(txt)}</text>')
def panel(y,h,title):
    out.append(f'<rect x="10" y="{y}" width="910" height="{h}" rx="14" fill="white" stroke="#a4b7c8" stroke-width="1.5"/>')
    t(465,y+30,title,22,True)
def node(x,y,w,h,kind,name):
    out.append(f'<rect x="{x}" y="{y}" width="{w}" height="{h}" fill="#edf4fa" stroke="#334155" stroke-width="1.7"/>')
    t(x+w/2,y+22,f'«{kind}»',15)
    for i,ln in enumerate(name.split('|')):t(x+w/2,y+41+i*19,ln,18,True)
    if kind=='component':
        out.append(f'<rect x="{x-9}" y="{y+12}" width="19" height="9" fill="#edf4fa" stroke="#334155"/><rect x="{x-9}" y="{y+28}" width="19" height="9" fill="#edf4fa" stroke="#334155"/>')
def arrow(points,realize=False):
    import math
    (x,y),(xx,yy)=points[-2:]
    dx,dy=xx-x,yy-y;l=math.hypot(dx,dy);ux,uy=dx/l,dy/l
    bx,by=xx-12*ux,yy-12*uy
    lx,ly=bx-5*uy,by+5*ux;rx,ry=bx+5*uy,by-5*ux
    out.append(f'<polyline points="{" ".join(f"{a},{b}" for a,b in points)}" fill="none" stroke="#334155" stroke-width="1.7" stroke-dasharray="6 4"/>')
    if realize:
        out.append(f'<path d="M{lx} {ly} L{xx} {yy} L{rx} {ry} Z" fill="white" stroke="#334155" stroke-width="1.7"/>')
    else:
        out.append(f'<path d="M{lx} {ly} L{xx} {yy} L{rx} {ry}" fill="none" stroke="#334155" stroke-width="1.7"/>')
panel(10,380,'Repository contracts')
node(30,149,220,93,'component','Application|Services')
node(680,149,220,93,'component','In-memory|Data Access')
for j,(name,y) in enumerate([('UserRepository',69),('TodoListRepository',170),('TaskRepository',271)]):
    node(345,y,240,64,'interface',name)
    cy=y+32; sy=172+j*22
    arrow([(250,sy),(290,sy),(345,cy)])
    arrow([(680,sy),(640,sy),(585,cy)],True)
t(141,280,'Requires',17,True);t(790,280,'Provides',17,True)
t(465,369,'Dashed open arrow: use  •  Dashed hollow triangle: realization',15)
panel(405,350,'Presentation and shared domain')
node(45,458,240,70,'component','Presentation')
node(350,458,240,70,'component','Application|Services')
node(645,458,240,70,'component','In-memory|Data Access')
node(350,652,240,70,'component','Domain Model')
arrow([(285,490),(350,490)])
t(319,477,'calls',14)
arrow([(165,528),(165,607),(430,652)])
arrow([(470,528),(470,652)])
arrow([(765,528),(765,607),(510,652)])

panel(770,325,'Composition root')
node(310,824,310,86,'component','Main + AppContext')
for x,name in [(45,'Presentation'),(350,'Application|Services'),(645,'In-memory|Data Access')]:
    node(x,1000,240,72,'component',name)
for x in [165,470,765]:
    arrow([(465,910),(x,960),(x,1000)])

out.append('</svg>')
(Path(__file__).resolve().parents[1]/'docs/uml/component.svg').write_text(''.join(out)+'\n')
