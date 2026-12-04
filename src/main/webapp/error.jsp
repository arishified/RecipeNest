<%@ page contentType="text/html;charset=UTF-8" language="java" isErrorPage="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Oops! - RecipeNest</title>
    <style>
        body {
            font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
            background: #f8f9fa;
            color: #333;
            display: flex;
            align-items: center;
            justify-content: center;
            min-height: 100vh;
            margin: 0;
        }
        .error-card {
            background: #fff;
            padding: 2.5rem;
            border-radius: 12px;
            box-shadow: 0 4px 20px rgba(0,0,0,0.08);
            max-width: 480px;
            text-align: center;
        }
        .code {
            font-size: 3.5rem;
            font-weight: 700;
            color: #e65100;
            margin: 0;
        }
        h2 { margin: 0.5rem 0 1rem; }
        p { color: #666; line-height: 1.5; margin-bottom: 1.5rem; }
        .btn {
            display: inline-block;
            background: #e65100;
            color: #fff;
            text-decoration: none;
            padding: 0.75rem 1.5rem;
            border-radius: 8px;
            font-weight: 600;
        }
        .btn:hover { background: #bf360c; }
    </style>
</head>
<body>
<div class="error-card">
    <p class="code">
        <c:out value="${requestScope['jakarta.servlet.error.status_code']}" default="Error" />
    </p>
    <h2>Something went wrong</h2>
    <p>
        <c:choose>
            <c:when test="${requestScope['jakarta.servlet.error.status_code'] == 403}">
                Your session expired or the security token was invalid. Please go back, refresh the page, and try again.
            </c:when>
            <c:when test="${requestScope['jakarta.servlet.error.status_code'] == 404}">
                The recipe or page you are looking for could not be found.
            </c:when>
            <c:otherwise>
                We encountered an unexpected server issue while processing your request. Please try again shortly.
            </c:otherwise>
        </c:choose>
    </p>
    <a href="${pageContext.request.contextPath}/home" class="btn">Back to Home</a>
</div>
</body>
</html>