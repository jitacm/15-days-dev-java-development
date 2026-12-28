# EmployeeDesk manual checks

Run [the build commands](../README.md#compilation-instructions). Start a fresh process for each row. For file changes use a disposable project copy and restore the original after each run.

Enter values in sequence, pressing Enter after each arrow-separated value. A blank means a space. Check the expected fragments in order except for unordered overview rows. The status records a scripted replay on Linux with OpenJDK 17. Spacing and machine-local dates may vary.

| ID | Scenario | Preconditions | Steps | Input | Expected fragments | Verification |
|---|---|---|---|---|---|---|
| EM01 | Registration | Fresh session | Enter sequence and check registration | 1 → Ira → IT → Analyst → 50100.55 → 0000000222 → 2024-02-29 → 3 → 1011 → 7 | Registered employee 1011 • 1011 \| Ira | Passed (replay) |
| EM02 | Second ID | Fresh session | Enter sequence and check second id | 1 → Ira → IT → Analyst → 50100.55 → 0000000222 → 2024-02-29 → 1 → Ira → IT → Analyst → 50100.55 → 0000000222 → 2024-02-29 → 6 → 7 | Registered employee 1012 • Employees: 12 | Passed (replay) |
| EM03 | Salary recovery | Fresh session | Enter sequence and check salary recovery | 1 → Ira → IT → Analyst → -1 → 0 → x → 1.111 → 0.01 → 0000000001 → 2024-01-01 → 5 → 1011 → 7 | Use a positive number • Monthly INR 0.01 | Passed (replay) |
| EM04 | List | Fresh session | Enter sequence and check list | 2 → 7 | Mira Sen • Ria Ali | Passed (replay) |
| EM05 | Lookup | Fresh session | Enter sequence and check lookup | 3 → 1001 → 7 | Mira Sen \| Design \| Designer | Passed (replay) |
| EM06 | Unknown employee | Fresh session | Enter sequence and check unknown employee | 3 → 9999 → 7 | Employee not found | Passed (replay) |
| EM07 | Edit | Fresh session | Enter sequence and check edit | 4 → 1002 → Manager → 1 → 3 → 1002 → 7 | Updated designation to Manager • Sales \| Manager | Passed (replay) |
| EM08 | Decline edit | Fresh session | Enter sequence and check decline edit | 4 → 1001 → Lead → 2 → 3 → 1001 → 7 | No changes. • Design \| Designer | Passed (replay) |
| EM09 | Salary | Fresh session | Enter sequence and check salary | 5 → 1001 → 7 | Monthly INR 42000.00 | Passed (replay) |
| EM10 | Count | Fresh session | Enter sequence and check count | 6 → 7 | Employees: 10 | Passed (replay) |
| EM11 | Blank name | Fresh session | Enter sequence and check blank name | 1 → blank → Ira → IT → Dev → 500 → 0000000001 → 2020-01-01 → 7 | Enter nonblank • Registered employee | Passed (replay) |
| EM12 | Invalid date | Fresh session | Enter sequence and check invalid date | 1 → Ira → IT → Dev → 500 → 0000000001 → 2023-02-29 → 2024-02-29 → 7 | Enter a valid date • Registered employee | Passed (replay) |
| EM13 | Phone length | Fresh session | Enter sequence and check phone length | 1 → Ira → IT → Dev → 500 → abc → 0000000001 → 2020-01-01 → 7 | Enter exactly 10 digits • Registered employee | Passed (replay) |
| EM14 | ID range | Fresh session | Enter sequence and check id range | 3 → 0 → 1001 → 7 | Enter a whole number • Mira Sen | Passed (replay) |
| EM15 | Missing salary record | Fresh session | Enter sequence and check missing salary record | 5 → 88 → 7 | Employee not found | Passed (replay) |
| EM16 | Menu recovery | Fresh session | Enter sequence and check menu recovery | x → 0 → 99 → 7 | Enter a whole number • Goodbye. | Passed (replay) |
| EM17 | End of input | Close standard input at menu | Launch and inspect output | None | Input closed. Goodbye. | Passed (replay) |
| EM18 | Exit | Fresh session | Enter sequence and check exit | 7 | Goodbye. | Passed (replay) |
| EM19 | Clipped directory text | Fresh session | Enter sequence and check that only the list is shortened | 1 → Ira → IT → Principal Platform Engineer → 500 → 0000000222 → 2024-01-01 → 2 → 3 → 1011 → 7 | Principal Platform Eng... • IT \| Principal Platform Engineer | Passed (Windows, OpenJDK 17) |
| EM20 | Exact column width | Fresh session | Enter sequence and check a 25-character title | 1 → Ira → IT → Senior Software Developer → 500 → 0000000222 → 2024-01-01 → 2 → 7 | Senior Software Developer | Passed (Windows, OpenJDK 17) |
