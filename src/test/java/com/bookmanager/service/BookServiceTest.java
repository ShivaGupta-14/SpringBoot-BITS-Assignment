package com.bookmanager.service;

import com.bookmanager.entity.Author;
import com.bookmanager.entity.Book;
import com.bookmanager.repository.BookRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookServiceTest {

    @Mock
    private BookRepository bookRepository;

    @InjectMocks
    private BookService bookService;

    @Test
    void testGetAllBooks() {
        Author author = new Author("Author", "author@mail.com", "India");
        Book b1 = new Book("Book A", "978-1111111111", 10.0, author);
        Book b2 = new Book("Book B", "978-2222222222", 20.0, author);
        when(bookRepository.findAll()).thenReturn(Arrays.asList(b1, b2));

        List<Book> result = bookService.getAllBooks();

        assertEquals(2, result.size());
        verify(bookRepository, times(1)).findAll();
    }

    @Test
    void testGetBookById() {
        Author author = new Author("Author", "author@mail.com", "India");
        Book book = new Book("Book A", "978-1111111111", 10.0, author);
        book.setId(1L);
        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));

        Optional<Book> result = bookService.getBookById(1L);

        assertTrue(result.isPresent());
        assertEquals("Book A", result.get().getTitle());
        verify(bookRepository, times(1)).findById(1L);
    }

    @Test
    void testGetBookByIdNotFound() {
        when(bookRepository.findById(99L)).thenReturn(Optional.empty());

        Optional<Book> result = bookService.getBookById(99L);

        assertFalse(result.isPresent());
    }

    @Test
    void testSaveBook() {
        Author author = new Author("Author", "author@mail.com", "India");
        Book book = new Book("New Book", "978-3333333333", 15.0, author);
        when(bookRepository.save(book)).thenReturn(book);

        Book result = bookService.saveBook(book);

        assertEquals("New Book", result.getTitle());
        verify(bookRepository, times(1)).save(book);
    }

    @Test
    void testUpdateBook() {
        Author author = new Author("Author", "author@mail.com", "India");
        Book book = new Book("Updated Book", "978-4444444444", 18.0, author);
        book.setId(1L);
        when(bookRepository.save(book)).thenReturn(book);

        Book result = bookService.updateBook(book);

        assertEquals("Updated Book", result.getTitle());
        verify(bookRepository, times(1)).save(book);
    }

    @Test
    void testGetBooksWithAuthors() {
        Object[] row1 = {"Book A", "978-1111111111", 10.0, "Author A", "a@mail.com"};
        Object[] row2 = {"Book B", "978-2222222222", 20.0, "Author B", "b@mail.com"};
        when(bookRepository.findBooksWithAuthors()).thenReturn(Arrays.asList(row1, row2));

        List<Object[]> result = bookService.getBooksWithAuthors();

        assertEquals(2, result.size());
        assertEquals("Book A", result.get(0)[0]);
        assertEquals("Author B", result.get(1)[3]);
        verify(bookRepository, times(1)).findBooksWithAuthors();
    }
}
