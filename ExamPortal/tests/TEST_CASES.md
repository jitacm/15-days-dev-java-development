# ExamPortal manual checks

Run [the build commands](../README.md#compilation-instructions). Start a fresh process for each row. For file changes use a disposable project copy and restore the original after each run.

Enter values in sequence, pressing Enter after each arrow-separated value. A blank means a space. Check the expected fragments in order except for unordered overview rows. The status records a scripted replay on Linux with OpenJDK 17. Spacing and machine-local dates may vary.

| ID | Scenario | Preconditions | Steps | Input | Expected fragments | Verification |
|---|---|---|---|---|---|---|
| EX01 | Full score | Fresh session | Enter sequence and check full score | 1 → S1 → Ira → CSE → 4 → B → A → D → C → A → C → B → D → B → A → 6 | Correct 10 \| Incorrect 0 • Marks 10/10 \| 100.00% | Passed (replay) |
| EX02 | Bank load | Fresh session | Enter sequence and check bank load | 3 → 6 | Questions loaded: 30 • CS practice | Passed (replay) |
| EX03 | Registration | Fresh session | Enter sequence and check registration | 1 → S1 → Ira → CSE → 2 → 6 | Registered S1 • S1 \| Ira \| CSE | Passed (replay) |
| EX04 | Before signup | Fresh session | Enter sequence and check before signup | 4 → 6 | Register a student first | Passed (replay) |
| EX05 | No attempt | Fresh session | Enter sequence and check no attempt | 1 → S1 → Ira → CSE → 5 → 6 | No result yet | Passed (replay) |
| EX06 | Invalid answer | Fresh session | Enter sequence and check invalid answer | 1 → S1 → Ira → CSE → 4 → XX → 1 → B → A → D → C → A → C → B → D → B → A → 6 | Use A, B, C or D • 100.00% | Passed (replay) |
| EX07 | Lowercase | Fresh session | Enter sequence and check lowercase | 1 → S1 → Ira → CSE → 4 → b → a → d → c → a → c → b → d → b → a → 6 | 100.00% | Passed (replay) |
| EX08 | Zero marks | Fresh session | Enter sequence and check zero marks | 1 → S1 → Ira → CSE → 4 → A → B → A → A → B → B → A → C → A → B → 6 | Marks 0/10 \| 0.00% | Passed (replay) |
| EX09 | Partial | Fresh session | Enter sequence and check partial | 1 → S1 → Ira → CSE → 4 → A → A → A → A → A → A → A → A → A → A → 6 | Correct 3 \| Incorrect 7 • 30.00% | Passed (replay) |
| EX10 | Latest | Fresh session | Enter sequence and check latest | 1 → S1 → Ira → CSE → 4 → B → A → D → C → A → C → B → D → B → A → 5 → 6 | 100.00% • 100.00% | Passed (replay) |
| EX11 | Repeat attempt | Fresh session | Enter sequence and check repeat attempt | 1 → S1 → Ira → CSE → 4 → B → A → D → C → A → C → B → D → B → A → 4 → 6 | Attempt already recorded | Passed (replay) |
| EX12 | Select existing | Fresh session | Enter sequence and check select existing | 1 → S1 → Ira → CSE → 1 → s1 → 2 → 6 | Selected existing student S1 • Ira \| CSE | Passed (replay) |
| EX13 | Independent results | Fresh session | Enter sequence and check independent results | 1 → S1 → Ira → CSE → 4 → B → A → D → C → A → C → B → D → B → A → 1 → S2 → Adi → IT → 5 → 6 | Registered S2 • No result yet | Passed (replay) |
| EX14 | Missing bank | Remove sample_data.csv | Launch and inspect output | None | Cannot load data/sample_data.csv | Passed (replay) |
| EX15 | Malformed row | Replace line 2 with bad | Launch and inspect output | None | Invalid question at line 2 | Passed (replay) |
| EX16 | Short bank | Keep header and nine rows | Launch and inspect output | None | Need at least 10 questions | Passed (replay) |
| EX17 | Duplicate ID | Copy line 2 over line 3 | Launch and inspect output | None | Invalid question at line 3 | Passed (replay) |
| EX18 | Menu recovery | Fresh session | Enter sequence and check menu recovery | x → 0 → 99 → 6 | Enter a whole number • Goodbye. | Passed (replay) |
| EX19 | End of input | Close standard input at menu | Launch and inspect output | None | Input closed. Goodbye. | Passed (replay) |
| EX20 | Exit | Fresh session | Enter sequence and check exit | 6 | Goodbye. | Passed (replay) |

| EX21 | Random paper contains distinct questions | Fresh session with the 30-row bank | Register and start an exam; record the ten displayed question IDs/prompts | 1 → S1 → Ira → CSE → 4 → ten valid answers → 6 | Exactly 10 questions are presented; no question ID appears twice. Different fresh runs may select different questions. | Not run in this change |
| EX22 | Bank contains exactly ten | Disposable copy with header and exactly ten valid unique rows | Start a fresh session and complete the paper | 1 → S1 → Ira → CSE → 4 → ten valid answers → 6 | All ten available questions are presented once; startup succeeds. | Not run in this change |
