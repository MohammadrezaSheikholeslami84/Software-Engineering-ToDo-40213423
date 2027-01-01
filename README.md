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
docs/domain/            requirements, domain model, 37 independent stories
docs/uml/               editable DOT/SVG UML sources, rendered SVG
docs/tests/             genuine before/after test logs and comparison
docs/architecture.md    per-story responsibilities, repository contracts, SOLID
scripts/                build/run/test and diagram generators
```

## Baseline and final
The initial implementation (before repository extraction) is preserved on
[`feature/initial-implementation`](https://github.com/MohammadrezaSheikholeslami84/Software-Engineering-ToDo-40213423/tree/feature/initial-implementation).
Both versions pass the same 87 acceptance checks; the output logs are identical.
The final version also passes 22 repository contract checks, totaling 109 checks.

The original graphical sources are under docs/domain and docs/uml.
Render Graphviz files with `dot -Tsvg input.dot -o output.svg`.
Run `python scripts/render_domain.py` and `python scripts/render_sequence.py` to regenerate the respective SVGs.
