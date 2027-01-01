"""Install reliable, full-row TOC hyperlinks on XeTeX RTL output.
Run after two XeLaTeX passes. Requires PyMuPDF. Removes only a known stray Babel locale token if XeTeX renders it.
"""
from pathlib import Path
import fitz
import sys
import re
pdf=Path(sys.argv[1] if len(sys.argv)>1 else 'report.pdf')
doc=fitz.open(pdf)
# Rare Babel/XeTeX page-break artifact; remove the exact internal locale token only.
for page in doc:
    matches=page.search_for(r"\def \localename {persian}\noexpand")
    if matches:
        for rect in matches:
            page.add_redact_annot(rect,fill=(1,1,1))
        page.apply_redactions(images=0,graphics=0)
outline=doc.get_toc(simple=False)
assert outline, 'No outline entries found: compile report twice.'
# The first section starts immediately after all contents pages.
first_content=outline[0][2]-1
rows=[]
for idx in range(1,first_content):
    p=doc[idx]
    lines=[]
    for b in p.get_text('dict')['blocks']:
        for line in b.get('lines',[]):
            rect=fitz.Rect(line['bbox'])
            line_text=''.join(s['text'] for s in line['spans']).strip()
            if rect.y0>(65 if idx==1 else 42) and rect.y1<p.rect.height-49:
                lines.append((rect,line_text))
    # Some RTL header rows split into a disjoint page number and title.
    # Group the two fragments by vertical position, ignoring the heading/note.
    for rect,line_text in lines:
        if rect.x0<110 and rect.x1>p.rect.width-80:
            rows.append((idx,rect))
        elif rect.x0>=110 and rect.x1>p.rect.width-80:
            for left,left_text in lines:
                if left.x0<110 and left.x1<110 and left_text.isdecimal() and abs(left.y0-rect.y0)<2:
                    rows.append((idx,rect|left))
                    break
rows.sort(key=lambda t:(t[0],t[1].y0))
assert len(rows)==len(outline),f'TOC rows {len(rows)} != outline {len(outline)}'
# Remove only spurious internal link annotations; keep actual external URLs.
for p in doc:
    for link in p.get_links():
        if link['kind'] in (fitz.LINK_GOTO,fitz.LINK_NAMED):p.delete_link(link)
for (idx,rect),(level,title,page,dest) in zip(rows,outline):
    target=doc[page-1]
    # Named destinations from XeTeX are reported in PDF bottom-up coordinates.
    y=max(0,min(target.rect.height-25,target.rect.height-dest.get('to',fitz.Point(0,target.rect.height)).y-6))
    rect=fitz.Rect(48,rect.y0-2,doc[idx].rect.width-48,rect.y1+2)
    doc[idx].insert_link({'kind':fitz.LINK_GOTO,'from':rect,'page':page-1,'to':fitz.Point(0,y)})
tmp=pdf.with_name(pdf.stem+'-linked.pdf')
doc.save(tmp,garbage=4,deflate=True);doc.close()
check=fitz.open(tmp)
actual=[x['page'] for p in list(check)[1:first_content] for x in p.get_links() if x['kind']==fitz.LINK_GOTO]
assert actual==[v[2]-1 for v in outline],(len(actual),len(outline))
assert not any(x['kind']==fitz.LINK_GOTO for p in list(check)[first_content:] for x in p.get_links())
check.close();tmp.replace(pdf)
print(f'Validated {len(actual)} clickable table-of-contents entries.')
