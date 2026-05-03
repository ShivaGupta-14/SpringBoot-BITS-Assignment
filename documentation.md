# Book Manager - Spring Boot Application

## 1. Introduction

This project is a Spring Boot web application for managing Books and Authors. It supports creating, reading, and updating records for both entities. The application uses an H2 in-memory database, JPA for persistence, JSP pages for the views, and follows a layered architecture with separate repository, service, and controller layers.

## 2. Entity Relationship Design

The application has two entities: Author and Book.

An Author has an id, name, email (unique), and country. A Book has an id, title, isbn (unique), price, and a foreign key reference to an Author.

The relationship between them is One-to-Many from Author to Book. One author can write many books, but each book belongs to exactly one author. This is implemented using @OneToMany on the Author side and @ManyToOne on the Book side.

**ER Diagram**

```
+------------------+          +------------------+
|     authors      |          |      books       |
+------------------+          +------------------+
| id (PK)          |<---+     | id (PK)          |
| name             |    |     | title            |
| email (UNIQUE)   |    +-----| author_id (FK)   |
| country          |          | isbn (UNIQUE)    |
+------------------+          | price            |
                              +------------------+
```

Relationship: One Author has Many Books (1:N)

## 3. Project Structure

```
src/main/java/com/bookmanager/
    BookManagerApplication.java
    entity/
        Author.java
        Book.java
    repository/
        AuthorRepository.java
        BookRepository.java
    service/
        AuthorService.java
        BookService.java
    controller/
        HomeController.java
        AuthorController.java
        BookController.java
src/main/webapp/
    WEB-INF/views/
        home.jsp
        author-list.jsp
        author-form.jsp
        author-edit.jsp
        book-list.jsp
        book-form.jsp
        book-edit.jsp
        book-author-list.jsp
    css/
        style.css
src/main/resources/
    application.properties
    data.sql
src/test/java/com/bookmanager/
    repository/
        AuthorRepositoryTest.java
        BookRepositoryTest.java
    service/
        AuthorServiceTest.java
        BookServiceTest.java
```

## 4. Implementation Details

### 4.1 Entity Classes

**Author.java**

The Author entity is annotated with @Entity and @Table(name = "authors"). The id field uses @GeneratedValue with IDENTITY strategy. The email column has a unique constraint to prevent duplicate entries. The @OneToMany annotation on the books field establishes the one-to-many relationship with cascade ALL, meaning operations on the author cascade to its books.

```java
@Entity
@Table(name = "authors")
public class Author {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String email;

    private String country;

    @OneToMany(mappedBy = "author", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Book> books = new ArrayList<>();
```

**Book.java**

The Book entity uses @ManyToOne with EAGER fetch to load the associated author whenever a book is fetched. The @JoinColumn annotation specifies author_id as the foreign key column. The isbn field has a unique constraint.

```java
@Entity
@Table(name = "books")
public class Book {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false, unique = true)
    private String isbn;

    private Double price;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "author_id", nullable = false)
    private Author author;
```

### 4.2 Repository Layer

**AuthorRepository.java** extends JpaRepository, which gives us built-in methods like save(), findAll(), findById(), and deleteById() without writing any implementation.

**BookRepository.java** also extends JpaRepository and includes a custom JPQL query method that performs an inner join between the books and authors tables:

```java
@Repository
public interface BookRepository extends JpaRepository<Book, Long> {

    @Query("SELECT b.title, b.isbn, b.price, a.name, a.email FROM Book b INNER JOIN b.author a")
    List<Object[]> findBooksWithAuthors();
}
```

This query returns an array of objects for each row, containing the book title, isbn, price, author name, and author email. The INNER JOIN ensures only books that have a matching author are returned.

### 4.3 Service Layer

**AuthorService.java** provides methods for getAllAuthors(), getAuthorById(), saveAuthor(), and updateAuthor(). Each method delegates to the AuthorRepository.

**BookService.java** provides getAllBooks(), getBookById(), saveBook(), updateBook(), and getBooksWithAuthors(). The getBooksWithAuthors() method calls the custom repository query.

Both services are annotated with @Service and use @Autowired for dependency injection.

### 4.4 Controller Layer

**AuthorController.java** handles HTTP requests at the /authors path:
- GET /authors returns the list of all authors
- GET /authors/new shows the add form
- POST /authors/save handles form submission and catches DataIntegrityViolationException for duplicate emails
- GET /authors/edit/{id} shows the edit form with pre-filled data
- POST /authors/update handles the update and catches integrity violations

**BookController.java** handles HTTP requests at the /books path:
- GET /books returns the list of all books
- GET /books/new shows the add form with an author dropdown
- POST /books/save takes the authorId as a separate request parameter, looks up the Author, sets it on the Book, and saves
- GET /books/edit/{id} shows the edit form with the current author pre-selected
- POST /books/update handles the update similarly to save
- GET /books/with-authors displays the inner join results

Exception handling is done using try-catch blocks around the save/update calls. If a DataIntegrityViolationException is thrown (for example, duplicate ISBN or email), the user is redirected back to the form with an error message using flash attributes.

### 4.5 View Layer

The JSP pages use JSTL core taglib for iteration and conditional rendering. Expression Language (EL) is used to bind model attributes to the view. Each page includes a navigation bar for easy access to all sections of the application.

Key pages:
- **home.jsp** has three cards linking to Authors, Books, and the Join Report
- **author-list.jsp** and **book-list.jsp** display data in tables with edit buttons
- **author-form.jsp** and **book-form.jsp** have input fields for creating new records. The book form includes a dropdown to select an author
- **author-edit.jsp** and **book-edit.jsp** pre-populate fields with existing data using EL expressions
- **book-author-list.jsp** shows the inner join results with book and author data side by side

All pages are styled using style.css which provides consistent styling for the navigation bar, tables, forms, buttons, and alert messages.

### 4.6 Database Population

The data.sql file in src/main/resources runs automatically on startup (using spring.jpa.defer-datasource-initialization=true). It inserts 10 authors and 10 books with proper foreign key references between them.

## 5. Create Operation

To add a new author:
1. Click "Add New Author" on the Authors page
2. Fill in the name, email, and country fields
3. Click "Save Author"

If the email already exists in the database, an error message is shown and the user stays on the form.

To add a new book:
1. Click "Add New Book" on the Books page
2. Fill in the title, ISBN, and price
3. Select an author from the dropdown
4. Click "Save Book"

If the ISBN already exists, an error message is shown.

## 6. Read Operation

The author list page shows all authors with their ID, name, email, and country in a table. The book list page shows all books with their title, ISBN, price, and associated author name.

The "Books with Authors" page displays the results of the custom inner join query, showing book title, ISBN, price, author name, and author email together.

## 7. Update Operation

To update an author:
1. Click the "Edit" button next to any author in the list
2. Modify the fields as needed
3. Click "Update Author"

To update a book:
1. Click "Edit" next to any book
2. Change the title, ISBN, price, or select a different author
3. Click "Update Book"

The edit forms use hidden input fields to pass the entity ID, and the controller uses the same save() method from JpaRepository which performs an update when the entity already has an ID.

## 8. Testing

The project includes 20 unit tests across 4 test classes:

**Repository Tests (using @DataJpaTest with H2)**
- AuthorRepositoryTest: Tests save, findAll, findById, and update operations
- BookRepositoryTest: Tests save, findAll, findById, update, and the custom findBooksWithAuthors query

**Service Tests (using Mockito)**
- AuthorServiceTest: Tests getAllAuthors, getAuthorById, getAuthorById with non-existent ID, saveAuthor, and updateAuthor. Uses @Mock for the repository and @InjectMocks for the service
- BookServiceTest: Tests getAllBooks, getBookById, getBookById with non-existent ID, saveBook, updateBook, and getBooksWithAuthors

All 20 tests pass successfully:

```
Tests run: 20, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

## 9. How to Run

Prerequisites: Java 17 and Maven installed.

```
mvn spring-boot:run
```

Then open http://localhost:8080 in a browser.

To run tests:

```
mvn test
```

## 10. Challenges Faced

The first issue was getting JSP to work with Spring Boot. Spring Boot defaults to Thymeleaf, so I had to add the tomcat-embed-jasper and jstl dependencies, and configure the view resolver prefix and suffix in application.properties.

Another challenge was handling the author selection in the book form. Since the form sends the author ID as a plain request parameter, the controller needs to look up the Author entity separately and set it on the Book object before saving. Direct binding of nested objects through the form was not straightforward.

The data.sql file was not running initially because Hibernate creates tables after Spring tries to run the SQL script. Setting spring.jpa.defer-datasource-initialization to true fixed this by making the script run after Hibernate finishes creating the schema.

For testing, the @DataJpaTest annotation uses its own H2 database and rolls back transactions after each test, so the tests do not interfere with each other. I created a separate application.properties in src/test/resources with spring.sql.init.mode=never to prevent the data.sql from running during tests.

## 11. Technologies Used

- Java 17
- Spring Boot 2.7.18
- Spring Data JPA
- H2 Database
- JSP with JSTL
- Maven
- JUnit 5
- Mockito
