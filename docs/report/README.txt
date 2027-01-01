Persian midterm report — 40213423
Build: xelatex -interaction=nonstopmode -halt-on-error report.tex
Run twice for correct destinations, then run: python finalize_pdf.py report.pdf
The last step adds and validates full-row clickable TOC links (requires PyMuPDF).
Requirements: TeX Live with XeLaTeX, Babel with Persian locale, fontspec,
hyperref, graphicx, longtable, booktabs, caption, needspace, xcolor, B Nazanin,
Liberation Sans and Liberation Mono fonts. Fonts are not bundled.
figures/ contains vector PDF artwork and the university logo from the supplied assignment.
sources/ contains editable DOT, SVG and Domain Story JSON sources.
