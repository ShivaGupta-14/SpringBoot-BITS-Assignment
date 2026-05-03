<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html>
<head>
    <title>Edit Book</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
    <nav class="navbar">
        <a class="brand" href="/">Book Manager</a>
        <ul class="nav-links">
            <li><a href="/authors">Authors</a></li>
            <li><a href="/books">Books</a></li>
            <li><a href="/books/with-authors">Books & Authors</a></li>
        </ul>
    </nav>

    <div class="container">
        <h1>Edit Book</h1>

        <c:if test="${not empty error}">
            <div class="alert alert-error">${error}</div>
        </c:if>

        <div class="form-container">
            <form action="/books/update" method="post">
                <input type="hidden" name="id" value="${book.id}">
                <div class="form-group">
                    <label for="title">Title</label>
                    <input type="text" id="title" name="title" value="${book.title}" required>
                </div>
                <div class="form-group">
                    <label for="isbn">ISBN</label>
                    <input type="text" id="isbn" name="isbn" value="${book.isbn}" required>
                </div>
                <div class="form-group">
                    <label for="price">Price</label>
                    <input type="number" id="price" name="price" step="0.01" value="${book.price}">
                </div>
                <div class="form-group">
                    <label for="authorId">Author</label>
                    <select id="authorId" name="authorId" required>
                        <c:forEach var="author" items="${authors}">
                            <option value="${author.id}" ${author.id == book.author.id ? 'selected' : ''}>${author.name}</option>
                        </c:forEach>
                    </select>
                </div>
                <button type="submit" class="btn btn-success">Update Book</button>
                <a href="/books" class="btn btn-back">Cancel</a>
            </form>
        </div>
    </div>
</body>
</html>
