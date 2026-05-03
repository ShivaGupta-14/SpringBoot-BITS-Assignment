package com.bookmanager.controller;

import com.bookmanager.entity.Author;
import com.bookmanager.entity.Book;
import com.bookmanager.service.AuthorService;
import com.bookmanager.service.BookService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/books")
public class BookController {

    @Autowired
    private BookService bookService;

    @Autowired
    private AuthorService authorService;

    @GetMapping
    public String listBooks(Model model) {
        model.addAttribute("books", bookService.getAllBooks());
        return "book-list";
    }

    @GetMapping("/new")
    public String showAddForm(Model model) {
        model.addAttribute("book", new Book());
        model.addAttribute("authors", authorService.getAllAuthors());
        return "book-form";
    }

    @PostMapping("/save")
    public String saveBook(@ModelAttribute Book book, @RequestParam Long authorId,
                           RedirectAttributes redirectAttributes) {
        try {
            Optional<Author> author = authorService.getAuthorById(authorId);
            if (author.isPresent()) {
                book.setAuthor(author.get());
                bookService.saveBook(book);
                redirectAttributes.addFlashAttribute("success", "Book added successfully.");
            }
        } catch (DataIntegrityViolationException e) {
            redirectAttributes.addFlashAttribute("error", "Could not save book. ISBN might already exist.");
            return "redirect:/books/new";
        }
        return "redirect:/books";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        Optional<Book> book = bookService.getBookById(id);
        if (book.isPresent()) {
            model.addAttribute("book", book.get());
            model.addAttribute("authors", authorService.getAllAuthors());
            return "book-edit";
        }
        return "redirect:/books";
    }

    @PostMapping("/update")
    public String updateBook(@ModelAttribute Book book, @RequestParam Long authorId,
                             RedirectAttributes redirectAttributes) {
        try {
            Optional<Author> author = authorService.getAuthorById(authorId);
            if (author.isPresent()) {
                book.setAuthor(author.get());
                bookService.updateBook(book);
                redirectAttributes.addFlashAttribute("success", "Book updated successfully.");
            }
        } catch (DataIntegrityViolationException e) {
            redirectAttributes.addFlashAttribute("error", "Could not update book. ISBN might already exist.");
            return "redirect:/books/edit/" + book.getId();
        }
        return "redirect:/books";
    }

    @GetMapping("/with-authors")
    public String listBooksWithAuthors(Model model) {
        List<Object[]> results = bookService.getBooksWithAuthors();
        model.addAttribute("results", results);
        return "book-author-list";
    }
}
