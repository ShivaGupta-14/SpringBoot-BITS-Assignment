package com.bookmanager.repository;

import com.bookmanager.entity.Author;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
class AuthorRepositoryTest {

    @Autowired
    private AuthorRepository authorRepository;

    @Test
    void testSaveAuthor() {
        Author author = new Author("Test Author", "test@mail.com", "India");
        Author saved = authorRepository.save(author);

        assertNotNull(saved.getId());
        assertEquals("Test Author", saved.getName());
        assertEquals("test@mail.com", saved.getEmail());
    }

    @Test
    void testFindAllAuthors() {
        authorRepository.save(new Author("Author One", "one@mail.com", "India"));
        authorRepository.save(new Author("Author Two", "two@mail.com", "USA"));

        List<Author> authors = authorRepository.findAll();

        assertTrue(authors.size() >= 2);
    }

    @Test
    void testFindAuthorById() {
        Author author = new Author("Find Me", "findme@mail.com", "UK");
        Author saved = authorRepository.save(author);

        Optional<Author> found = authorRepository.findById(saved.getId());

        assertTrue(found.isPresent());
        assertEquals("Find Me", found.get().getName());
    }

    @Test
    void testUpdateAuthor() {
        Author author = new Author("Old Name", "old@mail.com", "France");
        Author saved = authorRepository.save(author);

        saved.setName("New Name");
        Author updated = authorRepository.save(saved);

        assertEquals("New Name", updated.getName());
        assertEquals(saved.getId(), updated.getId());
    }
}
