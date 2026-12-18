# Library Management System — LLD

A pure Java Low-Level Design implementation of a Library Management System.  
No frameworks, no dependency injection containers — just clean OOP, SOLID principles, and design patterns.

---

## Table of Contents

1. [Features](#features)
2. [Project Structure](#project-structure)
3. [Design Patterns Used](#design-patterns-used)
4. [SOLID Principles Applied](#solid-principles-applied)
5. [Class Diagram](#class-diagram)
6. [How to Run](#how-to-run)
7. [Package Overview](#package-overview)

---

## Features

| Feature | Details |
|---|---|
| Book Management | Add, remove, update books; search by title, author, or ISBN |
| Physical Copies | Multiple `BookCopy` instances per book, each with its own status lifecycle |
| Patron Management | Register, update, remove patrons; track genre preferences automatically |
| Checkout & Return | Borrow a copy from a branch; 14-day default lending period |
| Borrow History | Per-patron full history + active-borrows view |
| Reservation System | FIFO queue per ISBN; patron notified when copy becomes available |
| Notifications | Email and SMS notification channels via Observer pattern |
| Multi-Branch | Register branches; transfer available copies between branches |
| Recommendations | Genre-based, author-based, and hybrid strategies; swappable at runtime |
| Logging | SLF4J + Logback; DEBUG for domain events, INFO for key transactions |

---

## Project Structure

```
lms-lld/
├── pom.xml
└── src/main/
    ├── resources/
    │   └── logback.xml
    └── java/com/library/
        ├── Main.java                          # Demo entry point
        ├── enums/
        │   ├── BookStatus.java                # AVAILABLE, BORROWED, RESERVED, TRANSFERRED, LOST
        │   └── Genre.java                     # 12 genre constants
        ├── model/
        │   ├── Book.java                      # Catalog entry (logical book)
        │   ├── BookCopy.java                  # Physical copy at a branch
        │   ├── BorrowRecord.java              # Single checkout transaction
        │   ├── Patron.java                    # Library member + borrow history + preferences
        │   └── Reservation.java               # Reservation with PENDING/FULFILLED/CANCELLED status
        ├── exception/
        │   ├── LibraryException.java          # Base unchecked exception
        │   ├── BookNotFoundException.java
        │   ├── BookNotAvailableException.java
        │   └── PatronNotFoundException.java
        ├── observer/
        │   ├── BookAvailabilityObserver.java  # Observer interface
        │   ├── BookAvailabilitySubject.java   # Subject interface
        │   ├── EmailNotificationObserver.java # Concrete: email channel
        │   └── SmsNotificationObserver.java   # Concrete: SMS channel
        ├── factory/
        │   ├── BookFactory.java               # Factory interface
        │   └── StandardBookFactory.java       # Concrete: physical book
        ├── repository/
        │   ├── BookRepository.java            # Interface: catalog + copy inventory
        │   ├── InMemoryBookRepository.java
        │   ├── PatronRepository.java          # Interface
        │   ├── InMemoryPatronRepository.java
        │   ├── BorrowRecordRepository.java    # Interface
        │   ├── InMemoryBorrowRecordRepository.java
        │   ├── ReservationRepository.java     # Interface
        │   └── InMemoryReservationRepository.java
        ├── service/
        │   ├── CatalogService.java            # Book catalog + copy management
        │   ├── PatronService.java             # Patron CRUD
        │   ├── LendingService.java            # Checkout, return, history
        │   └── ReservationService.java        # Reserve, notify, implements Subject + ReturnCallback
        ├── branch/
        │   ├── LibraryBranch.java             # Branch metadata
        │   └── LibrarySystem.java             # Multi-branch manager + transfer
        └── recommendation/
            ├── RecommendationStrategy.java    # Strategy interface
            ├── GenreBasedRecommendationStrategy.java
            ├── AuthorBasedRecommendationStrategy.java
            ├── HybridRecommendationStrategy.java
            └── RecommendationService.java     # Context — holds and delegates to strategy
```

---

## Design Patterns Used

### 1. Observer Pattern
**Location:** `com.library.observer` + `ReservationService`

When a borrowed book is returned, the `LendingService` calls `ReservationService.onBookReturned()`.  
`ReservationService` implements `BookAvailabilitySubject` and maintains a per-ISBN list of `BookAvailabilityObserver` instances. The first observer in the queue (FIFO) is notified and removed.

```
BookAvailabilitySubject (interface)
        ▲
ReservationService  ──notifies──▶  BookAvailabilityObserver (interface)
                                          ▲               ▲
                               EmailNotification   SmsNotification
```

### 2. Factory Method Pattern
**Location:** `com.library.factory`

`BookFactory` interface abstracts book construction. `CatalogService` depends on `BookFactory`, not on `new Book(...)`. Adding `EBookFactory` or `AudioBookFactory` requires no changes to existing service code.

```
BookFactory (interface)
      ▲
StandardBookFactory
```

### 3. Strategy Pattern
**Location:** `com.library.recommendation`

`RecommendationService` holds a `RecommendationStrategy` reference and delegates to it. The algorithm can be swapped at runtime via `setStrategy()`.

```
RecommendationService ──uses──▶ RecommendationStrategy (interface)
                                       ▲         ▲          ▲
                             GenreBased  AuthorBased   Hybrid
```

---

## SOLID Principles Applied

| Principle | Where |
|---|---|
| **S** — Single Responsibility | `CatalogService` handles catalog only; `LendingService` handles lending only; `PatronService` handles patron CRUD only |
| **O** — Open/Closed | New recommendation algorithms → new Strategy class, no existing code touched. New book types → new Factory class |
| **L** — Liskov Substitution | All `BookAvailabilityObserver` implementations are interchangeable; all `RecommendationStrategy` implementations are interchangeable |
| **I** — Interface Segregation | Repositories are split by concern (`BookRepository`, `PatronRepository`, `BorrowRecordRepository`, `ReservationRepository`) |
| **D** — Dependency Inversion | Service classes depend on repository *interfaces*, not concrete HashMap implementations |

---

## Class Diagram

```
┌─────────────────────────────────────────────────────────────────────────────┐
│                          ENUMS                                              │
│  BookStatus: AVAILABLE, BORROWED, RESERVED, TRANSFERRED, LOST               │
│  Genre: FICTION, NON_FICTION, SCIENCE, TECHNOLOGY, HISTORY, ...             │
└─────────────────────────────────────────────────────────────────────────────┘

┌──────────────┐        ┌──────────────┐        ┌────────────────┐
│    Book      │1──────*│  BookCopy    │        │ BorrowRecord   │
│──────────────│        │──────────────│        │────────────────│
│ isbn (PK)    │        │ copyId (PK)  │        │ recordId (PK)  │
│ title        │        │ book ──────▶ │        │ patronId       │
│ author       │        │ status       │        │ copyId         │
│ pubYear      │        │ branchId     │        │ isbn           │
│ genre        │        └──────────────┘        │ borrowDate     │
└──────────────┘                                │ dueDate        │
                                                │ returnDate     │
                                                └────────────────┘

┌──────────────────────┐        ┌──────────────────┐
│       Patron         │        │   Reservation    │
│──────────────────────│        │──────────────────│
│ patronId (PK)        │        │ reservationId    │
│ name                 │        │ patronId         │
│ email                │        │ isbn             │
│ phone                │        │ reservationDate  │
│ borrowHistory: List  │        │ status           │
│ genrePreferences:Map │        │  PENDING         │
└──────────────────────┘        │  FULFILLED       │
                                │  CANCELLED       │
                                └──────────────────┘

┌──────────────────────────────────────────────────────────────────────────┐
│                        REPOSITORY LAYER                                  │
│                                                                          │
│  <<interface>>          <<interface>>        <<interface>>               │
│  BookRepository         PatronRepository     BorrowRecordRepository      │
│       ▲                       ▲                     ▲                   │
│  InMemoryBookRepo    InMemoryPatronRepo   InMemoryBorrowRecordRepo       │
│                                                                          │
│  <<interface>>                                                           │
│  ReservationRepository                                                   │
│       ▲                                                                  │
│  InMemoryReservationRepo (LinkedHashMap — FIFO order preserved)         │
└──────────────────────────────────────────────────────────────────────────┘

┌──────────────────────────────────────────────────────────────────────────┐
│                         SERVICE LAYER                                    │
│                                                                          │
│  CatalogService                                                          │
│    - depends on: BookRepository, BookFactory                             │
│    - add/remove/update/search books; manage copies                       │
│                                                                          │
│  PatronService                                                           │
│    - depends on: PatronRepository                                        │
│    - register, update, lookup patrons                                    │
│                                                                          │
│  LendingService                                                          │
│    - depends on: BookRepository, PatronRepository, BorrowRecordRepo      │
│    - checkOut(patronId, isbn, branchId) → BorrowRecord                  │
│    - returnBook(copyId) → BorrowRecord, fires ReturnCallback             │
│    - <<inner interface>> ReturnCallback (functional interface)           │
│                                                                          │
│  ReservationService                                                      │
│    - implements BookAvailabilitySubject                                  │
│    - implements LendingService.ReturnCallback                            │
│    - reserve(patronId, isbn, observer) → Reservation                    │
│    - onBookReturned(isbn, copyId) → fulfils first FIFO reservation,     │
│                                      calls notifyObservers()             │
└──────────────────────────────────────────────────────────────────────────┘

┌──────────────────────────────────────────────────────────────────────────┐
│                       OBSERVER PATTERN                                   │
│                                                                          │
│  <<interface>>                    <<interface>>                          │
│  BookAvailabilitySubject          BookAvailabilityObserver               │
│  + registerObserver(isbn, obs)    + onBookAvailable(isbn, patronId)      │
│  + removeObserver(isbn, obs)              ▲              ▲               │
│  + notifyObservers(isbn, patronId)  EmailNotification  SmsNotification   │
│          ▲                                                               │
│  ReservationService                                                      │
└──────────────────────────────────────────────────────────────────────────┘

┌──────────────────────────────────────────────────────────────────────────┐
│                       FACTORY PATTERN                                    │
│                                                                          │
│  <<interface>>                                                           │
│  BookFactory                                                             │
│  + createBook(isbn, title, author, year, genre) : Book                  │
│          ▲                                                               │
│  StandardBookFactory                                                     │
└──────────────────────────────────────────────────────────────────────────┘

┌──────────────────────────────────────────────────────────────────────────┐
│                       STRATEGY PATTERN                                   │
│                                                                          │
│  RecommendationService                                                   │
│  - strategy: RecommendationStrategy   ◄── swappable at runtime          │
│  + recommend(patronId, limit) : List<Book>                               │
│  + setStrategy(strategy)                                                 │
│                                                                          │
│  <<interface>>                                                           │
│  RecommendationStrategy                                                  │
│  + recommend(patron, allBooks, limit) : List<Book>                      │
│          ▲                 ▲                    ▲                        │
│  GenreBased        AuthorBased            Hybrid                        │
│  (ranks genres     (ranks authors         (interleaves                   │
│   by borrow count)  by read frequency)     genre + author)               │
└──────────────────────────────────────────────────────────────────────────┘

┌──────────────────────────────────────────────────────────────────────────┐
│                       BRANCH LAYER                                       │
│                                                                          │
│  LibrarySystem                      LibraryBranch                       │
│  - branches: Map<id, Branch>        - branchId                          │
│  + addBranch(id, name, addr)        - name                              │
│  + transferCopy(copyId, targetId)   - address                           │
│  + getAllBranches()                                                      │
│  + getCopiesAtBranch(branchId)                                          │
│  + getSystemWideCopies(isbn)                                             │
└──────────────────────────────────────────────────────────────────────────┘
```

---

## How to Run

### Prerequisites
- Java 17+
- Maven 3.8+

### Build and run

```bash
# Clone the repository
git clone https://github.com/<your-username>/lms-lld.git
cd lms-lld

# Compile
mvn compile

# Run the demo
mvn exec:java -Dexec.mainClass="com.library.Main"
```

### Expected output highlights
```
============================================================
  CHECKOUT
============================================================
CHECKOUT — patron: ..., copy: ..., due: ...

============================================================
  RESERVATION & OBSERVER NOTIFICATION
============================================================
[EMAIL NOTIFICATION] To: bob@email.com | Patron: ... | Book (ISBN: ISBN-001) is now available...

============================================================
  RECOMMENDATIONS (Strategy Pattern)
============================================================
[Genre-Based Strategy] Recommendations for Alice:
  → Refactoring (TECHNOLOGY)
  → Design Patterns (TECHNOLOGY)
```

---

## Key Design Decisions

**Book vs BookCopy separation** — A `Book` is the catalog entry (one per ISBN). A `BookCopy` is a physical copy that lives at a branch and has an independent status. This allows multiple copies of the same title to be borrowed concurrently across branches.

**LendingService ↔ ReservationService decoupling** — `LendingService` knows nothing about `ReservationService`. It fires a `ReturnCallback` (a functional interface) on return. `ReservationService` implements that interface and is wired in by `Main`. This prevents a circular service dependency.

**FIFO reservation queue** — `InMemoryReservationRepository` uses `LinkedHashMap` which preserves insertion order. `findPendingByIsbn` returns reservations in arrival order, so the patron who reserved first is always notified first.

**Strategy swappable at runtime** — `RecommendationService.setStrategy()` lets the application switch from genre-based to author-based to hybrid without restarting or rebuilding anything.
