# Task Tracker CLI

A simple command line app to track and manage your tasks, built with plain Java (no external libraries).
Tasks are stored in a local `tasks.json` file.

Project idea from [roadmap.sh](https://roadmap.sh/projects/task-tracker).

## Features

- Add, update, and delete tasks
- Mark tasks as `in-progress` or `done`
- List all tasks, or filter by status (`todo`, `in-progress`, `done`)
- Tasks saved in a JSON file (created automatically)

## Requirements

- Java 17 or newer

## Installation

```bash
git clone https://github.com/Marsa38/task-tracker.git
cd task-tracker
```

## Usage

Run commands with:

```bash
java TaskCli.java <command> [arguments]
```

### Commands

```bash
# Add a new task
java TaskCli.java add "Buy groceries"
# Task added successfully (ID: 1)

# Update a task
java TaskCli.java update 1 "Buy groceries and cook dinner"

# Delete a task
java TaskCli.java delete 1

# Change status
java TaskCli.java mark-in-progress 1
java TaskCli.java mark-done 1

# List tasks
java TaskCli.java list
java TaskCli.java list todo
java TaskCli.java list in-progress
java TaskCli.java list done
```

## Task Properties

| Field | Description |
|---|---|
| `id` | Unique task identifier |
| `description` | Short description of the task |
| `status` | `todo`, `in-progress`, or `done` |
| `createdAt` | Date and time the task was created |
| `updatedAt` | Date and time of the last update |

## Example `tasks.json`

```json
[
  {"id": 1, "description": "Buy groceries", "status": "todo", "createdAt": "2026-12-13 10:30:00", "updatedAt": "2026-12-13 10:30:00"}
]
```

## What I Learned

- Reading command line arguments
- Working with files using `java.nio.file`
- Parsing and writing JSON manually with Regex
- Object-oriented design and error handling
- Using Git and GitHub
