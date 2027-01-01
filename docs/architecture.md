# Final architecture and responsibilities

| Story | CLI responsibility | Application service | Repository operations |
|---|---|---|---|
| US01 Register | prompt username and password, display result | AuthService.register: normalize, validate, check duplicate, hash | UserRepository.findByUsername, insert |
| US02 Login | prompt credentials, display result | AuthService.login: lookup, verify, establish session | UserRepository.findByUsername |
| US03 Logout | select logout, display result | AuthService.logout: clear Session | none |
| US04 Create list | read name and show ID | ListService.createList: check session, validate name, uniqueness | TodoListRepository.findByOwner, insert |
| US05 View lists | format ID, name, pending count and empty message | ListService.viewLists: only owned lists, count pending | TodoListRepository.findByOwner; TaskRepository.findByList |
| US06 Delete list | read ID, show result | ListService.deleteList: session, ownership, empty including completed | TodoListRepository.findById, delete; TaskRepository.findByList |
| US07 Add task | read list ID, title, priority, date; parse date/priority | TaskService.verifyListAccess/addTask: ownership, title/date validity, initial state | TodoListRepository.findById; TaskRepository.insert |
| US08 View tasks | read ID, display all fields or empty message | TaskService.viewTasks: verify owned list | TodoListRepository.findById; TaskRepository.findByList |
| US09 Edit task | select ID, read new values, parse and display | TaskService.selectEditableTask/editTask: pending, ownership, all values validated before replace | TaskRepository.findById, replace; TodoListRepository.findById |
| US10 Status | select ID and new state | TaskService.selectTask/changeStatus: owned, reject same state, immutable replacement | TaskRepository.findById, replace; TodoListRepository.findById |
| US11 Delete task | select ID, get y/n confirmation | TaskService.selectTask/deleteTask: ownership, cancel or delete | TaskRepository.findById, delete; TodoListRepository.findById |
| US12 Overdue | show sorted rows and list names, empty message | TaskService.viewOverdue: session, date filter and sort | TodoListRepository.findByOwner; TaskRepository.findByList |

## SOLID decisions
- **SRP:** presentation handles input/output only; AuthService, ListService, TaskService separate use-case families; domain values normalize/validate; each repository owns its storage.
- **OCP:** repository implementations and password hashing strategy can change without altering service logic. Not a claim that arbitrary new features require no changes.
- **LSP:** all repository implementations must comply with documented input/output, failure and snapshot behavior. Tests verify these contracts and inject a failed search without changing service behavior.
- **ISP:** account, list and task contracts contain only required operations (not a universal CRUD interface); no account/list methods in TaskRepository.
- **DIP:** service constructors accept repository interfaces; AppContext alone instantiates concrete memory repositories. Clock and PasswordHashing are injected.
- Data abstraction: immutable entities and values, private maps, unmodifiable snapshots, no map exposure. Task replacement is atomic under the single-process, single-thread assumption.
- Procedural abstraction: Javadoc on repository interfaces specifies input, success, empty and failure; service methods enforce use-case preconditions.
- A data access exception is not an empty Optional or empty collection. CLI shows a distinct safe message; missing and foreign identifiers both produce the same not-found message.
- The model holds foreign IDs, not collections or bidirectional references. Associations in the domain diagram describe logical ownership. No cascade delete.

## Repository contract details
| Method | Precondition | Success / empty | Failure |
|---|---|---|---|
| UserRepository.findByUsername | nonnull normalized username | account or Optional.empty | DataAccessException |
| UserRepository.insert | valid hash, unique username | stored immutable User, fresh ID | no mutation; DataAccessException |
| TodoListRepository.findById | numeric ID | list or Optional.empty | DataAccessException |
| TodoListRepository.findByOwner | owner ID | immutable ordered snapshot, possibly empty | DataAccessException |
| TodoListRepository.insert | existing owner; unique valid name | immutable list and fresh ID | no mutation; DataAccessException |
| TodoListRepository.delete | existing owned empty list verified by service | list removed | no mutation; DataAccessException |
| TaskRepository.findById | numeric ID | task or Optional.empty | DataAccessException |
| TaskRepository.findByList | list ID | immutable ordered snapshot, possibly empty | DataAccessException |
| TaskRepository.insert | existing list; validated title/priority/date | pending task, globally unique task ID | no mutation; DataAccessException |
| TaskRepository.replace | existing task, unchanged ID/list, validated replacement | complete replacement | no mutation; DataAccessException |
| TaskRepository.delete | task exists; ownership and confirmation verified by service | task removed | no mutation; DataAccessException |

The repository contracts assume well-formed typed inputs; programmer errors (e.g. null values)
are not treated as missing records. The application service validates domain inputs before writes.
