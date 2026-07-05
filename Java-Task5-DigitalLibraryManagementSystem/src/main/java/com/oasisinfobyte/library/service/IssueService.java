package com.oasisinfobyte.library.service;

import com.oasisinfobyte.library.model.*;
import com.oasisinfobyte.library.repository.BookRepository;
import com.oasisinfobyte.library.repository.IssueRecordRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

@Service
public class IssueService {

    private static final int LOAN_PERIOD_DAYS = 14;
    private static final double FINE_PER_DAY = 5.0; // Rs. 5 per day overdue

    @Autowired
    private IssueRecordRepository issueRecordRepository;

    @Autowired
    private BookRepository bookRepository;

    /** Issue a book to a user. Decrements available quantity. */
    public String issueBook(Book book, User user) {
        if (book.getAvailableQuantity() <= 0) {
            return "This book is currently unavailable. You may place an advance booking instead.";
        }
        book.setAvailableQuantity(book.getAvailableQuantity() - 1);
        bookRepository.save(book);

        IssueRecord record = new IssueRecord(
                book, user, LocalDate.now(), LocalDate.now().plusDays(LOAN_PERIOD_DAYS), IssueStatus.ISSUED);
        issueRecordRepository.save(record);
        return "SUCCESS";
    }

    /** Return a book. Calculates fine if overdue. Increments available quantity. */
    public String returnBook(Long issueRecordId) {
        Optional<IssueRecord> recordOpt = issueRecordRepository.findById(issueRecordId);
        if (recordOpt.isEmpty()) {
            return "Issue record not found.";
        }
        IssueRecord record = recordOpt.get();
        if (record.getStatus() != IssueStatus.ISSUED) {
            return "This book is not currently issued.";
        }

        record.setReturnDate(LocalDate.now());
        long overdueDays = ChronoUnit.DAYS.between(record.getDueDate(), LocalDate.now());
        if (overdueDays > 0) {
            record.setFineAmount(overdueDays * FINE_PER_DAY);
        }
        record.setStatus(IssueStatus.RETURNED);
        issueRecordRepository.save(record);

        Book book = record.getBook();
        book.setAvailableQuantity(book.getAvailableQuantity() + 1);
        bookRepository.save(book);

        return "SUCCESS";
    }

    /** Place an advance booking/reservation for a book that is currently fully issued out. */
    public String reserveBook(Book book, User user) {
        IssueRecord record = new IssueRecord(book, user, LocalDate.now(), null, IssueStatus.RESERVED);
        issueRecordRepository.save(record);
        return "SUCCESS";
    }

    public List<IssueRecord> getIssuedBooksForUser(User user) {
        return issueRecordRepository.findByUser(user);
    }

    public List<IssueRecord> getAllIssuedBooks() {
        return issueRecordRepository.findByStatus(IssueStatus.ISSUED);
    }

    public List<IssueRecord> getAllReservations() {
        return issueRecordRepository.findByStatus(IssueStatus.RESERVED);
    }

    public List<IssueRecord> getAllRecords() {
        return issueRecordRepository.findAll();
    }

    public void markFinePaid(Long issueRecordId) {
        issueRecordRepository.findById(issueRecordId).ifPresent(r -> {
            r.setFinePaid(true);
            issueRecordRepository.save(r);
        });
    }
}
