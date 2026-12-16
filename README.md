# AstroDash
A Java desktop application built for CISC 191 that filters historical rocket launch data based on user parameters and displays detailed mission statistics.

## Features
- Loads 4,324 launches from `Space_Corrected.csv` (Kaggle space missions dataset).
- Filter by organization and mission status. The two filters work together, and "All" turns a filter off.
- Click a launch to see its date, organization, rocket, location, payload, status, and cost.
- Export the launches currently shown to a text file.

## Running
Open the project in Eclipse and run `Main`. Keep `Space_Corrected.csv` in the project folder.
The JUnit 5 tests are in the `*Test.java` files in `src`.

## Design (MVC)
| Class | Role |
|-------|------|
| `Launch` | Model: one launch mission |
| `LaunchDatabase` | Model: stores and filters launches |
| `CSVManager` | Reads the CSV and writes exports |
| `DashboardFrame` | View: the Swing window (extends `JFrame`) |
| `LaunchTableModel` | Read-only table model (extends `DefaultTableModel`) |
| `AppController` | Controller: handles dropdown, row-selection, and export events |
| `Main` | Loads the data and opens the window |

See `AI_LOG.md` for the AI prompts used during Week 6.
