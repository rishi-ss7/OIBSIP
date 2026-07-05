package com.oasisinfobyte.library.controller;

import com.oasisinfobyte.library.model.Book;
import com.oasisinfobyte.library.model.ContactMessage;
import com.oasisinfobyte.library.model.User;
import com.oasisinfobyte.library.repository.ContactMessageRepository;
import com.oasisinfobyte.library.service.BookService;
import com.oasisinfobyte.library.service.IssueService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/user")
public class UserController {

    @Autowired
    private BookService bookService;

    @Autowired
    private IssueService issueService;

    @Autowired
    private ContactMessageRepository contactMessageRepository;

    private User requireLogin(HttpSession session) {
        return (User) session.getAttribute("loggedInUser");
    }

    @GetMapping("/dashboard")
    public String dashboard(HttpSession session, Model model) {
        User user = requireLogin(session);
        if (user == null) return "redirect:/login";

        model.addAttribute("user", user);
        model.addAttribute("myIssuedBooks", issueService.getIssuedBooksForUser(user));
        return "user-dashboard";
    }

    @GetMapping("/catalog")
    public String catalog(@RequestParam(required = false) String keyword,
                           HttpSession session, Model model) {
        User user = requireLogin(session);
        if (user == null) return "redirect:/login";

        model.addAttribute("user", user);
        model.addAttribute("books", bookService.searchBooks(keyword));
        model.addAttribute("keyword", keyword);
        return "catalog";
    }

    @PostMapping("/issue/{bookId}")
    public String issueBook(@PathVariable Long bookId, HttpSession session, Model model) {
        User user = requireLogin(session);
        if (user == null) return "redirect:/login";

        Book book = bookService.getBookById(bookId).orElse(null);
        String result = "Book not found.";
        if (book != null) {
            result = issueService.issueBook(book, user);
        }
        return "redirect:/user/catalog?message=" + (result.equals("SUCCESS") ? "Book issued successfully!" : result);
    }

    @PostMapping("/reserve/{bookId}")
    public String reserveBook(@PathVariable Long bookId, HttpSession session) {
        User user = requireLogin(session);
        if (user == null) return "redirect:/login";

        Book book = bookService.getBookById(bookId).orElse(null);
        if (book != null) {
            issueService.reserveBook(book, user);
        }
        return "redirect:/user/catalog?message=Book+reserved!+We+will+notify+you+when+it's+available.";
    }

    @PostMapping("/return/{issueRecordId}")
    public String returnBook(@PathVariable Long issueRecordId, HttpSession session) {
        User user = requireLogin(session);
        if (user == null) return "redirect:/login";

        issueService.returnBook(issueRecordId);
        return "redirect:/user/dashboard";
    }

    @GetMapping("/contact")
    public String showContactForm(HttpSession session, Model model) {
        User user = requireLogin(session);
        if (user == null) return "redirect:/login";
        model.addAttribute("user", user);
        return "contact";
    }

    @PostMapping("/contact")
    public String submitContact(@RequestParam String message, HttpSession session, Model model) {
        User user = requireLogin(session);
        if (user == null) return "redirect:/login";

        contactMessageRepository.save(new ContactMessage(user.getName(), user.getEmail(), message));
        model.addAttribute("user", user);
        model.addAttribute("success", "Your message has been sent to the library admin.");
        return "contact";
    }
}
