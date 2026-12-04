package com.recipenest.service;

import com.recipenest.dao.UserDAO;
import com.recipenest.exception.ServiceException;
import com.recipenest.model.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.SQLException;
import java.util.regex.Pattern;

public class UserService {

    private static final Logger logger = LoggerFactory.getLogger(UserService.class);
    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private final UserDAO userDAO;

    public UserService() {
        this(new UserDAO());
    }

    public UserService(UserDAO userDAO) {
        this.userDAO = userDAO;
    }

    public boolean register(String name, String email, String password) throws ServiceException {
        if (name == null || name.trim().length() < 2) {
            throw new ServiceException("Name must be at least 2 characters long.");
        }
        if (email == null || !EMAIL_PATTERN.matcher(email.trim()).matches()) {
            throw new ServiceException("Please enter a valid email address.");
        }
        if (password == null || password.length() < 6) {
            throw new ServiceException("Password must be at least 6 characters long.");
        }

        try {
            if (userDAO.getUserByEmail(email) != null) {
                throw new ServiceException("An account with this email already exists.");
            }
            User user = new User();
            user.setName(name.trim());
            user.setEmail(email.trim().toLowerCase());
            user.setPassword(password);

            boolean created = userDAO.registerUser(user);
            if (created) {
                logger.info("Registered new user: {}", user.getEmail());
            }
            return created;
        } catch (SQLException e) {
            logger.error("Database failure during registration for {}", email, e);
            throw new ServiceException("Unable to complete registration due to a server error.", e);
        }
    }

    public User authenticate(String email, String password) throws ServiceException {
        if (email == null || email.isBlank() || password == null || password.isBlank()) {
            throw new ServiceException("Email and password are required.");
        }

        try {
            User user = userDAO.getUserByEmail(email);
            if (user == null || !userDAO.verifyPassword(password, user.getPassword())) {
                logger.warn("Failed login attempt for email: {}", email);
                throw new ServiceException("Invalid email or password.");
            }
            logger.info("User authenticated successfully: {}", user.getEmail());
            return user;
        } catch (SQLException e) {
            logger.error("Database failure during login for {}", email, e);
            throw new ServiceException("Unable to log in right now. Please try again.", e);
        }
    }
}