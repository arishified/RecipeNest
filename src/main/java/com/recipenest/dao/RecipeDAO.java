package com.recipenest.dao;

import com.recipenest.model.Recipe;
import com.recipenest.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class RecipeDAO {

    public List<Recipe> getAllRecipes() throws SQLException {
        List<Recipe> recipes = new ArrayList<>();
        String sql = "SELECT * FROM recipes ORDER BY created_at DESC";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                recipes.add(mapRowToRecipe(resultSet));
            }
        }
        return recipes;
    }

    public List<Recipe> getRecipesPaginated(int limit, int offset) throws SQLException {
        List<Recipe> recipes = new ArrayList<>();
        String sql = "SELECT * FROM recipes ORDER BY created_at DESC LIMIT ? OFFSET ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, limit);
            statement.setInt(2, offset);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    recipes.add(mapRowToRecipe(resultSet));
                }
            }
        }
        return recipes;
    }

    public int getTotalRecipeCount() throws SQLException {
        String sql = "SELECT COUNT(*) FROM recipes";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            if (resultSet.next()) {
                return resultSet.getInt(1);
            }
        }
        return 0;
    }

    public Recipe getRecipeById(int recipeId) throws SQLException {
        String sql = "SELECT * FROM recipes WHERE recipe_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, recipeId);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return mapRowToRecipe(resultSet);
                }
            }
        }
        return null;
    }

    public boolean addRecipe(Recipe recipe) throws SQLException {
        String sql = "INSERT INTO recipes "
                   + "(user_id, title, description, ingredients, instructions, category) "
                   + "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, recipe.getUserId());
            statement.setString(2, recipe.getTitle());
            statement.setString(3, recipe.getDescription());
            statement.setString(4, recipe.getIngredients());
            statement.setString(5, recipe.getInstructions());
            statement.setString(6, recipe.getCategory());

            return statement.executeUpdate() > 0;
        }
    }

    public boolean updateRecipe(Recipe recipe) throws SQLException {
        String sql = "UPDATE recipes SET title = ?, description = ?, ingredients = ?, "
                   + "instructions = ?, category = ? WHERE recipe_id = ? AND user_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, recipe.getTitle());
            statement.setString(2, recipe.getDescription());
            statement.setString(3, recipe.getIngredients());
            statement.setString(4, recipe.getInstructions());
            statement.setString(5, recipe.getCategory());
            statement.setInt(6, recipe.getRecipeId());
            statement.setInt(7, recipe.getUserId());

            return statement.executeUpdate() > 0;
        }
    }

    public boolean deleteRecipe(int recipeId, int userId) throws SQLException {
        String sql = "DELETE FROM recipes WHERE recipe_id = ? AND user_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, recipeId);
            statement.setInt(2, userId);

            return statement.executeUpdate() > 0;
        }
    }

    private Recipe mapRowToRecipe(ResultSet resultSet) throws SQLException {
        Recipe recipe = new Recipe();
        recipe.setRecipeId(resultSet.getInt("recipe_id"));
        recipe.setUserId(resultSet.getInt("user_id"));
        recipe.setTitle(resultSet.getString("title"));
        recipe.setDescription(resultSet.getString("description"));
        recipe.setIngredients(resultSet.getString("ingredients"));
        recipe.setInstructions(resultSet.getString("instructions"));
        recipe.setCategory(resultSet.getString("category"));

        Timestamp timestamp = resultSet.getTimestamp("created_at");
        if (timestamp != null) {
            recipe.setCreatedAt(timestamp.toLocalDateTime());
        }
        return recipe;
    }
}