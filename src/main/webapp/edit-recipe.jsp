<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Edit Recipe - RecipeNest</title>
    <style>
        * { box-sizing: border-box; }
        body {
            margin: 0;
            font-family: Arial, sans-serif;
            background: #faf8f3;
            color: #26352d;
            min-height: 100vh;
            display: flex;
            flex-direction: column;
        }
        header {
            background: #244c3b;
            color: white;
            padding: 18px 8%;
            display: flex;
            justify-content: space-between;
            align-items: center;
        }
        .logo { font-size: 25px; font-weight: bold; text-decoration: none; color: white; }
        .logo span { color: #f1c27d; }
        header a { color: white; text-decoration: none; margin-left: 18px; }
        main {
            width: 100%;
            max-width: 720px;
            margin: auto;
            padding: 35px 20px;
        }
        .form-card {
            background: white;
            border: 1px solid #e5e5dc;
            border-radius: 10px;
            padding: 30px;
        }
        h1 { color: #244c3b; margin-top: 0; }
        label {
            display: block;
            margin-top: 16px;
            font-weight: bold;
        }
        input, textarea {
            width: 100%;
            padding: 12px;
            margin-top: 7px;
            border: 1px solid #ccc;
            border-radius: 6px;
            font-size: 15px;
            font-family: inherit;
        }
        textarea { min-height: 120px; resize: vertical; }
        .actions {
            display: flex;
            gap: 12px;
            margin-top: 22px;
        }
        button {
            padding: 13px 22px;
            background: #244c3b;
            color: white;
            border: none;
            border-radius: 6px;
            font-size: 16px;
            cursor: pointer;
        }
        button:hover { background: #356b52; }
        .cancel-btn {
            padding: 13px 22px;
            background: #e5e5dc;
            color: #26352d;
            border-radius: 6px;
            text-decoration: none;
            font-size: 16px;
        }
        .error {
            padding: 10px;
            border-radius: 6px;
            background: #fff0ed;
            color: #a12b1d;
            border: 1px solid #e8b5ac;
        }
        footer {
            background: #244c3b;
            color: white;
            text-align: center;
            padding: 18px;
            margin-top: 30px;
        }
    </style>
</head>
<body>

<header>
    <a href="${pageContext.request.contextPath}/home" class="logo">Recipe<span>Nest</span></a>
    <nav>
        <a href="${pageContext.request.contextPath}/home">Home</a>
        <a href="${pageContext.request.contextPath}/logout">Logout</a>
    </nav>
</header>

<main>
    <section class="form-card">
        <h1>Edit Recipe</h1>

        <c:if test="${not empty error}">
            <p class="error"><c:out value="${error}"/></p>
        </c:if>

        <form action="${pageContext.request.contextPath}/edit-recipe" method="post">
            <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
            <input type="hidden" name="recipeId" value="${recipe.recipeId}">

            <label for="title">Recipe Title</label>
            <input type="text" id="title" name="title" maxlength="150" required
                   value="<c:out value='${recipe.title}'/>">

            <label for="category">Category</label>
            <input type="text" id="category" name="category" maxlength="50"
                   value="<c:out value='${recipe.category}'/>">

            <label for="description">Short Description</label>
            <textarea id="description" name="description" maxlength="500"><c:out value="${recipe.description}"/></textarea>

            <label for="ingredients">Ingredients</label>
            <textarea id="ingredients" name="ingredients" required><c:out value="${recipe.ingredients}"/></textarea>

            <label for="instructions">Cooking Instructions</label>
            <textarea id="instructions" name="instructions" required><c:out value="${recipe.instructions}"/></textarea>

            <div class="actions">
                <button type="submit">Save Changes</button>
                <a href="${pageContext.request.contextPath}/recipe?id=${recipe.recipeId}" class="cancel-btn">Cancel</a>
            </div>
        </form>
    </section>
</main>

<footer>
    <p>&copy; 2026 RecipeNest - Online Recipe Sharing Platform</p>
</footer>

</body>
</html>