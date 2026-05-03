# Book Manager - Spring Boot Application

## Introduction

This is a Spring Boot web application for managing Books and Authors. It supports three operations: Create, Read and Update (no delete). The application uses an H2 in-memory database, JPA for persistence and JSP pages for the views. Repository, Service and Controller layers are separated into different packages.

## Entity Relationship Design

I picked Books and Authors as my two entities. The relation between them is One-to-Many — one author can have many books, but a book belongs to only one author.

Author has these fields: id, name, email (unique), country.
Book has these fields: id, title, isbn (unique), price, and author (foreign key).

```
+------------------+          +------------------+
|     authors      |          |      books       |
+------------------+          +------------------+
| id (PK)          | 1     N  | id (PK)          |
| name             |----------| author_id (FK)   |
| email (UNIQUE)   |          | title            |
| country          |          | isbn (UNIQUE)    |
+------------------+          | price            |
                              +------------------+
```

In code I used `@OneToMany(mappedBy = "author")` on the Author side and `@ManyToOne` with `@JoinColumn(name = "author_id")` on the Book side.

## Project Structure

```
src/main/java/com/bookmanager/
    BookManagerApplication.java
    entity/        - Author.java, Book.java
    repository/    - AuthorRepository.java, BookRepository.java
    service/       - AuthorService.java, BookService.java
    controller/    - HomeController.java, AuthorController.java, BookController.java

src/main/webapp/
    WEB-INF/views/  - all JSP pages
    css/style.css

src/main/resources/
    application.properties
    data.sql

src/test/java/com/bookmanager/
    repository/    - AuthorRepositoryTest.java, BookRepositoryTest.java
    service/       - AuthorServiceTest.java, BookServiceTest.java
```

## Implementation

### Entity Classes

Both classes are annotated with `@Entity` and have `@Id` with `@GeneratedValue(strategy = GenerationType.IDENTITY)` so the database auto-generates the primary key.

For the Author class, the email column is marked unique so that two authors cannot share the same email. The list of books is mapped using `@OneToMany(mappedBy = "author", cascade = CascadeType.ALL)`.

For the Book class, the ISBN is marked unique. The author field uses `@ManyToOne` with `fetch = FetchType.EAGER` so the author is loaded along with the book.

### Repository Layer

Both repositories extend `JpaRepository<Entity, Long>`. JpaRepository gives me save, findAll, findById and other methods for free, so I did not have to write them myself.

In `BookRepository` I added a custom JPQL query that does an INNER JOIN between Book and Author:

```java
@Query("SELECT b.title, b.isbn, b.price, a.name, a.email FROM Book b INNER JOIN b.author a")
List<Object[]> findBooksWithAuthors();
```

It returns a list of Object arrays where each array contains the book title, isbn, price, author name and author email.

### Service Layer

The services are simple classes annotated with `@Service` that wrap the repository calls. Methods include `getAllAuthors`, `getAuthorById`, `saveAuthor`, `updateAuthor`, and the same set for Books, plus `getBooksWithAuthors` which calls the custom query.

### Controller Layer

Controllers are annotated with `@Controller` and use `@RequestMapping` to group the URLs.

For the AuthorController:
- `GET /authors` - shows the list of all authors
- `GET /authors/new` - shows the form to add a new author
- `POST /authors/save` - saves the new author
- `GET /authors/edit/{id}` - shows the edit form
- `POST /authors/update` - updates the author

The BookController works the same way, plus it has a `/books/with-authors` endpoint which calls the inner join query and shows the results.

For exception handling, I wrapped the save/update calls in a try-catch block. If a `DataIntegrityViolationException` is thrown (for example when the email or ISBN already exists), the user is redirected back to the form with an error message using flash attributes.

### View Layer

The JSP pages are kept inside `WEB-INF/views/` so they cannot be opened directly from the browser. The view resolver in application.properties maps view names to these files:

```
spring.mvc.view.prefix=/WEB-INF/views/
spring.mvc.view.suffix=.jsp
```

I used JSTL core taglib (`<c:forEach>`, `<c:if>`) to loop over data and show alert messages. Expression Language `${...}` is used to display values from the model.

Pages:
- home.jsp - landing page with links to Authors, Books and the join report
- author-list.jsp / book-list.jsp - tables that display all records
- author-form.jsp / book-form.jsp - forms for adding new records
- author-edit.jsp / book-edit.jsp - forms for updating existing records (pre-filled)
- book-author-list.jsp - shows the inner join result

The book form has a `<select>` dropdown that loads all authors so the user can pick one. CSS styling is in `style.css`.

### Database Population

The file `src/main/resources/data.sql` inserts 10 authors and 10 books on startup. To make this work I had to add `spring.jpa.defer-datasource-initialization=true` in application.properties — otherwise Spring tries to run the SQL before Hibernate creates the tables.

## CRUD Operations

### Create
Click "Add New Author" or "Add New Book", fill the form and submit. If the email or ISBN already exists the form shows an error and the user can fix and resubmit.

### Read
Authors and Books pages show the data in tables. The "Books with Authors" page shows the inner join result.

### Update
Click "Edit" next to any row, modify the fields and click Update. The form has a hidden input with the id, and the controller calls `repository.save()` which updates the existing row because the id is already set.

## Testing

I wrote unit tests for the repository and service layers.

Repository tests use `@DataJpaTest` which sets up an in-memory H2 database for testing only. The tests check save, findAll, findById, update and the custom inner join query.

Service tests use Mockito with `@Mock` for the repository and `@InjectMocks` for the service. They check that the service methods call the repository correctly and return the expected data.

There are 20 tests in total and all of them pass:

```
Tests run: 20, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

## How to Run

```
mvn spring-boot:run
```

Then open http://localhost:8080 in the browser.

For tests:
```
mvn test
```

H2 console (for checking the database) is available at http://localhost:8080/h2-console with JDBC URL `jdbc:h2:mem:bookdb`.

## Challenges Faced

1. JSP did not work at first because Spring Boot defaults to Thymeleaf. I had to add the `tomcat-embed-jasper` and `jstl` dependencies in pom.xml and set the view prefix/suffix in application.properties.

2. The `data.sql` file was not running at first — the tables were not yet created when Spring tried to insert. Setting `spring.jpa.defer-datasource-initialization=true` fixed it.

3. For the book form, I could not directly bind the author object from the form. I had to send the authorId as a separate request parameter, look up the Author in the controller and set it on the Book before saving.

4. For tests, the `data.sql` was being run during repository tests and causing duplicate inserts. I added a separate `application.properties` in `src/test/resources` with `spring.sql.init.mode=never` to disable it during testing.

## Technologies Used

- Java 17
- Spring Boot 2.7.18
- Spring Data JPA
- H2 Database
- JSP + JSTL
- JUnit 5 + Mockito
- Maven
