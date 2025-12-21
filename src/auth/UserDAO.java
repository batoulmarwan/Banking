package auth;

import admin.Role;
import admin.User;
import java.util.List;

public interface UserDAO {
    void save(User user);
    User findByEmail(String email);
    List<User> findAll();
}
