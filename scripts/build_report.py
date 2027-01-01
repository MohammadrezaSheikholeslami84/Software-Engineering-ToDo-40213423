"""Compile the Persian report using XeLaTeX, twice for navigation."""
from pathlib import Path
import subprocess
import shutil
import sys
root = Path(__file__).resolve().parents[1]
src = root / "docs" / "report"
for _ in range(2):
    subprocess.run(["xelatex", "-interaction=nonstopmode", "-halt-on-error", "report.tex"], cwd=src, check=True)
subprocess.run([sys.executable, "finalize_pdf.py", "report.pdf"], cwd=src, check=True)
shutil.copy2(src / "report.pdf", root / "docs" / "SW-Midterm-40213423.pdf")
