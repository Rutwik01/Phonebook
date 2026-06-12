# Java Phonebook CLI Application

A command-line Phonebook application built in pure Java with no external libraries or backend frameworks.
Supports adding, updating, deleting, viewing, and searching contacts, with automatic file-based persistence via JSON.

---

## How to Run

### Prerequisites
- Java 8 or higher installed
- All 4 `.java` files in the same folder

### Compile

```bash
javac Contact.java JsonStorage.java PhonebookService.java PhonebookCLI.java
```

### Run

```bash
java PhonebookCLI
```

A `contacts.json` file will be auto-created in the same directory and will persist your data across runs.

---

## Features

| Option | Feature |
|--------|---------|
| 1 | Add a new contact (name, phone, optional email & address) |
| 2 | Update an existing contact by ID (partial update supported) |
| 3 | Delete a contact by ID (with confirmation prompt) |
| 4 | View all contacts (sorted A–Z by name) |
| 5 | Search contacts by name, phone, email, or address |
| 6 | View a single contact by ID |
| 0 | Exit |

---

## Project Structure

```
phonebook/
├── Contact.java           # Domain model (POJO)
├── JsonStorage.java       # Persistence layer (JSON file read/write)
├── PhonebookService.java  # Business logic layer (CRUD + validation)
├── PhonebookCLI.java      # Presentation layer (CLI menu + user I/O)
├── contacts.json          # Auto-generated data file (created on first run)
└── README.md
```

---

## Key Design Decisions

### 1. Layered Architecture
The application is split into three distinct layers:

- **PhonebookCLI** — handles all user input/output. Contains zero business logic.
- **PhonebookService** — owns all business rules: validation, duplicate detection, CRUD operations, search.
- **JsonStorage** — handles reading and writing to disk. Completely decoupled from business logic.
- **Contact** — a plain data model (POJO) with no dependencies.

This separation ensures each class has a single responsibility and layers can be swapped independently (e.g., swap JSON for a database without touching the service or CLI).

### 2. No External Libraries
The JSON serializer and deserializer are hand-rolled using character-by-character parsing. This satisfies the constraint of using no backend frameworks while still achieving file persistence.

### 3. Custom Exceptions
`PhonebookService.ValidationException` and `PhonebookService.NotFoundException` are used instead of generic exceptions or error strings, enabling the CLI layer to catch specific failure types and display appropriate messages.

### 4. Partial Updates
On update, pressing Enter without entering a value keeps the existing field unchanged. Only fields with new input are updated. This is achieved by passing `null` for unchanged fields in the service layer.

### 5. Duplicate Phone Detection
The service rejects any add or update that would result in two contacts sharing the same phone number.

### 6. Input Validation
- Name: required, max 100 characters
- Phone: required, 7–15 digits (spaces, dashes, `+`, parentheses allowed)
- Email and address: optional

---

## Data Storage

**File-based persistence using JSON.**

- Storage file: `contacts.json` (created automatically in the working directory)
- The file is read once at startup into an in-memory `List<Contact>`
- After every mutating operation (add, update, delete), the full list is written back to disk
- The JSON format is hand-serialized/deserialized — no external libraries (e.g., no Gson/Jackson)

### Sample `contacts.json`

```json
[
  {"id":"C4821","name":"Alice Sharma","phone":"9876543210","email":"alice@gmail.com","address":"Pune"},
  {"id":"C3107","name":"Bob Mehta","phone":"9123456789","email":"","address":""}
]
```

---

## Assumptions

- Contact IDs are auto-generated (format: `C` + 4 random digits) and are not user-editable.
- Phone numbers are treated as strings to preserve leading zeros and international formats.
- The application is single-user and single-threaded; no concurrency handling is implemented.
- Data is saved to the same directory from which the program is run.
