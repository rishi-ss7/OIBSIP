# Task 5 · Digital Library Management System

**Track:** Java Development — Oasis Infobyte SIP

## Objective
A web-based library management system with separate **Admin** and **User**
roles. Admin manages the book catalogue and members; Users browse books,
issue/return them, place advance bookings when a book is unavailable, pay
fines for late returns, and raise queries via a contact form.

## Tech Stack
- Java 17, Spring Boot 3.2.5
- Spring Web (MVC) + Thymeleaf (server-rendered HTML/CSS)
- Spring Data JPA + H2 (file-based, zero-setup database — easy to switch to MySQL)
- Session-based authentication (`HttpSession`), passwords hashed with SHA-256

## Project Structure
```
src/main/java/com/oasisinfobyte/library/
 ├─ model/          -> User, Book, IssueRecord, ContactMessage, Role, IssueStatus
 ├─ repository/     -> Spring Data JPA repositories
 ├─ service/        -> UserService, BookService, IssueService, PasswordUtil
 ├─ controller/     -> AuthController, UserController, AdminController
 └─ config/         -> DataSeeder (creates default admin + demo books on first run)
src/main/resources/
 ├─ templates/       -> Thymeleaf HTML pages
 ├─ static/css/      -> style.css
 └─ application.properties
```

## How to Run
```bash
mvn spring-boot:run
```
Then open **http://localhost:8080** in your browser.

> Requires internet access on first run so Maven can download Spring Boot
> dependencies from Maven Central.

## Demo Logins (auto-seeded on first run)
| Role  | Email                     | Password  |
|-------|---------------------------|-----------|
| Admin | admin@oasisinfobyte.com   | admin123  |
| User  | *(register your own via the Register page)* | — |

5 demo books are also pre-loaded (Clean Code, The Alchemist, Sapiens, etc.)

## Switching to MySQL
`pom.xml` and `application.properties` both contain a commented-out MySQL
configuration block — uncomment it, set your DB credentials, and comment out
the H2 config to use MySQL instead.

## Features Implemented

### Admin Module
- [x] Admin login (separate from user registration flow)
- [x] Add new book: title, author, ISBN, category, quantity
- [x] Edit or delete existing book records
- [x] View all issued books and their due dates
- [x] View and manage all registered member accounts
- [x] Fine management: mark fines as paid

### User Module
- [x] User registration and login
- [x] Browse book catalogue by category / search by title or author
- [x] Issue a book (decrements available quantity, records due date — 14-day loan period)
- [x] Return a book (increments available quantity)
- [x] Fine generation: automatically calculated if return is overdue (₹5/day)
- [x] Advance booking: reserve a book that is currently issued to another user
- [x] Contact/query form (stored in DB; visible to admin in the admin panel)

## Notes / Design Decisions
- **Password hashing:** SHA-256 is used (documented in `PasswordUtil.java`) to
  avoid plain-text passwords while keeping the dependency list minimal. For a
  production system, `BCryptPasswordEncoder` (Spring Security) is recommended.
- **Session-based auth** (no Spring Security) keeps the codebase simple enough
  to walk through in a demo video while still enforcing admin-only routes
  (`requireAdmin()` check in `AdminController`).
- **Fine logic:** ₹5/day is charged for each day past the 14-day due date,
  calculated automatically when the book is returned (`IssueService.returnBook`).
