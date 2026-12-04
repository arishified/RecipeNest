package com.recipenest.servlet;

import com.recipenest.exception.ServiceException;
import com.recipenest.exception.UnauthorizedActionException;
import com.recipenest.service.RecipeService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

@WebServlet("/delete-recipe")
public class DeleteRecipeServlet extends HttpServlet {

    private final RecipeService recipeService = new RecipeService();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        Integer userId = (session != null) ? (Integer) session.getAttribute("userId") : null;

        if (userId == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        try {
            int recipeId = Integer.parseInt(request.getParameter("recipeId"));
            recipeService.deleteRecipe(recipeId, userId);
            response.sendRedirect(request.getContextPath() + "/home");
        } catch (UnauthorizedActionException e) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, e.getMessage());
        } catch (NumberFormatException | ServiceException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
        }
    }
}