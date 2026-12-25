# Income and Expense Tracker

A small Java desktop app for keeping track of money coming in and going out. I made it in 2024, in an early semester of college, for a project presentation we got about a week notice for, so it does the basics and not much more.

![The app window with five sample records and the balance at the bottom](docs/preview.svg)
<sub>Drawn from the screenshot in my project report.</sub>

## What it does

- Add income or an expense, with a category and a description
- Delete a record
- See your balance, total income and total expense
- Save your records to a file and load them again later

## Run it

You need a JDK, version 8 or newer.

```bash
javac IncomeExpenseTracker.java
java IncomeExpenseTracker
```

## Good to know

- Records are only kept if you press **Save**. They go into `records.txt` in the same folder.
- **Load** replaces whatever is in the table.
- The code here isn't my original one. It was rebuilt with AI help to match the screenshot in my old report.

MIT license.
