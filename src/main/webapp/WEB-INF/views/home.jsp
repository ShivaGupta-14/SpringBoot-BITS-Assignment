<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html>
<head>
    <title>Book Manager</title>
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
        <h1>Welcome to Book Manager</h1>
        <p>Manage your book and author records from one place.</p>

        <div class="home-cards">
            <div class="card">
                <h3>Authors</h3>
                <p>View, add, and update author information.</p>
                <a href="/authors" class="btn btn-primary">Manage Authors</a>
            </div>
            <div class="card">
                <h3>Books</h3>
                <p>View, add, and update book records.</p>
                <a href="/books" class="btn btn-primary">Manage Books</a>
            </div>
            <div class="card">
                <h3>Books with Authors</h3>
                <p>View combined book and author data using inner join.</p>
                <a href="/books/with-authors" class="btn btn-primary">View Report</a>
            </div>
        </div>
    </div>
</body>
</html>
