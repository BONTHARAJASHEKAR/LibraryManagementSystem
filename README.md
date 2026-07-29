# Library Management System

A console-based Library Management System built in Java, demonstrating core
Object-Oriented Programming principles alongside Generics, Custom Exceptions,
Collections, and File I/O.

## Features

- Add, issue, return, and search library items
- Supports multiple item types (Books, Magazines) with different borrowing rules
- Transaction log automatically saved to and reloaded from a file
- Proper error handling for invalid or unavailable items

## Concepts Demonstrated

- **Abstraction & Inheritance** — `LibraryItem` is an abstract base class;
  `Book` and `Magazine` extend it with their own rules
- **Polymorphism** — items are processed uniformly regardless of their
  actual subclass
- **Encapsulation** — fields are private/protected, accessed only through
  controlled methods
- **Generics** — a single `Repository<T extends LibraryItem>` class handles
  any library item type
- **Custom Exceptions** — `BookNotFoundException` and
  `BookNotAvailableException` provide meaningful error handling
- **Collections** — `HashMap` and `ArrayList` used for storage and logging
- **File I/O** — transaction history is persisted to and read back from disk

## How to Run

```bash
cd src
javac LibraryManagementSystem.java
java LibraryManagementSystem
```

## Sample Output

```
---- All Library Items ----
B001 | Effective Java | Issued: false | Max days: 14
M001 | National Geographic | Issued: false | Max days: 7
B002 | Clean Code | Issued: false | Max days: 14

---- Issuing Items ----
Issued successfully: Effective Java | Return within 14 days
Error: Effective Java is already issued
Error: No item found with ID: M999
```