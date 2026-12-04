package com.recipenest.servlet;

import com.recipenest.exception.ServiceException;
import com.recipenest.exception.UnauthorizedActionException;
import com.recipenest.service.RatingService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

@WebServlet("/rate")
public class RatingServlet extends HttpServlet {

    private final RatingService ratingService = new RatingService();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        String recipeIdText = request.getParameter("recipeId");
        String ratingText = request.getParameter("rating");

        try {
            int recipeId = Integer.parseInt(recipeIdText);
            int rating = Integer.parseInt(ratingText);
            int userId = (Integer) session.getAttribute("userId");

            ratingService.rateRecipe(userId, recipeId, rating);
            response.sendRedirect(request.getContextPath() + "/recipe?id=" + recipeId);

        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid recipe ID or rating.");
        } catch (UnauthorizedActionException e) {
            response.sendRedirect(request.getContextPath() + "/login");
        } catch (ServiceException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
        }
    }
}