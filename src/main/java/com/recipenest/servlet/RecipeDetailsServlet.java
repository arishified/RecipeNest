package com.recipenest.servlet;

import com.recipenest.exception.ServiceException;
import com.recipenest.model.Comment;
import com.recipenest.model.Recipe;
import com.recipenest.service.RatingService;
import com.recipenest.service.RecipeService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

@WebServlet("/recipe")
public class RecipeDetailsServlet extends HttpServlet {

    private final RecipeService recipeService = new RecipeService();
    private final RatingService ratingService = new RatingService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String id = request.getParameter("id");
        if (id == null || id.isBlank()) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Recipe ID is required.");
            return;
        }

        try {
            int recipeId = Integer.parseInt(id);
            Recipe recipe = recipeService.getRecipeById(recipeId);

            if (recipe == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "Recipe not found.");
                return;
            }

            List<Comment> comments = ratingService.getCommentsForRecipe(recipeId);
            double averageRating = ratingService.getAverageRating(recipeId);
            int ratingCount = ratingService.getRatingCount(recipeId);

            request.setAttribute("recipe", recipe);
            request.setAttribute("comments", comments);
            request.setAttribute("averageRating", averageRating);
            request.setAttribute("ratingCount", ratingCount);

            request.getRequestDispatcher("/recipe-details.jsp").forward(request, response);

        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid recipe ID.");
        } catch (ServiceException e) {
            throw new ServletException("Unable to load recipe details.", e);
        }
    }
}