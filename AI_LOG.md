# AstroDash – Week 6 AI Prompt Log

For the final week, the instructor asked us to use an AI coding agent to audit the
code, improve repeated code and the use of inheritance, add file headers and Javadoc,
and finish the GUI. This file records the prompts I gave the agent (Claude, by
Anthropic, run in Claude Code), what each prompt was for, and what came of it.

Date: December 16, 2026

## Summary of prompts

| # | My prompt | Goal | Result |
|---|-----------|------|--------|
| 1 | *(Uploaded my Week 5 project page and pasted the instructor's announcement)* "what can I change from my project with this new announcement the professor dropped?" | Find out what to change for the final submission. | The agent read my project page and the code. It found that `DashboardFrame.java` had never been committed, so the repo didn't compile. It listed changes by priority: finishing the GUI with AppController, repeated code (`filterByOrg` and `filterByStatus` were almost the same, and Main had two copied loops), the inheritance audit, headers and Javadoc, and keeping this prompt log. |
| 2 | "oops, forgot to actually commit the dashboardframe class last week, just did that, could you please go through it too" | Review the GUI class I had just committed. | The agent ran the GUI and took a screenshot. Problems it found: the components were local variables, so a controller couldn't reach them. Adding "All" changed Main's lists, the opposite of what my Week 5 journal said. Table cells could be edited. `setVisible(true)` was called before the components were added. The details panel had big gaps, and the Date column was cut off. The header still had the template placeholders. |
| 3 | "Start Week 6 changes" | Have the agent make the changes. | Four commits, described below. Tests went from 21 to 35, and all pass. |

## What prompt 3 changed

### 1. Repeated code in the model (`LaunchDatabase`)
- `filterByOrg` and `filterByStatus` had the same loop. They are now one method,
  `filter(org, status)`, which applies both filters at once. The GUI needed that
  anyway, because the two dropdowns have to work together.
- Main had two copied loops to build the lists of distinct organizations and statuses.
  These are now `getDistinctOrgs()` and `getDistinctStatuses()` in `LaunchDatabase`.
  Both share one helper that takes the field to read as a `Function` (for example
  `Launch::getOrg`). The lists are sorted alphabetically for the dropdowns.
- Added the constants `ALL` and `COLUMN_NAMES`, so the GUI and the model can't
  disagree about the filter word or the column order.

### 2. Cleanup in `CSVManager`
- Every method is static, so the constructor is now private.
- `exportToFile` is now `public`, matching `loadFromCSV`.
- It checks for a null list or file name directly, instead of catching
  `NullPointerException`.

### 3. A working GUI (`AppController`, `LaunchTableModel`, `DashboardFrame`, `Main`)
- **AppController** (new) implements `ActionListener` and `ListSelectionListener`:
  - Changing either dropdown filters the table.
  - Clicking a row shows all seven fields of that launch in the details panel.
  - Export asks for a file name and writes the launches currently shown, then
    shows whether the save worked.
- **LaunchTableModel** (new) extends `DefaultTableModel` and overrides
  `isCellEditable` to return false, so the table is read-only.
- **DashboardFrame**:
  - Components are now fields, and AppController reaches them through methods.
  - The lists passed in are copied before "All" is added.
  - The details panel lists its fields from the top down and wraps long payload names.
  - A cost of 0 shows as "Not listed".
  - The Date column is wider.
  - A "Showing N launches" count sits at the bottom left.
- **Main** loads the CSV and shows an error dialog if the file is missing. It
  builds the window on the Event Dispatch Thread with `SwingUtilities.invokeLater`.
- **New tests:** `LaunchTableModelTest`, and `AppControllerTest`. The second one
  builds a real window (never shown) and checks that the filters, the combined
  filters and row selection all update the view.

### 4. Headers and Javadoc
- Every file has the same header: author, other contributors (the AI help is
  credited there), references, and version date.
- Every class, method and field has Javadoc. Running
  `javadoc -private -Xdoclint:all` reports no warnings.

## Inheritance and interfaces after the audit

| Class | Relationship |
|-------|--------------|
| `DashboardFrame` | is-a `JFrame` |
| `LaunchTableModel` | is-a `DefaultTableModel` (overrides `isCellEditable`) |
| `AppController` | is-a `ActionListener`, is-a `ListSelectionListener` |
| `LaunchDatabase` | has-a `ArrayList<Launch>` (aggregation) |
| `AppController` | has-a `LaunchDatabase` and a `DashboardFrame` (MVC controller) |

## Screenshots

- `docs/screenshots/week5-before.png`: the Week 5 GUI before the changes.
- `docs/screenshots/week6-all-launches.png`: the finished GUI at startup, showing all 4,324 launches.
- `docs/screenshots/week6-filtered-with-details.png`: SpaceX and Success selected (94 launches), with a row selected and its details shown.
