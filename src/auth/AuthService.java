package auth;

import admin.UserContext;

import java.util.HashMap;
import java.util.Map;

public class AuthService {

    private Map<String, auth.User> users = new HashMap<>();

    public void register(String username, String password, admin.Role role) {
        users.put(username, new auth.User(username, password, role));
        System.out.println("User registered successfully");
    }

    public UserContext login(String username, String password) {
        auth.User user = users.get(username);
        if (user != null && user.getPassword().equals(password)) {
            System.out.println("Login successful");
            return new UserContext(username, user.getRole());
        }
        System.out.println("Invalid credentials");
        return null;
    }
}
