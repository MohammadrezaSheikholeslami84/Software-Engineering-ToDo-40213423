from pathlib import Path
from xml.sax.saxutils import escape
p=Path(__file__).resolve().parents[1]/'docs/uml/sequence-edit.svg'
xs=[86,245,457,680,875,1065]
names=['User','cli : TodoCli','service : TaskService','tasks : TaskRepository','lists : TodoListRepository','task : Task']
W,H=1160,810
o=[f'<svg xmlns="http://www.w3.org/2000/svg" width="{W}" height="{H}" viewBox="0 0 {W} {H}"><defs><marker id="a" markerWidth="8" markerHeight="8" refX="7" refY="3" orient="auto"><path d="M0 0 L8 3 L0 6 Z" fill="#334155"/></marker></defs><rect width="{W}" height="{H}" fill="white"/>']
def text(x,y,s,size=13,anchor='middle',bold=False):
    o.append(f'<text x="{x}" y="{y}" text-anchor="{anchor}" font-family="DejaVu Sans" font-size="{size}" font-weight="{"bold" if bold else "normal"}" fill="#182f43">{escape(s)}</text>')
def line(a,b,y,label,ret=False):
    x1,x2=xs[a],xs[b]
    dash = 'stroke-dasharray="5 4"' if ret else ""
    o.append(f'<path d="M{x1} {y} H{x2}" fill="none" stroke="#334155" stroke-width="1.5" {dash} marker-end="url(#a)"/>')
    text((x1+x2)/2,y-7,label,12)
for x,n in zip(xs,names):
    o.append(f'<rect x="{x-75}" y="15" width="150" height="40" rx="4" fill="#e2edf6" stroke="#334155"/><path d="M{x} 55 V790" stroke="#8395a5" stroke-dasharray="5 5"/>')
    text(x,39,n,11, bold=True)
for idx, top, bottom in [(1,86,318),(2,121,318),(3,155,187),(4,221,253),(1,352,700),(2,388,675),(3,420,450),(4,480,510),(5,565,593),(3,622,650)]:
    o.append(f'<rect x="{xs[idx]-4}" y="{top}" width="8" height="{bottom-top}" fill="#d3e4f0" stroke="#60798e"/>')
line(0,1,86,'choose Edit / enter ID')
line(1,2,121,'selectEditableTask(id)')
line(2,3,155,'findById(id)')
line(3,2,187,'Optional<Task>',True)
line(2,4,221,'findById(listId)')
line(4,2,253,'Optional<TodoList>',True)
o.append('<rect x="5" y="271" width="1148" height="510" fill="none" stroke="#334155" stroke-width="1.4"/><path d="M5 271 H82 L95 288 V295 H5" fill="#e2edf6" stroke="#334155"/>');text(39,289,'alt',12,bold=True)
text(107,289,'[owned and pending; precondition: authenticated]',12,'start')
line(2,1,318,'selected task',True)
line(0,1,352,'new title / priority / date')
line(1,2,388,'editTask(id, title, priority, date)')
line(2,3,420,'findById(id)');line(3,2,450,'task',True);line(2,4,480,'findById(listId)');line(4,2,510,'list',True)
o.append('<rect x="9" y="526" width="1139" height="197" fill="none" stroke="#334155"/><path d="M9 526 H84 L95 542 H9" fill="#e2edf6" stroke="#334155"/>');text(42,540,'alt',11,bold=True);text(105,540,'[all new values valid]',12,'start')
line(2,5,565,'edit(newTitle, newPriority, newDate)')
line(5,2,593,'replacement Task',True)
line(2,3,622,'replace(updated)')
line(3,2,650,'void',True)
line(2,1,675,'success',True);line(1,0,700,'display success',True)
o.append('<path d="M9 707 H1148" stroke="#334155" stroke-dasharray="4 4"/>');text(105,719,'[invalid values / write failure] report error; no mutation',11,'start')
o.append('<path d="M5 733 H1153" stroke="#334155" stroke-dasharray="4 4"/>');text(93,749,'[not found / done] reject selection',12,'start')
line(2,1,775,'AppException / access error',True)
o.append('</svg>')
p.write_text(''.join(o))
