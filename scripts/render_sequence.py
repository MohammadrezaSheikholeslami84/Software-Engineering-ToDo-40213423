"""Generate an editable UML sequence diagram of the edit-task scenario."""
from pathlib import Path
from xml.sax.saxutils import escape

path=Path(__file__).resolve().parents[1]/'docs/uml/sequence-edit.svg'
xs=[78,252,486,735,975,1200]
names=['User','cli : TodoCli','service : TaskService','tasks : TaskRepository','lists : TodoListRepository','task : Task']
W,H=1300,1405
out=[f'<svg xmlns="http://www.w3.org/2000/svg" width="{W}" height="{H}" viewBox="0 0 {W} {H}"><rect width="{W}" height="{H}" fill="white"/>']
def text(x,y,value,size=16,anchor='middle',bold=False):
    out.append(f'<text x="{x}" y="{y}" text-anchor="{anchor}" font-family="DejaVu Sans" font-size="{size}" font-weight="{"bold" if bold else "normal"}" fill="#000000">{escape(value)}</text>')
def line(x1,y,x2,reply=False,async_=False):
    sign=1 if x2>x1 else -1
    dash='stroke-dasharray="6 4"' if reply else ''
    out.append(f'<path d="M{x1} {y} H{x2}" fill="none" stroke="#334155" stroke-width="1.6" {dash}/>')
    if reply or async_:
        out.append(f'<path d="M{x2-10*sign} {y-5} L{x2} {y} L{x2-10*sign} {y+5}" fill="none" stroke="#334155" stroke-width="1.6"/>')
    else:
        out.append(f'<path d="M{x2} {y} L{x2-10*sign} {y-5} L{x2-10*sign} {y+5} Z" fill="#334155"/>')
def msg(a,b,y,label,reply=False,async_=False):
    x1,x2=xs[a],xs[b];sgn=1 if x2>x1 else -1
    line(x1+sgn*5,y,x2-sgn*5,reply,async_)
    text((x1+x2)/2,y-9,label,min(15,max(12,int((abs(x2-x1)-18)/(max(len(label),1)*0.54)))) )
def activate(i,top,bottom,offset=0):
    out.append(f'<rect x="{xs[i]-5+offset}" y="{top}" width="10" height="{bottom-top}" fill="#d3e4f0" stroke="#60798e" stroke-width="1.2"/>')
def selfcall(i,y,end,label):
    x=xs[i]+5
    out.append(f'<path d="M{x} {y} H{x+44} V{end} H{x+9}" stroke="#334155" stroke-width="1.5" fill="none"/><path d="M{x+9} {end} l9 -5 v10 Z" fill="#334155"/>')
    text(x+52,y+13,label,14,'start')
def frame(x,y,w,h,guard):
    out.append(f'<rect x="{x}" y="{y}" width="{w}" height="{h}" fill="none" stroke="#334155" stroke-width="1.4"/><path d="M{x} {y} H{x+54} L{x+68} {y+22} H{x} Z" fill="#e2edf6" stroke="#334155"/>')
    text(x+28,y+16,'alt',14,bold=True);text(x+80,y+16,guard,15,'start')
def sep(x,y,w,guard):
    out.append(f'<path d="M{x} {y} H{x+w}" stroke="#334155" stroke-dasharray="6 4"/>')
    text(x+12,y+23,guard,15,'start')
# User is an external actor, not a software User entity instance.
x=xs[0]
out += [f'<circle cx="{x}" cy="18" r="8" fill="none" stroke="#334155" stroke-width="2"/><path d="M{x} 26 V43 M{x-13} 32 H{x+13} M{x} 43 L{x-12} 57 M{x} 43 L{x+12} 57" fill="none" stroke="#334155" stroke-width="2"/>']
text(x,77,'User',15,bold=True)
for i,(x,name) in enumerate(zip(xs,names)):
    if i:
        widths=[0,170,194,206,214,155]
        ww=widths[i]
        out.append(f'<rect x="{x-ww/2}" y="14" width="{ww}" height="45" rx="2" fill="#e2edf6" stroke="#334155"/>')
        text(x,42,name,14,bold=True)
    out.append(f'<path d="M{x} {82 if i==0 else 59} V{H-15}" stroke="#8395a5" stroke-dasharray="5 5"/>')
text(12,101,'Precondition: authenticated; repository lookups succeed; input format is valid.',15,'start')
# Every execution bar begins at its invocation and ends at the reply.
# Mutually exclusive operands show their own continuation of the caller activation.
for i,a,b in [(1,135,405),(2,177,370),(3,220,257),(4,295,332),
              (1,455,765),(2,497,765),(2,535,717),
              (3,572,609),(4,647,684),(5,820,858),
              (1,765,1047),(2,765,1012),(3,936,974),
              (1,1066,1223),(2,1066,1188),(3,1112,1150),
              (1,1255,1350),(2,1255,1314)]:
    activate(i,a,b,7 if (i,a)==(2,535) else 0)
msg(0,1,135,'select Edit / ID',async_=True)
msg(1,2,177,'selectEditableTask(id)')
msg(2,3,220,'findById(id)')
msg(3,2,257,'Optional<Task>',True)
msg(2,4,295,'findById(listId)')
msg(4,2,332,'Optional<TodoList>',True)
msg(2,1,370,'selected task',True)
msg(1,0,405,'enter edit fields',async_=True)
msg(0,1,455,'title / priority / date',async_=True)
msg(1,2,497,'editTask(id, rawTitle, priority, date)')
selfcall(2,518,535,'selectEditableTask(id)')
msg(2,3,572,'findById(id)')
msg(3,2,609,'Optional<Task>',True)
msg(2,4,647,'findById(listId)')
msg(4,2,684,'Optional<TodoList>',True)
out.append(f'<path d="M{xs[2]+12} 717 H{xs[2]+5}" stroke="#334155" stroke-dasharray="3 2" fill="none"/>')
text(780,744,'Check ownership / pending status; validate title, priority and deadline',15)
frame(15,765,1270,610,'[all new values valid]')
msg(2,5,820,'edit(validatedTitle, priority, date)')
msg(5,2,858,'replacement Task',True)
frame(32,885,1236,355,'[write succeeds]')
msg(2,3,936,'replace(updated)')
msg(3,2,974,'void',True)
msg(2,1,1012,'void',True)
msg(1,0,1047,'edit confirmation',async_=True)
sep(32,1066,1236,'[write fails]')
msg(2,3,1112,'replace(updated)')
msg(3,2,1150,'DataAccessException',True)
msg(2,1,1188,'DataAccessException',True)
msg(1,0,1223,'access error',async_=True)
sep(15,1255,1270,'[invalid new title, priority or deadline]')
msg(2,1,1314,'AppException',True)
msg(1,0,1350,'validation error',async_=True)
out.append('</svg>')
path.write_text(''.join(out)+'\n')
