# Acceptance criteria and domain analysis

The five-page exam specification is authoritative. US01–US12 refer to its numbered stories.
All operations run in one local process. Data survives logout but not process exit.
Identifiers are positive, unique within each entity type; Task IDs are unique across all lists.
Username and list-name uniqueness is case-sensitive after stripping surrounding whitespace.
Passwords are not stripped; a whitespace-only password is rejected as missing. Register does not log in.
Dates use ISO Gregorian yyyy-MM-dd, with today obtained from the injected Clock. Existing
past deadlines remain valid historical state; editing a task validates the resulting deadline
against today (the user can remove it). No simultaneous operations are supported.

| US | Success | Rejection / alternative |
|---|---|---|
|01|Guest registers nonblank username, password >=8 characters; password salted and hashed|Blank username/password, short password, trimmed duplicate; no account created|
|02|Correct credentials establish authenticated session|Incorrect user/password leaves guest|
|03|Clear session, retain data|Guest cannot use US04–US12|
|04|Create own list, trimmed name 1–40, unique per owner|Blank/long/duplicate name|
|05|Show own list id, name, unfinished count, including zero|No lists: empty message|
|06|Delete owned empty list|Missing/foreign list; any task (including completed) blocks deletion|
|07|Add task to owned list; globally unique ID; trimmed title 1–80; duplicates allowed; LOW/MEDIUM/HIGH; optional date >= today; pending|Missing/foreign list; invalid title/priority/date; no creation|
|08|Show owned list tasks: ID/title/priority/deadline/status; no deadline explicitly displayed|Missing/foreign list; empty list message|
|09|Edit pending task title/priority/deadline; remove deadline allowed|Missing/foreign task; completed task; invalid new value => no changes|
|10|Change pending->done or done->pending; list count recomputed|Missing/foreign task; requested same status; invalid status|
|11|Delete either status after confirmation|Missing/foreign task; cancellation keeps data|
|12|Own pending tasks with deadline before today; include list name; order by date then ascending task ID|No overdue tasks: appropriate message; today's/undated/done tasks excluded|

US04–US12 always check session. Missing and foreign IDs produce the same message «مورد یافت نشد».
All rejected operations preserve business data. CLI handles parse/format; services enforce permissions
and coordinate; model validates local invariants. Data access errors are not missing records.

## Domain model
User (identity: id), TodoList (identity: id), Task (identity: id). User 1 — 0..* TodoList;
TodoList 1 — 0..* Task. Every list has one owner; every task has exactly one list.
List deletion is explicitly restricted to empty lists, not cascading. Model stores foreign IDs;
association is logical, not an object-reference collection. Username, ListName, TaskTitle,
PasswordHash, and DueDate are value objects; Priority and TaskStatus are enumerations.
Task is immutable: changes yield a replacement with the same identity, so failed edits
cannot partially update data. User and TodoList are immutable.

## Sources mapped to design
- Domain Story slides 17–44: actors, distinct work-object icons, numbered activity arrows, separate alternatives.
- Domain Model slides 2–8, 12–23 and Lecture08: identity vs value, relations/multiplicity, operation contracts and traceability.
- Clean Code + Java Code Conventions: names, small cohesive methods, private fields, constants, explicit exceptions/Javadoc.
- Data Abstraction + Procedural Abstraction: invariants, immutable values, no representation exposure, pre/postconditions.
- Modularity/cohesion/coupling: separate responsibilities; no shared mutable representation in final services.
- Software Architecture pp. 6–10: CLI → service → repository contract, constructor injection, distinct empty/error.
- SOLID lesson + practice: real reasons to change, substitution by contract, focused interfaces and dependency inversion.
- UML lesson + UML Examples + UML Questions: structural, behavioral and physical diagrams with standard notation.
- Mastering Git pp. 30, 34–49, 53: independent commits, branches, merges, PRs and tags.
