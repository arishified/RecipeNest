package com.recipenest.service;

import com.recipenest.dao.RecipeDAO;
import com.recipenest.exception.ServiceException;
import com.recipenest.exception.UnauthorizedActionException;
import com.recipenest.model.Recipe;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RecipeServiceTest {

    @Mock
    private RecipeDAO recipeDAO;

    private RecipeService recipeService;

    @BeforeEach
    void setUp() {
        recipeService = new RecipeService(recipeDAO);
    }

    @Test
    void createRecipe_validInput_savesRecipe() throws Exception {
        Recipe recipe = new Recipe();
        recipe.setUserId(10);
        recipe.setTitle("Paneer Tikka");
        recipe.setCategory("Main Course");
        recipe.setDescription("Smoky grilled paneer");
        recipe.setIngredients("Paneer, yogurt, spices");
        recipe.setInstructions("Marinate and grill");

        when(recipeDAO.addRecipe(any(Recipe.class))).thenReturn(true);

        boolean created = recipeService.createRecipe(recipe);

        assertTrue(created);
        verify(recipeDAO).addRecipe(any(Recipe.class));
    }

    @Test
    void createRecipe_blankTitle_throwsServiceException() {
        Recipe recipe = new Recipe();
        recipe.setUserId(10);
        recipe.setTitle("   ");
        recipe.setIngredients("Ing");
        recipe.setInstructions("Inst");

        assertThrows(ServiceException.class, () -> recipeService.createRecipe(recipe));
        verifyNoInteractions(recipeDAO);
    }

    @Test
    void updateRecipe_differentOwner_throwsUnauthorizedActionException() throws Exception {
        Recipe existing = new Recipe();
        existing.setRecipeId(5);
        existing.setUserId(10);

        Recipe updated = new Recipe();
        updated.setRecipeId(5);
        updated.setTitle("New Title");
        updated.setCategory("Cat");
        updated.setDescription("Desc");
        updated.setIngredients("Ing");
        updated.setInstructions("Inst");

        when(recipeDAO.getRecipeById(5)).thenReturn(existing);

        assertThrows(UnauthorizedActionException.class, () ->
                recipeService.updateRecipe(updated, 99));
        verify(recipeDAO, never()).updateRecipe(any());
    }

    @Test
    void deleteRecipe_ownerMatches_deletesRecipe() throws Exception {
        Recipe existing = new Recipe();
        existing.setRecipeId(5);
        existing.setUserId(10);

        when(recipeDAO.getRecipeById(5)).thenReturn(existing);
        when(recipeDAO.deleteRecipe(5, 10)).thenReturn(true);

        assertTrue(recipeService.deleteRecipe(5, 10));
        verify(recipeDAO).deleteRecipe(5, 10);
    }

    @Test
    void getRecipesPage_returnsPageList() throws Exception {
        when(recipeDAO.getRecipesPaginated(6, 0)).thenReturn(List.of(new Recipe(), new Recipe()));

        List<Recipe> page = recipeService.getRecipesPage(1, 6);

        assertEquals(2, page.size());
    }
}