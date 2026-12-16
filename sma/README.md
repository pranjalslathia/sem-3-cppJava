# Student Management System

A simple desktop application built using **Java Swing** and **SQLite** for a college Object-Oriented Programming (OOP) assignment. It allows users to add, view, search, update, and delete student records with permanent database storage.

## Objectives

- Build a clean desktop GUI using Java Swing.
- Apply basic OOP concepts (Model, DAO, and GUI separation).
- Store and manage student records permanently in an SQLite database using JDBC.

## Technologies Used

- **Language:** Java (JDK 17+)
- **GUI:** Java Swing (`JFrame`, `JPanel`, `JTable`, `JOptionPane`)
- **Database:** SQLite (`lib/sqlite-jdbc.jar`)
- **Database Connectivity:** JDBC with `PreparedStatement`

## Project Structure

```text
├── src/
│   ├── Main.java                 # Application entry point
│   ├── Student.java              # Student model class (attributes, getters, setters)
│   ├── DatabaseConnection.java   # Connects to SQLite and creates the students table
│   ├── StudentDAO.java           # Handles Add, View, Search, Update, and Delete queries
│   └── MainFrame.java            # Main Swing GUI window
├── lib/
│   └── sqlite-jdbc.jar           # SQLite JDBC driver
├── database/
│   └── student_management.db     # SQLite database file (created automatically)
└── README.md
```

## Database Table (`students`)

The database and `students` table are created automatically when the application starts:

| Column | Type | Constraint |
| :--- | :--- | :--- |
| `id` | `INTEGER` | `PRIMARY KEY AUTOINCREMENT` |
| `name` | `TEXT` | `NOT NULL` |
| `roll_number` | `TEXT` | `UNIQUE NOT NULL` |
| `email` | `TEXT` | |
| `phone` | `TEXT` | |
| `course` | `TEXT` | |
| `semester` | `INTEGER` | |
| `gender` | `TEXT` | |

## Features

1. **Dashboard:** Displays total registered students and quick navigation buttons.
2. **Add Student:** Form with auto-generated ID, input validation, and duplicate roll number check.
3. **View & Search Students:** Displays all records in a `JTable` with search by name, roll number, or course.
4. **Update Student:** Select a row and click **Edit Selected** to load and update student details.
5. **Delete Student:** Select a row and click **Delete Selected** with a confirmation dialog.

## How to Compile and Run

Open a terminal in the project root folder:

```bash
mkdir -p out
javac -cp lib/sqlite-jdbc.jar -d out src/*.java
java --enable-native-access=ALL-UNNAMED -cp out:lib/sqlite-jdbc.jar Main
```

*(On Windows, use `;` instead of `:` in `-cp`: `-cp out;lib/sqlite-jdbc.jar`.)*
