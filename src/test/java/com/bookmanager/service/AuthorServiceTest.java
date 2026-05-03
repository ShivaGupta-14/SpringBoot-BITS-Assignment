package com.bookmanager.service;

import com.bookmanager.entity.Author;
import com.bookmanager.repository.AuthorRepository;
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
class AuthorServiceTest {

    @Mock
    private AuthorRepository authorRepository;

    @InjectMocks
    private AuthorService authorService;

    @Test
    void testGetAllAuthors() {
        Author a1 = new Author("Author A", "a@mail.com", "India");
        Author a2 = new Author("Author B", "b@mail.com", "USA");
        when(authorRepository.findAll()).thenReturn(Arrays.asList(a1, a2));

        List<Author> result = authorService.getAllAuthors();

        assertEquals(2, result.size());
        verify(authorRepository, times(1)).findAll();
    }

    @Test
    void testGetAuthorById() {
        Author author = new Author("Author A", "a@mail.com", "India");
        author.setId(1L);
        when(authorRepository.findById(1L)).thenReturn(Optional.of(author));

        Optional<Author> result = authorService.getAuthorById(1L);

        assertTrue(result.isPresent());
        assertEquals("Author A", result.get().getName());
        verify(authorRepository, times(1)).findById(1L);
    }

    @Test
    void testGetAuthorByIdNotFound() {
        when(authorRepository.findById(99L)).thenReturn(Optional.empty());

        Optional<Author> result = authorService.getAuthorById(99L);

        assertFalse(result.isPresent());
    }

    @Test
    void testSaveAuthor() {
        Author author = new Author("New Author", "new@mail.com", "UK");
        when(authorRepository.save(author)).thenReturn(author);

        Author result = authorService.saveAuthor(author);

        assertEquals("New Author", result.getName());
        verify(authorRepository, times(1)).save(author);
    }

    @Test
    void testUpdateAuthor() {
        Author author = new Author("Updated", "updated@mail.com", "France");
        author.setId(1L);
        when(authorRepository.save(author)).thenReturn(author);

        Author result = authorService.updateAuthor(author);

        assertEquals("Updated", result.getName());
        verify(authorRepository, times(1)).save(author);
    }
}
