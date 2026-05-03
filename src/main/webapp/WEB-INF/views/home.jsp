<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html>
<head>
    <title>Book Manager</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
    <div class="navbar">
        <a class="brand" href="/">Book Manager</a>
        <ul class="nav-links">
            <li><a href="/authors">Authors</a></li>
            <li><a href="/books">Books</a></li>
            <li><a href="/books/with-authors">Books & Authors</a></li>
        </ul>
    </div>

    <div class="container">
        <h1>Welcome to Book Manager</h1>
        <p>Use this application to manage Books and Authors.</p>

        <div class="home-cards">
            <div class="card">
                <h3>Authors</h3>
                <p>View, add and update authors.</p>
                <a href="/authors" class="btn btn-primary">Go to Authors</a>
            </div>
            <div class="card">
                <h3>Books</h3>
                <p>View, add and update books.</p>
                <a href="/books" class="btn btn-primary">Go to Books</a>
            </div>
            <div class="card">
                <h3>Books with Authors (Inner Join)</h3>
                <p>Shows the result of inner join between Books and Authors.</p>
                <a href="/books/with-authors" class="btn btn-primary">View Report</a>
            </div>
        </div>
    </div>
</body>
</html>
