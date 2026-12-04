package com.recipenest.service;

import com.recipenest.dao.RecipeDAO;
import com.recipenest.exception.ServiceException;
import com.recipenest.exception.UnauthorizedActionException;
import com.recipenest.model.Recipe;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.SQLException;
import java.util.List;

public class RecipeService {

    private static final Logger logger = LoggerFactory.getLogger(RecipeService.class);
    public static final int DEFAULT_PAGE_SIZE = 6;

    private final RecipeDAO recipeDAO;

    public RecipeService() {
        this(new RecipeDAO());
    }

    public RecipeService(RecipeDAO recipeDAO) {
        this.recipeDAO = recipeDAO;
    }

    public List<Recipe> getRecipesPage(int page, int pageSize) throws ServiceException {
        int safePage = Math.max(1, page);
        int safeSize = Math.max(1, Math.min(pageSize, 50));
        int offset = (safePage - 1) * safeSize;

        try {
            return recipeDAO.getRecipesPaginated(safeSize, offset);
        } catch (SQLException e) {
            logger.error("Failed to fetch paginated recipes (page={}, size={})", safePage, safeSize, e);
            throw new ServiceException("Unable to load recipes.", e);
        }
    }

    public int getTotalPages(int pageSize) throws ServiceException {
        int safeSize = Math.max(1, Math.min(pageSize, 50));
        try {
            int totalRecipes = recipeDAO.getTotalRecipeCount();
            return Math.max(1, (int) Math.ceil((double) totalRecipes / safeSize));
        } catch (SQLException e) {
            logger.error("Failed to count total recipes", e);
            throw new ServiceException("Unable to calculate recipe pages.", e);
        }
    }

    public Recipe getRecipeById(int recipeId) throws ServiceException {
        if (recipeId <= 0) {
            throw new ServiceException("Invalid recipe ID.");
        }
        try {
            return recipeDAO.getRecipeById(recipeId);
        } catch (SQLException e) {
            logger.error("Failed to retrieve recipe id={}", recipeId, e);
            throw new ServiceException("Unable to load recipe details.", e);
        }
    }

    public boolean createRecipe(Recipe recipe) throws ServiceException {
        validateRecipeInput(recipe);
        if (recipe.getUserId() <= 0) {
            throw new UnauthorizedActionException("You must be logged in to post a recipe.");
        }

        try {
            boolean saved = recipeDAO.addRecipe(recipe);
            if (saved) {
                logger.info("Recipe '{}' created by userId={}", recipe.getTitle(), recipe.getUserId());
            }
            return saved;
        } catch (SQLException e) {
            logger.error("Database failure while creating recipe '{}'", recipe.getTitle(), e);
            throw new ServiceException("Could not save recipe due to a database error.", e);
        }
    }

    public boolean updateRecipe(Recipe updatedRecipe, int requestingUserId) throws ServiceException {
        validateRecipeInput(updatedRecipe);
        if (requestingUserId <= 0) {
            throw new UnauthorizedActionException("You must be logged in to edit a recipe.");
        }

        try {
            Recipe existing = recipeDAO.getRecipeById(updatedRecipe.getRecipeId());
            if (existing == null) {
                throw new ServiceException("Recipe not found.");
            }
            if (existing.getUserId() != requestingUserId) {
                logger.warn("Unauthorized edit attempt on recipeId={} by userId={}",
                        updatedRecipe.getRecipeId(), requestingUserId);
                throw new UnauthorizedActionException("You are not authorized to edit this recipe.");
            }

            updatedRecipe.setUserId(requestingUserId);
            boolean updated = recipeDAO.updateRecipe(updatedRecipe);
            if (updated) {
                logger.info("Recipe id={} updated by userId={}", updatedRecipe.getRecipeId(), requestingUserId);
            }
            return updated;
        } catch (SQLException e) {
            logger.error("Database failure updating recipe id={}", updatedRecipe.getRecipeId(), e);
            throw new ServiceException("Could not update recipe due to a database error.", e);
        }
    }

    public boolean deleteRecipe(int recipeId, int requestingUserId) throws ServiceException {
        if (requestingUserId <= 0) {
            throw new UnauthorizedActionException("You must be logged in to delete a recipe.");
        }

        try {
            Recipe existing = recipeDAO.getRecipeById(recipeId);
            if (existing == null) {
                throw new ServiceException("Recipe not found.");
            }
            if (existing.getUserId() != requestingUserId) {
                logger.warn("Unauthorized delete attempt on recipeId={} by userId={}",
                        recipeId, requestingUserId);
                throw new UnauthorizedActionException("You are not authorized to delete this recipe.");
            }

            boolean deleted = recipeDAO.deleteRecipe(recipeId, requestingUserId);
            if (deleted) {
                logger.info("Recipe id={} deleted by userId={}", recipeId, requestingUserId);
            }
            return deleted;
        } catch (SQLException e) {
            logger.error("Database failure deleting recipe id={}", recipeId, e);
            throw new ServiceException("Could not delete recipe due to a database error.", e);
        }
    }

    private void validateRecipeInput(Recipe recipe) throws ServiceException {
        if (recipe == null) {
            throw new ServiceException("Recipe payload cannot be empty.");
        }
        if (recipe.getTitle() == null || recipe.getTitle().trim().length() < 3) {
            throw new ServiceException("Recipe title must be at least 3 characters long.");
        }
        if (recipe.getIngredients() == null || recipe.getIngredients().isBlank()) {
            throw new ServiceException("Ingredients cannot be empty.");
        }
        if (recipe.getInstructions() == null || recipe.getInstructions().isBlank()) {
            throw new ServiceException("Cooking instructions cannot be empty.");
        }
        if (recipe.getCategory() == null || recipe.getCategory().isBlank()) {
            recipe.setCategory("General");
        }
        recipe.setTitle(recipe.getTitle().trim());
        recipe.setDescription(recipe.getDescription() != null ? recipe.getDescription().trim() : "");
        recipe.setIngredients(recipe.getIngredients().trim());
        recipe.setInstructions(recipe.getInstructions().trim());
        recipe.setCategory(recipe.getCategory().trim());
    }
}