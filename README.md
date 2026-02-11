# University Payroll Management System

A Java Swing-based application for managing university employee payrolls, integrating with MongoDB for data persistence.

## Features

- **Employee Management:** Add detailed records for Teachers, Officers, and Staff.
- **Employee List:** View all employees in a tabular format.
- **Salary Adjustment:** Double-click on an employee in the list to update their Basic Salary, Allowances, and Deductions.
- **Payroll Processing:** Calculate and store monthly salaries, enforcing sequential payment order.
- **Salary Receipts:** Generate detailed pay slips for individual employees and save them as PDFs.
- **Reports:** Generate salary breakdown reports by Faculty, Department, or Designation and save them as PDFs.
- **PDF Generation:** Automatically save receipts and reports as centered, formatted PDFs in the Downloads folder.
- **Auto-fill Year:** The current year is automatically pre-filled in all year input fields for convenience.
- **Interactive UI:** Enhanced tab navigation with hover effects.

## Project Structure

The project follows a standard MVC-like architecture:

```
PayrollSystem/
├── src/com/university/payroll/
│   ├── dao/          # Data Access Objects (Database logic)
│   ├── model/        # Data Models (Employee, PayrollRecord, etc.)
│   ├── ui/           # Swing User Interface Panels
│   └── test/         # Helper scripts for data population
├── lib/              # External JAR dependencies (MongoDB Driver)
├── bin/              # Compiled .class files
├── install_dependency.sh # Script to download dependencies
├── compile.sh        # Script to compile the project
└── run.sh            # Script to run the application
```

### Key Components

- **DAO (`com.university.payroll.dao`)**:
  - `EmployeeDAO`: Handles CRUD operations for employees.
  - `PayrollDAO`: Manages salary processing and report generation.
  - `DatabaseConnection`: Singleton class for MongoDB connection.

- **Model (`com.university.payroll.model`)**:
  - `Employee` (Abstract): Base class for all employees.
  - `Teacher`, `Officer`, `Staff`: Concrete implementations.
  - `PayrollRecord`: Represents a processed salary record.

- **UI (`com.university.payroll.ui`)**:
  - `MainFrame`: The main application window with tabs.
  - `AddEmployeePanel`: Form to add new employees with validation.
  - `ViewEmployeeListPanel`: Displays employee list and handles updates.
  - `ProcessSalaryPanel`: Interface to trigger monthly payroll processing.
  - `SalaryReceiptPanel`: View individual salary details.
  - `ReportsPanel`: Generate summary reports.

## Prerequisites

- Java Development Kit (JDK) 8 or higher.
- MongoDB installed and running locally on port `27017`.

## How to Run

1.  **Start MongoDB:** Ensure your MongoDB service is running.
2.  **Open Terminal:** Navigate to the project root directory.
3.  **Install Dependencies (First time only):**
    ```bash
    ./install_dependency.sh
    # Downloads MongoDB Driver and OpenPDF library to lib/
    ```
4.  **Compile and Run:**
    ```bash
    ./compile.sh && ./run.sh
    ```

## Development Notes

- **Input Validation:** The application includes validation for numeric fields (Age, Salary, Phone) and Email regex patterns.
- **Database:** Accesses the `university_payroll` database in MongoDB.
