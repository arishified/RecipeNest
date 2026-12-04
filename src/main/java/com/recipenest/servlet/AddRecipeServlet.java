package com.recipenest.servlet;

import com.recipenest.exception.ServiceException;
import com.recipenest.exception.UnauthorizedActionException;
import com.recipenest.model.Recipe;
import com.recipenest.service.RecipeService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

@WebServlet("/add-recipe")
public class AddRecipeServlet extends HttpServlet {

    private final RecipeService recipeService = new RecipeService();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        request.setCharacterEncoding("UTF-8");

        String title = request.getParameter("title");
        String description = request.getParameter("description");
        String ingredients = request.getParameter("ingredients");
        String instructions = request.getParameter("instructions");
        String category = request.getParameter("category");

        if ((title != null && title.trim().length() > 150)
                || (description != null && description.length() > 500)
                || (ingredients != null && ingredients.length() > 10000)
                || (instructions != null && instructions.length() > 20000)
                || (category != null && category.length() > 50)) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Recipe text exceeds maximum allowed length.");
            return;
        }

        Recipe recipe = new Recipe();
        recipe.setTitle(title);
        recipe.setDescription(description);
        recipe.setIngredients(ingredients);
        recipe.setInstructions(instructions);
        recipe.setCategory(category);
        recipe.setUserId((Integer) session.getAttribute("userId"));

        try {
            recipeService.createRecipe(recipe);
            response.sendRedirect(request.getContextPath() + "/home?added=1");
        } catch (UnauthorizedActionException e) {
            response.sendRedirect(request.getContextPath() + "/login");
        } catch (ServiceException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
        }
    }
}