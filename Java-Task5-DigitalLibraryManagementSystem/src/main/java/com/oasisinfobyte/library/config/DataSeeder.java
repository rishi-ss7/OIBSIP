package com.oasisinfobyte.library.config;

import com.oasisinfobyte.library.model.Book;
import com.oasisinfobyte.library.repository.BookRepository;
import com.oasisinfobyte.library.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * Seeds the database with a default Admin account and a few demo books
 * so the evaluator can log in and test the system immediately.
 */
@Component
public class DataSeeder implements CommandLineRunner {

    @Autowired
    private UserService userService;

    @Autowired
    private BookRepository bookRepository;

    @Override
    public void run(String... args) {
        userService.ensureAdminExists();

        if (bookRepository.count() == 0) {
            bookRepository.save(new Book("Clean Code", "Robert C. Martin", "9780132350884", "Programming", 3));
            bookRepository.save(new Book("The Alchemist", "Paulo Coelho", "9780061122415", "Fiction", 2));
            bookRepository.save(new Book("Sapiens", "Yuval Noah Harari", "9780062316097", "Non-Fiction", 2));
            bookRepository.save(new Book("Introduction to Algorithms", "Thomas H. Cormen", "9780262033848", "Computer Science", 1));
            bookRepository.save(new Book("Atomic Habits", "James Clear", "9780735211292", "Self-Help", 4));
        }
    }
}
