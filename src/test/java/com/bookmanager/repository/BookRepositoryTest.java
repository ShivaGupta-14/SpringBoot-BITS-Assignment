package com.bookmanager.repository;

import com.bookmanager.entity.Author;
import com.bookmanager.entity.Book;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
class BookRepositoryTest {

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private AuthorRepository authorRepository;

    private Author savedAuthor;

    @BeforeEach
    void setUp() {
        savedAuthor = authorRepository.save(new Author("Test Author", "testauthor@mail.com", "India"));
    }

    @Test
    void testSaveBook() {
        Book book = new Book("Test Book", "978-1111111111", 19.99, savedAuthor);
        Book saved = bookRepository.save(book);

        assertNotNull(saved.getId());
        assertEquals("Test Book", saved.getTitle());
        assertEquals("978-1111111111", saved.getIsbn());
    }

    @Test
    void testFindAllBooks() {
        bookRepository.save(new Book("Book One", "978-2222222222", 10.00, savedAuthor));
        bookRepository.save(new Book("Book Two", "978-3333333333", 15.00, savedAuthor));

        List<Book> books = bookRepository.findAll();

        assertTrue(books.size() >= 2);
    }

    @Test
    void testFindBookById() {
        Book book = new Book("Find This Book", "978-4444444444", 25.00, savedAuthor);
        Book saved = bookRepository.save(book);

        Optional<Book> found = bookRepository.findById(saved.getId());

        assertTrue(found.isPresent());
        assertEquals("Find This Book", found.get().getTitle());
    }

    @Test
    void testFindBooksWithAuthors() {
        bookRepository.save(new Book("Join Book", "978-5555555555", 30.00, savedAuthor));

        List<Object[]> results = bookRepository.findBooksWithAuthors();

        assertFalse(results.isEmpty());
        Object[] row = results.get(0);
        assertEquals(5, row.length);
        assertEquals("Join Book", row[0]);
        assertEquals("Test Author", row[3]);
    }

    @Test
    void testUpdateBook() {
        Book book = new Book("Old Title", "978-6666666666", 20.00, savedAuthor);
        Book saved = bookRepository.save(book);

        saved.setTitle("Updated Title");
        saved.setPrice(22.00);
        Book updated = bookRepository.save(saved);

        assertEquals("Updated Title", updated.getTitle());
        assertEquals(22.00, updated.getPrice());
    }
}
