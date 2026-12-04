package com.recipenest.service;

import com.recipenest.dao.CommentDAO;
import com.recipenest.dao.RatingDAO;
import com.recipenest.exception.ServiceException;
import com.recipenest.exception.UnauthorizedActionException;
import com.recipenest.model.Comment;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.SQLException;
import java.util.List;

public class RatingService {

    private static final Logger logger = LoggerFactory.getLogger(RatingService.class);

    private final RatingDAO ratingDAO;
    private final CommentDAO commentDAO;

    public RatingService() {
        this(new RatingDAO(), new CommentDAO());
    }

    public RatingService(RatingDAO ratingDAO, CommentDAO commentDAO) {
        this.ratingDAO = ratingDAO;
        this.commentDAO = commentDAO;
    }

    public boolean rateRecipe(int userId, int recipeId, int rating) throws ServiceException {
        if (userId <= 0) {
            throw new UnauthorizedActionException("You must be logged in to rate a recipe.");
        }
        if (recipeId <= 0) {
            throw new ServiceException("Invalid recipe ID.");
        }
        if (rating < 1 || rating > 5) {
            throw new ServiceException("Rating must be between 1 and 5 stars.");
        }

        try {
            boolean saved = ratingDAO.addOrUpdateRating(userId, recipeId, rating);
            logger.info("User id={} rated recipe id={} with {} stars", userId, recipeId, rating);
            return saved;
        } catch (SQLException e) {
            logger.error("Database failure saving rating for recipeId={}", recipeId, e);
            throw new ServiceException("Unable to submit rating right now.", e);
        }
    }

    public double getAverageRating(int recipeId) throws ServiceException {
        try {
            return ratingDAO.getAverageRating(recipeId);
        } catch (SQLException e) {
            logger.error("Failed to load average rating for recipeId={}", recipeId, e);
            throw new ServiceException("Unable to load rating average.", e);
        }
    }

    public int getRatingCount(int recipeId) throws ServiceException {
        try {
            return ratingDAO.getRatingCount(recipeId);
        } catch (SQLException e) {
            logger.error("Failed to load rating count for recipeId={}", recipeId, e);
            throw new ServiceException("Unable to load rating count.", e);
        }
    }

    public boolean addComment(int userId, int recipeId, String commentText) throws ServiceException {
        if (userId <= 0) {
            throw new UnauthorizedActionException("You must be logged in to comment.");
        }
        if (recipeId <= 0) {
            throw new ServiceException("Invalid recipe ID.");
        }
        if (commentText == null || commentText.trim().isEmpty()) {
            throw new ServiceException("Comment cannot be empty.");
        }
        if (commentText.trim().length() > 1000) {
            throw new ServiceException("Comment cannot exceed 1000 characters.");
        }

        try {
            Comment comment = new Comment();
            comment.setUserId(userId);
            comment.setRecipeId(recipeId);
            comment.setCommentText(commentText.trim());

            boolean saved = commentDAO.addComment(comment);
            logger.info("User id={} commented on recipe id={}", userId, recipeId);
            return saved;
        } catch (SQLException e) {
            logger.error("Database failure adding comment on recipeId={}", recipeId, e);
            throw new ServiceException("Unable to post comment right now.", e);
        }
    }

    public List<Comment> getCommentsForRecipe(int recipeId) throws ServiceException {
        try {
            return commentDAO.getCommentsByRecipe(recipeId);
        } catch (SQLException e) {
            logger.error("Failed to load comments for recipeId={}", recipeId, e);
            throw new ServiceException("Unable to load comments.", e);
        }
    }
}