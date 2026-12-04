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

@WebServlet("/edit-recipe")
public class EditRecipeServlet extends HttpServlet {

    private final RecipeService recipeService = new RecipeService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        Integer userId = (session != null) ? (Integer) session.getAttribute("userId") : null;

        if (userId == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        try {
            int recipeId = Integer.parseInt(request.getParameter("id"));
            Recipe recipe = recipeService.getRecipeById(recipeId);

            if (recipe == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "Recipe not found.");
                return;
            }
            if (recipe.getUserId() != userId) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN, "You can only edit your own recipes.");
                return;
            }

            request.setAttribute("recipe", recipe);
            request.getRequestDispatcher("/edit-recipe.jsp").forward(request, response);

        } catch (NumberFormatException | ServiceException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid recipe request.");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");

        HttpSession session = request.getSession(false);
        Integer userId = (session != null) ? (Integer) session.getAttribute("userId") : null;

        if (userId == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        int recipeId;
        try {
            recipeId = Integer.parseInt(request.getParameter("recipeId"));
        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid recipe ID.");
            return;
        }

        Recipe updated = new Recipe();
        updated.setRecipeId(recipeId);
        updated.setTitle(request.getParameter("title"));
        updated.setDescription(request.getParameter("description"));
        updated.setIngredients(request.getParameter("ingredients"));
        updated.setInstructions(request.getParameter("instructions"));
        updated.setCategory(request.getParameter("category"));

        try {
            recipeService.updateRecipe(updated, userId);
           response.sendRedirect(request.getContextPath() + "/recipe?id=" + recipeId);
        } catch (UnauthorizedActionException e) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, e.getMessage());
        } catch (ServiceException e) {
            request.setAttribute("error", e.getMessage());
            request.setAttribute("recipe", updated);
            request.getRequestDispatcher("/edit-recipe.jsp").forward(request, response);
        }
    }
}