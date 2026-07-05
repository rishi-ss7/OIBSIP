package com.oasisinfobyte.library.repository;

import com.oasisinfobyte.library.model.Book;
import com.oasisinfobyte.library.model.IssueRecord;
import com.oasisinfobyte.library.model.IssueStatus;
import com.oasisinfobyte.library.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface IssueRecordRepository extends JpaRepository<IssueRecord, Long> {
    List<IssueRecord> findByUser(User user);
    List<IssueRecord> findByStatus(IssueStatus status);
    Optional<IssueRecord> findByBookAndUserAndStatus(Book book, User user, IssueStatus status);
    List<IssueRecord> findByBookAndStatus(Book book, IssueStatus status);
}
