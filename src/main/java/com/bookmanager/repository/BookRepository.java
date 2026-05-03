package com.bookmanager.repository;

import com.bookmanager.entity.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BookRepository extends JpaRepository<Book, Long> {

    @Query("SELECT b.title, b.isbn, b.price, a.name, a.email FROM Book b INNER JOIN b.author a")
    List<Object[]> findBooksWithAuthors();
}
