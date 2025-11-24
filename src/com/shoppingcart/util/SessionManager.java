package com.shoppingcart.util;

import com.shoppingcart.model.User;

/**
 * SessionManager - Keeps track of the currently authenticated user.
 * Simple singleton so every UI component can access the logged-in user.
 */
public class SessionManager {

    private static final SessionManager INSTANCE = new SessionManager();

    private User currentUser;

    private SessionManager() {
    }

    public static SessionManager getInstance() {
        return INSTANCE;
    }

    public void setCurrentUser(User user) {
        this.currentUser = user;
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public boolean isLoggedIn() {
        return currentUser != null;
    }

    public void clearSession() {
        this.currentUser = null;
    }
}


