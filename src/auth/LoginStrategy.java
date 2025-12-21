package auth;

import admin.UserContext;

public interface LoginStrategy {
    UserContext login(String email, String password);
}
