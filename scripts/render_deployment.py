"""Draw the physical deployment view as nested UML nodes and an artifact."""
from pathlib import Path
from xml.sax.saxutils import escape

out=['<svg xmlns="http://www.w3.org/2000/svg" width="900" height="510" viewBox="0 0 900 510"><rect width="900" height="510" fill="white"/>']
def text(x,y,label,size=19,bold=False,anchor='middle'):
    out.append(f'<text x="{x}" y="{y}" text-anchor="{anchor}" font-family="DejaVu Sans" font-size="{size}" font-weight="{"bold" if bold else "normal"}" fill="#000000">{escape(label)}</text>')
def node(x,y,w,h,kind,name,fill):
    d=13
    out.append(f'<path d="M{x} {y} l{d} -{d} H{x+w+d} L{x+w} {y} Z" fill="#dbe7f0" stroke="#334155" stroke-width="1.6"/>')
    out.append(f'<path d="M{x+w} {y} l{d} -{d} V{y+h-d} l-{d} {d} Z" fill="#c6d6e3" stroke="#334155" stroke-width="1.6"/>')
    out.append(f'<rect x="{x}" y="{y}" width="{w}" height="{h}" fill="{fill}" stroke="#334155" stroke-width="1.7"/>')
    text(x+w/2,y+25,kind,16);text(x+w/2,y+50,name,20,True)
node(22,25,840,464,'«device»','User computer','#f5f8fa')
node(57,95,760,364,'«executionEnvironment»','Operating system','#eef4f7')
node(92,167,680,262,'«executionEnvironment»','JVM (Java 17+)','#fff')
# A deployed artifact is drawn inside its hosting execution environment.
x,y,w,h=258,238,350,85
out.append(f'<path d="M{x} {y} H{x+w-20} L{x+w} {y+20} V{y+h} H{x} Z M{x+w-20} {y} V{y+20} H{x+w}" fill="#e1edf6" stroke="#34516a" stroke-width="2"/>')
text(x+w/2,y+29,'«artifact»',17);text(x+w/2,y+57,'todo.jar',22,True)
text(432,353,'Runtime: in-memory repositories and session',17)
text(432,380,'No separate database or application server',16)
# Notes describe runtime state rather than treating heap objects as artifacts.
text(432,447,'Local terminal: standard input / output',16)
out.append('</svg>')
(Path(__file__).resolve().parents[1]/'docs/uml/deployment.svg').write_text(''.join(out)+'\n')
