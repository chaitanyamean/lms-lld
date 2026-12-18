package com.library;

import com.library.branch.LibraryBranch;
import com.library.branch.LibrarySystem;
import com.library.enums.Genre;
import com.library.factory.StandardBookFactory;
import com.library.model.*;
import com.library.observer.EmailNotificationObserver;
import com.library.observer.SmsNotificationObserver;
import com.library.recommendation.*;
import com.library.repository.*;
import com.library.service.*;

import java.util.List;

/**
 * Entry point that demonstrates every feature of the Library Management System:
 *
 *  1.  Multi-branch setup
 *  2.  Book catalog management   (add / search / update)
 *  3.  Patron registration
 *  4.  Checkout & return          (LendingService)
 *  5.  Reservation + notification (ReservationService + Observer pattern)
 *  6.  Book transfer between branches
 *  7.  Recommendation system      (Strategy pattern — genre, author, hybrid)
 */
public class Main {

    public static void main(String[] args) {

        // ── 1. Wire up repositories ────────────────────────────────────────────
        BookRepository         bookRepo         = new InMemoryBookRepository();
        PatronRepository       patronRepo        = new InMemoryPatronRepository();
        BorrowRecordRepository borrowRecordRepo  = new InMemoryBorrowRecordRepository();
        ReservationRepository  reservationRepo   = new InMemoryReservationRepository();

        // ── 2. Wire up services ────────────────────────────────────────────────
        CatalogService     catalogService     = new CatalogService(bookRepo, new StandardBookFactory());
        PatronService      patronService      = new PatronService(patronRepo);
        LendingService     lendingService     = new LendingService(bookRepo, patronRepo, borrowRecordRepo);
        ReservationService reservationService = new ReservationService(reservationRepo, patronRepo);
        RecommendationService recommendationService = new RecommendationService(
                bookRepo, patronRepo, new GenreBasedRecommendationStrategy());

        // Wire return callback: when a book is returned, ReservationService is notified
        lendingService.setReturnCallback(reservationService);

        // ── 3. Set up multi-branch system ──────────────────────────────────────
        LibrarySystem librarySystem = new LibrarySystem(bookRepo);
        LibraryBranch mainBranch   = librarySystem.addBranch("MAIN",   "Main Branch",    "123 Library Ave");
        LibraryBranch northBranch  = librarySystem.addBranch("NORTH",  "North Branch",   "456 North St");

        separator("BRANCH SETUP");
        librarySystem.getAllBranches().forEach(b -> System.out.println("  " + b));

        // ── 4. Add books to catalog ────────────────────────────────────────────
        separator("BOOK CATALOG");

        catalogService.addBook("ISBN-001", "Clean Code",              "Robert C. Martin", 2008, Genre.TECHNOLOGY);
        catalogService.addBook("ISBN-002", "The Pragmatic Programmer", "Andrew Hunt",      1999, Genre.TECHNOLOGY);
        catalogService.addBook("ISBN-003", "Dune",                     "Frank Herbert",    1965, Genre.FICTION);
        catalogService.addBook("ISBN-004", "Foundation",               "Isaac Asimov",     1951, Genre.SCIENCE);
        catalogService.addBook("ISBN-005", "Sapiens",                  "Yuval Noah Harari",2011, Genre.HISTORY);
        catalogService.addBook("ISBN-006", "The Martian",              "Andy Weir",        2011, Genre.SCIENCE);
        catalogService.addBook("ISBN-007", "Refactoring",              "Martin Fowler",    1999, Genre.TECHNOLOGY);
        catalogService.addBook("ISBN-008", "Design Patterns",          "Gang of Four",     1994, Genre.TECHNOLOGY);

        // Add physical copies to branches
        BookCopy copy001a = catalogService.addCopy("ISBN-001", "MAIN");
        BookCopy copy001b = catalogService.addCopy("ISBN-001", "NORTH");  // second copy at north
        BookCopy copy002  = catalogService.addCopy("ISBN-002", "MAIN");
        BookCopy copy003  = catalogService.addCopy("ISBN-003", "MAIN");
        BookCopy copy004  = catalogService.addCopy("ISBN-004", "NORTH");
        BookCopy copy005  = catalogService.addCopy("ISBN-005", "MAIN");
        BookCopy copy006  = catalogService.addCopy("ISBN-006", "NORTH");
        BookCopy copy007  = catalogService.addCopy("ISBN-007", "MAIN");
        BookCopy copy008  = catalogService.addCopy("ISBN-008", "MAIN");

        System.out.println("Catalog size: " + catalogService.findAllBooks().size() + " books");

        // ── 5. Search ──────────────────────────────────────────────────────────
        separator("BOOK SEARCH");

        System.out.println("Search by author 'Martin':");
        catalogService.findByAuthor("Martin")
                .forEach(b -> System.out.println("  " + b));

        System.out.println("Search by title 'code':");
        catalogService.findByTitle("code")
                .forEach(b -> System.out.println("  " + b));

        System.out.println("Find by ISBN-004:");
        System.out.println("  " + catalogService.findByIsbn("ISBN-004"));

        // ── 6. Register patrons ────────────────────────────────────────────────
        separator("PATRON REGISTRATION");

        Patron alice = patronService.registerPatron("Alice Smith",   "alice@email.com",  "555-0001");
        Patron bob   = patronService.registerPatron("Bob Johnson",   "bob@email.com",    "555-0002");
        Patron carol = patronService.registerPatron("Carol White",   "carol@email.com",  "555-0003");

        System.out.println("Registered: " + alice);
        System.out.println("Registered: " + bob);
        System.out.println("Registered: " + carol);

        // ── 7. Checkout ────────────────────────────────────────────────────────
        separator("CHECKOUT");

        BorrowRecord r1 = lendingService.checkOut(alice.getPatronId(), "ISBN-001", "MAIN");
        BorrowRecord r2 = lendingService.checkOut(alice.getPatronId(), "ISBN-002", "MAIN");
        BorrowRecord r3 = lendingService.checkOut(bob.getPatronId(),   "ISBN-003", "MAIN");
        BorrowRecord r4 = lendingService.checkOut(carol.getPatronId(), "ISBN-005", "MAIN");

        System.out.println("Alice checked out: " + r1);
        System.out.println("Alice checked out: " + r2);
        System.out.println("Bob   checked out: " + r3);
        System.out.println("Carol checked out: " + r4);

        System.out.println("\nAvailable copies of ISBN-001 at MAIN: "
                + catalogService.findAvailableCopies("ISBN-001").size());   // should be 0 (only copy at MAIN is gone)

        // ── 8. Reservation + Observer notification ────────────────────────────
        separator("RESERVATION & OBSERVER NOTIFICATION");

        // ISBN-001 is currently borrowed by Alice — Bob wants to reserve it
        EmailNotificationObserver bobEmail = new EmailNotificationObserver(bob.getEmail());
        SmsNotificationObserver   bobSms   = new SmsNotificationObserver(bob.getPhone());

        // Bob reserves via email channel
        Reservation res1 = reservationService.reserve(bob.getPatronId(), "ISBN-001", bobEmail);
        System.out.println("Bob reserved: " + res1);

        // Carol also reserves the same book — she gets SMS
        Reservation res2 = reservationService.reserve(carol.getPatronId(), "ISBN-001", bobSms);
        System.out.println("Carol reserved: " + res2);

        System.out.println("Pending reservations for ISBN-001: "
                + reservationService.getPendingReservationsForIsbn("ISBN-001").size());

        // Alice returns the book → triggers Observer chain
        System.out.println("\nAlice returns ISBN-001 (copy: " + copy001a.getCopyId() + ")");
        lendingService.returnBook(copy001a.getCopyId());
        // ^ this internally calls reservationService.onBookReturned() which notifies Bob (first in queue)

        System.out.println("Pending reservations for ISBN-001 after return: "
                + reservationService.getPendingReservationsForIsbn("ISBN-001").size()); // Carol still pending

        // ── 9. Book transfer between branches ─────────────────────────────────
        separator("BRANCH TRANSFER");

        System.out.println("ISBN-004 copies before transfer: "
                + librarySystem.getSystemWideCopies("ISBN-004"));

        librarySystem.transferCopy(copy004.getCopyId(), "MAIN");

        System.out.println("ISBN-004 copy branch after transfer: " + copy004.getBranchId());
        System.out.println("ISBN-004 available at MAIN: "
                + catalogService.findAvailableCopies("ISBN-004").size());

        // ── 10. Borrow history ─────────────────────────────────────────────────
        separator("BORROW HISTORY");

        System.out.println("Alice's full borrow history:");
        lendingService.getBorrowHistory(alice.getPatronId())
                .forEach(r -> System.out.println("  " + r));

        System.out.println("\nAlice's active borrows:");
        lendingService.getActiveBorrows(alice.getPatronId())
                .forEach(r -> System.out.println("  " + r));

        // ── 11. Recommendations — Strategy pattern demo ────────────────────────
        separator("RECOMMENDATIONS (Strategy Pattern)");

        // Alice has borrowed TECHNOLOGY books — genre strategy should recommend more
        System.out.println("Alice's top genre: " + alice.getTopGenre());

        System.out.println("\n[Genre-Based Strategy] Recommendations for Alice:");
        recommendationService.recommend(alice.getPatronId(), 3)
                .forEach(b -> System.out.println("  → " + b.getTitle() + " (" + b.getGenre() + ")"));

        // Switch to author-based strategy at runtime
        recommendationService.setStrategy(new AuthorBasedRecommendationStrategy());
        System.out.println("\n[Author-Based Strategy] Recommendations for Alice:");
        recommendationService.recommend(alice.getPatronId(), 3)
                .forEach(b -> System.out.println("  → " + b.getTitle() + " by " + b.getAuthor()));

        // Switch to hybrid strategy
        recommendationService.setStrategy(new HybridRecommendationStrategy());
        System.out.println("\n[Hybrid Strategy] Recommendations for Alice:");
        recommendationService.recommend(alice.getPatronId(), 4)
                .forEach(b -> System.out.println("  → " + b.getTitle() + " (" + b.getGenre() + ")"));

        // Bob has FICTION borrow history
        System.out.println("\n[Genre-Based Strategy] Recommendations for Bob:");
        recommendationService.setStrategy(new GenreBasedRecommendationStrategy());
        recommendationService.recommend(bob.getPatronId(), 3)
                .forEach(b -> System.out.println("  → " + b.getTitle() + " (" + b.getGenre() + ")"));

        // ── 12. Update book metadata ───────────────────────────────────────────
        separator("UPDATE BOOK");

        Book cleanCode = catalogService.findByIsbn("ISBN-001");
        cleanCode.setTitle("Clean Code (2nd Ed.)");
        catalogService.updateBook(cleanCode);
        System.out.println("Updated: " + catalogService.findByIsbn("ISBN-001"));

        // ── 13. Update patron info ─────────────────────────────────────────────
        separator("UPDATE PATRON");

        alice.setPhone("555-9999");
        patronService.updatePatron(alice);
        System.out.println("Updated Alice: " + patronService.findById(alice.getPatronId()));

        separator("DEMO COMPLETE");
    }

    // ── Utility ────────────────────────────────────────────────────────────────

    private static void separator(String title) {
        System.out.println("\n" + "=".repeat(60));
        System.out.println("  " + title);
        System.out.println("=".repeat(60));
    }
}
