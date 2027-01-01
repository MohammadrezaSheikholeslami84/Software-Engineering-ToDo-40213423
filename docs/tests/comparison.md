# Behavioral comparison

Exactly the same AcceptanceTests.java suite was executed against the initial and final code. The complete captured output is byte-identical (baseline.txt and final.txt).

| Story | Baseline PASS | Final PASS | Outcome |
|---|---:|---:|---|
| US01 | 8 | 8 | Same |
| US02 | 4 | 4 | Same |
| US03 | 11 | 11 | Same |
| US04 | 5 | 5 | Same |
| US05 | 4 | 4 | Same |
| US06 | 6 | 6 | Same |
| US07 | 9 | 9 | Same |
| US08 | 4 | 4 | Same |
| US09 | 10 | 10 | Same |
| US10 | 7 | 7 | Same |
| US11 | 6 | 6 | Same |
| US12 | 5 | 5 | Same |
| CLI + process/context | 8 | 8 | Same |
| Total | 87 | 87 | Same |

Additional final repository contract checks: see all-final.txt.

## Executable CLI transcript
The same input file `cli-input.txt` was supplied to the actual baseline and final
JARs through standard input. The output files `cli-baseline.txt` and
`cli-final.txt` are byte-identical. This also includes an invalid edit date,
completed-task edit rejection, invalid confirmation, cancellation and deletion.
These transcripts are separate evidence and are not added to the 109 assertion count.
After building, reproduce the final transcript with:
```bash
java -jar build/todo.jar < docs/tests/cli-input.txt
```

## Reproduction from published Git history
Baseline: `ac76a4e2ff86c50e1bd8f8ac4956b414f9a06a78` (PR 2).
Final architecture: `3adf6f5539609cb709dbd8aeb5e0937e85308ba0` (PR 3).
All 23 Java baseline source blobs on the published baseline match the locally tested source byte for byte. The final Java source and tests also match the pre-publication develop branch. The same final AcceptanceTests.java suite was compiled with the baseline source.
The 87 acceptance checks and actual CLI transcripts match byte for byte; the final suite additionally passes 22 repository contract checks.

To repeat the baseline comparison from a full clone (Bash, Java 17+):
```bash
git worktree add --detach ../todo-baseline ac76a4e2ff86c50e1bd8f8ac4956b414f9a06a78
cp src/test/java/todo/AcceptanceTests.java ../todo-baseline/src/test/java/todo/AcceptanceTests.java
(cd ../todo-baseline && bash scripts/test.sh) > /tmp/todo-baseline-tests.txt
bash scripts/test.sh > /tmp/todo-final-tests.txt
head -n 88 /tmp/todo-final-tests.txt | diff - /tmp/todo-baseline-tests.txt
java -jar ../todo-baseline/build/todo.jar < docs/tests/cli-input.txt > /tmp/todo-baseline-cli.txt
java -jar build/todo.jar < docs/tests/cli-input.txt > /tmp/todo-final-cli.txt
diff /tmp/todo-baseline-cli.txt /tmp/todo-final-cli.txt
```
The local evidence commits were `bae94306ecfe2f7b77c3bbe0584d1738dedf14a4` and `ffbe75d578a0ed63ea0cad3d65f3dcd517d98996`; the corresponding published source is identified above.
