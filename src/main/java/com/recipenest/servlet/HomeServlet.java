package com.recipenest.servlet;

import com.recipenest.exception.ServiceException;
import com.recipenest.model.Recipe;
import com.recipenest.service.RecipeService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

@WebServlet("/home")
public class HomeServlet extends HttpServlet {

    private final RecipeService recipeService = new RecipeService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        int currentPage = 1;
        String pageParam = request.getParameter("page");
        if (pageParam != null && !pageParam.isBlank()) {
            try {
                currentPage = Math.max(1, Integer.parseInt(pageParam));
            } catch (NumberFormatException ignored) {
                currentPage = 1;
            }
        }

        try {
            int pageSize = RecipeService.DEFAULT_PAGE_SIZE;
            int totalPages = recipeService.getTotalPages(pageSize);
            if (currentPage > totalPages) {
                currentPage = totalPages;
            }

            List<Recipe> recipes = recipeService.getRecipesPage(currentPage, pageSize);

            request.setAttribute("recipes", recipes);
            request.setAttribute("currentPage", currentPage);
            request.setAttribute("totalPages", totalPages);

            request.getRequestDispatcher("/index.jsp").forward(request, response);

        } catch (ServiceException e) {
            throw new ServletException("Unable to load recipes.", e);
        }
    }
}