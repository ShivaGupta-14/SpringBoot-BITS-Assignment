<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html>
<head>
    <title>Add Author</title>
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
        <h1>Add New Author</h1>

        <c:if test="${not empty error}">
            <div class="alert alert-error">${error}</div>
        </c:if>

        <div class="form-container">
            <form action="/authors/save" method="post">
                <div class="form-group">
                    <label for="name">Name</label>
                    <input type="text" id="name" name="name" required>
                </div>
                <div class="form-group">
                    <label for="email">Email</label>
                    <input type="email" id="email" name="email" required>
                </div>
                <div class="form-group">
                    <label for="country">Country</label>
                    <input type="text" id="country" name="country">
                </div>
                <button type="submit" class="btn btn-success">Save Author</button>
                <a href="/authors" class="btn btn-back">Cancel</a>
            </form>
        </div>
    </div>
</body>
</html>
