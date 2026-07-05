package com.oasisinfobyte.library.controller;

import com.oasisinfobyte.library.model.Book;
import com.oasisinfobyte.library.model.Role;
import com.oasisinfobyte.library.model.User;
import com.oasisinfobyte.library.repository.ContactMessageRepository;
import com.oasisinfobyte.library.service.BookService;
import com.oasisinfobyte.library.service.IssueService;
import com.oasisinfobyte.library.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private BookService bookService;

    @Autowired
    private IssueService issueService;

    @Autowired
    private UserService userService;

    @Autowired
    private ContactMessageRepository contactMessageRepository;

    /** Ensures only a logged-in ADMIN can access these pages. */
    private User requireAdmin(HttpSession session) {
        User user = (User) session.getAttribute("loggedInUser");
        if (user == null || user.getRole() != Role.ADMIN) {
            return null;
        }
        return user;
    }

    @GetMapping("/dashboard")
    public String dashboard(HttpSession session, Model model) {
        User admin = requireAdmin(session);
        if (admin == null) return "redirect:/login";

        model.addAttribute("admin", admin);
        model.addAttribute("totalBooks", bookService.getAllBooks().size());
        model.addAttribute("totalIssued", issueService.getAllIssuedBooks().size());
        model.addAttribute("totalMembers", userService.getAllMembers().size());
        model.addAttribute("totalReservations", issueService.getAllReservations().size());
        return "admin-dashboard";
    }

    // ---------- BOOK MANAGEMENT ----------

    @GetMapping("/books")
    public String listBooks(HttpSession session, Model model) {
        if (requireAdmin(session) == null) return "redirect:/login";
        model.addAttribute("books", bookService.getAllBooks());
        return "admin-books";
    }

    @GetMapping("/books/add")
    public String showAddBookForm(HttpSession session, Model model) {
        if (requireAdmin(session) == null) return "redirect:/login";
        model.addAttribute("book", new Book());
        return "book-form";
    }

    @PostMapping("/books/add")
    public String addBook(@ModelAttribute Book book, HttpSession session) {
        if (requireAdmin(session) == null) return "redirect:/login";
        bookService.addBook(book);
        return "redirect:/admin/books";
    }

    @GetMapping("/books/edit/{id}")
    public String showEditBookForm(@PathVariable Long id, HttpSession session, Model model) {
        if (requireAdmin(session) == null) return "redirect:/login";
        model.addAttribute("book", bookService.getBookById(id).orElse(new Book()));
        return "book-form";
    }

    @PostMapping("/books/edit/{id}")
    public String editBook(@PathVariable Long id, @ModelAttribute Book book, HttpSession session) {
        if (requireAdmin(session) == null) return "redirect:/login";
        book.setId(id);
        bookService.updateBook(book);
        return "redirect:/admin/books";
    }

    @PostMapping("/books/delete/{id}")
    public String deleteBook(@PathVariable Long id, HttpSession session) {
        if (requireAdmin(session) == null) return "redirect:/login";
        bookService.deleteBook(id);
        return "redirect:/admin/books";
    }

    // ---------- ISSUED BOOKS / FINES ----------

    @GetMapping("/issued")
    public String viewIssuedBooks(HttpSession session, Model model) {
        if (requireAdmin(session) == null) return "redirect:/login";
        model.addAttribute("records", issueService.getAllRecords());
        return "admin-issued";
    }

    @PostMapping("/issued/mark-fine-paid/{id}")
    public String markFinePaid(@PathVariable Long id, HttpSession session) {
        if (requireAdmin(session) == null) return "redirect:/login";
        issueService.markFinePaid(id);
        return "redirect:/admin/issued";
    }

    // ---------- MEMBERS ----------

    @GetMapping("/members")
    public String viewMembers(HttpSession session, Model model) {
        if (requireAdmin(session) == null) return "redirect:/login";
        model.addAttribute("members", userService.getAllMembers());
        return "admin-members";
    }

    // ---------- CONTACT / QUERY MESSAGES ----------

    @GetMapping("/messages")
    public String viewMessages(HttpSession session, Model model) {
        if (requireAdmin(session) == null) return "redirect:/login";
        model.addAttribute("messages", contactMessageRepository.findAll());
        return "admin-messages";
    }
}
