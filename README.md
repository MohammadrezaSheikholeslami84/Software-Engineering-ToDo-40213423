# ToDo List — Practical Software Engineering Midterm

**Mohammadreza Sheikholeslami — 40213423**  
Amirkabir University of Technology | Java CLI | In-memory storage

This project implements all 12 stories from the practical midterm. The final architecture has
presentation, application services, domain model, repository contracts, in-memory implementations,
and a composition root. No database or external Java dependency is required.

## Run (Java 17+ JDK, UTF-8 terminal)

Linux/macOS/Git Bash:
```bash
bash scripts/run.sh
bash scripts/test.sh
```

Windows PowerShell (from the repository root):
```powershell
[Console]::OutputEncoding = [System.Text.Encoding]::UTF8
$source = Get-ChildItem src/main/java -Recurse -Filter *.java | ForEach-Object FullName
New-Item -ItemType Directory -Force build/classes | Out-Null
javac --release 17 -encoding UTF-8 -d build/classes $source
java -cp build/classes todo.app.Main
```
For tests:
```powershell
$tests = Get-ChildItem src/test/java -Recurse -Filter *.java | ForEach-Object FullName
New-Item -ItemType Directory -Force build/test-classes | Out-Null
javac --release 17 -encoding UTF-8 -cp build/classes -d build/test-classes $tests
java -cp "build/classes;build/test-classes" todo.AcceptanceTests
java -cp "build/classes;build/test-classes" todo.RepositoryTests
```

CLI uses numeric selections: 1 register, 2 login, 3 logout, 4 create list, 5 view lists,
6 delete list, 7 add task, 8 view tasks, 9 edit, 10 set status, 11 delete task, 12 overdue, 0 exit.
Priorities: 1 low, 2 medium, 3 high. Status: 1 pending, 2 done.
Use Gregorian ISO dates (YYYY-MM-DD) or blank for no deadline. Edit supplies the full replacement
values (enter existing title/priority to retain them). Confirm deletion with y or n.
Data is kept only until process exit, not persisted on disk. Login/logout does not erase stored data.

## Structure
```
src/main/java/todo/
  app/                 Main, AppContext (composition root)
  cli/                 TodoCli (presentation)
  model/               immutable domain entities and values
  service/             use-case coordination and session
  repository/          contracts and DataAccessException
    memory/            in-memory implementations
src/test/java/todo/     acceptance and repository contract tests
docs/domain/            requirements, domain model, 38 independent stories
docs/uml/               editable DOT/SVG UML sources, rendered SVG
docs/git/               editable schematic of verified GitHub branch workflow
docs/tests/             before/after test logs, CLI transcripts and comparison
docs/architecture.md    per-story responsibilities, repository contracts, SOLID
docs/SW-Midterm-40213423.pdf  Persian midterm report
docs/report/             editable LaTeX source and vector PDF figures
scripts/                build/run/test and diagram generators
```

## Baseline and final
The initial implementation (before repository extraction) is preserved on
[`feature/initial-implementation`](https://github.com/MohammadrezaSheikholeslami84/Software-Engineering-ToDo-40213423/tree/feature/initial-implementation).
Both versions pass the same 87 acceptance checks; the output logs are identical.
The final version also passes 22 repository contract checks, totaling 109 checks.
The executable JARs were additionally compared with the same CLI input: the actual
transcripts in docs/tests/cli-baseline.txt and docs/tests/cli-final.txt are identical.
Use `java -jar build/todo.jar < docs/tests/cli-input.txt` to reproduce the final transcript.

The domain-story generator requires Pillow and DejaVu Sans.
The original graphical sources are under docs/domain and docs/uml.
Render Graphviz files with `dot -Tsvg input.dot -o output.svg`.
Run `python scripts/render_domain.py`, `python scripts/render_sequence.py`, `python scripts/render_component.py`, and `python scripts/render_deployment.py` to regenerate the respective SVGs.

## Final report
[Persian midterm report (PDF)](docs/SW-Midterm-40213423.pdf), including all domain stories,
requirements, UML diagrams and before/after test evidence. To regenerate the report, install XeLaTeX (TeX Live with Babel Persian),
B Nazanin, Liberation Sans and Liberation Mono, and Python with PyMuPDF. Run `python scripts/build_report.py`.
All vector artwork and editable original DOT/SVG sources are included.
New sequence diagrams may be edited as SVG directly; Graphviz diagrams have DOT sources.

The repeated behavioral comparison uses baseline commit
[`ac76a4e`](https://github.com/MohammadrezaSheikholeslami84/Software-Engineering-ToDo-40213423/commit/ac76a4e2ff86c50e1bd8f8ac4956b414f9a06a78) from the published initial implementation. The 23 Java source blobs match the locally tested baseline byte for byte.
Use the final `AcceptanceTests.java` against that source to reproduce the acceptance logs; see [comparison and reproduction](docs/tests/comparison.md).
The repository contains source code, editable diagrams, the report and test evidence; generated build outputs and ZIP archives are excluded.
