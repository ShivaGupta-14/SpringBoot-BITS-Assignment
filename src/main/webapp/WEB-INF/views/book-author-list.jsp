<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html>
<head>
    <title>Books with Authors</title>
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
        <h1>Books with Authors (Inner Join)</h1>

        <table>
            <thead>
                <tr>
                    <th>Book Title</th>
                    <th>ISBN</th>
                    <th>Price</th>
                    <th>Author Name</th>
                    <th>Author Email</th>
                </tr>
            </thead>
            <tbody>
                <c:forEach var="row" items="${results}">
                    <tr>
                        <td>${row[0]}</td>
                        <td>${row[1]}</td>
                        <td>$${row[2]}</td>
                        <td>${row[3]}</td>
                        <td>${row[4]}</td>
                    </tr>
                </c:forEach>
            </tbody>
        </table>
    </div>
</body>
</html>
