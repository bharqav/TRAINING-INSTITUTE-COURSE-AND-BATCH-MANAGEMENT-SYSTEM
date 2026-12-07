# Test results — 5 December 2026

Environment: Windows, Java 21, Angular 20, Spring Boot 3.5.7 and MySQL Community Server 8.4.9. The server ran on 127.0.0.1:3307 with its data directory in the ignored local project folder. All records used for this test are fictional.

| Scenario | Result | Evidence |
| --- | --- | --- |
| Angular production build | Pass (CSS budget warning) | Terminal build output |
| Backend integration test suite, H2 | Pass | Maven test output |
| Create, search, view and update course via UI | Pass | 02–04 |
| Create trainer and two students, schedule batch | Pass | 05 |
| Enrol student and view roster / capacity | Pass | 08 |
| Enrol another student in full batch | Rejected as expected | 06 |
| Mark a present day and calculate percentage | Pass | 07 |
| Withdraw enrolment; capacity returns to 0/1 | Pass | 09 |
| Delete unreferenced record | Pass | 11 |
| Delete referenced batch and create an empty course | Rejected as expected (HTTP 400) | API checks |
| Change batch dates and trainer, then restore | Pass via REST API | API check |
| Restart MySQL and backend; read edited course, withdrawn enrolment and 100% attendance | Pass | API check after restart |
| Verify five tables, persisted course rows and four foreign keys on MySQL | Pass | 16–17, MySQL Workbench |
| GET endpoint | Pass | 10 shows browser response |

The screenshot files are in `screenshots/`; their numbered names correspond to the evidence column. Screenshots 01–09 and 11 show the real browser workflow; 10 shows the actual API response in a browser, 12 shows the project folder, and 13–15 show actual successful Postman GET, POST and PUT/deactivation requests. Screenshots 16–17 show MySQL Workbench with the five tables, persisted sample rows and four foreign-key relationships. The refreshed desktop, tablet and mobile screens are saved as `refined-*.png`.

## Current UI retest — 6 December 2026

The refactored Angular application was tested against the same local MySQL-backed API. Screenshots 18–27 show the current dashboard, create/list/edit/detail, email and phone field messages, batch-date validation, updated batch trainer/date detail, confirmation dialog and deletion. Screenshots 32–34 show full-batch rejection, attendance and roster in the current UI. The tests restored the batch's original trainer and date and the demonstration enrolment's withdrawn status, and deleted only their own temporary course. Screenshots 28–31 show frontend and backend source and configuration directories. Angular build and backend H2 integration tests passed; the production build reports bundle and CSS budget warnings.

The final create test also verifies that one save sends exactly one POST request. The production-only npm audit reported zero known vulnerabilities on 6 December 2026; the full install audit reported development-dependency advisories (15 moderate and 1 high). These audit results can change as advisories and dependencies change.

## Rubric feature verification — 6 December 2026

The production Angular build and Spring Boot H2 integration test passed. A browser test against the running MySQL-backed application verified direct Angular navigation to courses and batches, a filtered CSV download containing the selected persisted course, rejection of whitespace-only required input, and a calendar download containing the selected persisted batch and its date range. See screenshots `35-csv-export.png`, `36-whitespace-validation.png`, and `37-calendar-export.png`. The Angular build still reports bundle and component CSS budget warnings. The evaluator decides whether the added features satisfy the additional-features criterion.

## Live review retest - 7 December 2026

The initial two-request last-seat test exposed overbooking under MySQL repeatable-read isolation. After changing enrolment checks to locking reads, a simultaneous retest through Vercel accepted one request (201) and rejected the other (400). A two-day attendance update returned 50%; an out-of-range attendance date, invalid batch dates, duplicate course code and negative fee/duration were rejected, and a nonexistent record returned 404. Temporary fictional records were deleted. The H2 Maven workflow test also passed. Test script: `scripts/verify-live-review.cjs`.
