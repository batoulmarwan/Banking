// package auth;

// import admin.Role;
// import admin.User;
// import admin.UserContext;

// import java.io.*;
// import java.util.HashMap;
// import java.util.Map;

// public class AuthService {

//     // تخزين المستخدمين حسب Email
//     private Map<String, User> usersByEmail = new HashMap<>();

//     public AuthService() {
//         loadUsers();
//     }

//     // إنشاء مستخدم جديد
//     public void register(String username, String email, String password, Role role) {

//         if (email == null || email.isEmpty()) {
//             throw new IllegalArgumentException("Email cannot be empty!");
//         }

//         if (usersByEmail.containsKey(email)) {
//             throw new IllegalArgumentException("Email already exists!");
//         }

//         User newUser = new User(username, email, password, role);
//         usersByEmail.put(email, newUser);
//         saveUsers();
//         System.out.println("User registered successfully");
//     }

//     // تسجيل الدخول بالإيميل + كلمة السر
//     public UserContext login(String email, String password) {
//         User user = usersByEmail.get(email);

//         if (user != null && user.getPassword().equals(password)) {
//             System.out.println("Login successful");
//             return new UserContext(email, user.getRole());
//         }

//         System.out.println("Invalid credentials");
//         throw new IllegalArgumentException("Wrong email or password");
//     }

//     // حفظ المستخدمين في ملف
//     private void saveUsers() {
//         try (FileWriter fw = new FileWriter("users.txt")) {
//             for (User u : usersByEmail.values()) {
//                 fw.write(
//                     u.getUsername() + ";" +
//                     u.getEmail() + ";" +
//                     u.getPassword() + ";" +
//                     u.getRole() + "\n"
//                 );
//             }
//             fw.flush();
//             System.out.println("Users saved!");
//         } catch (Exception e) {
//             e.printStackTrace();
//         }
//     }

//     // تحميل المستخدمين من الملف
//     private void loadUsers() {
//         try {
//             File f = new File("users.txt");
//             if (!f.exists()) return;

//             try (BufferedReader br = new BufferedReader(new FileReader(f))) {
//                 String line;
//                 while ((line = br.readLine()) != null) {
//                     if (line.trim().isEmpty()) continue;

//                     String[] p = line.split(";");
//                     if (p.length < 4) continue;

//                     String username = p[0];
//                     String email = p[1];
//                     String password = p[2];
//                     Role role = Role.valueOf(p[3]);

//                     usersByEmail.put(email, new User(username, email, password, role));
//                 }
//             }
//             System.out.println("Users loaded!");
//         } catch (Exception e) {
//             e.printStackTrace();
//         }
//     }
// }
package auth;

import admin.Role;
import admin.User;
import admin.UserContext;

import java.io.*;
import java.util.HashMap;
import java.util.Map;

public class AuthService {

    private static AuthService instance;
    private Map<String, User> usersByEmail = new HashMap<>();

    private AuthService() {
        loadUsers();
    }

    public static AuthService getInstance() {
        if (instance == null) instance = new AuthService();
        return instance;
    }

    public void register(String username, String email, String password, Role role) {
        if (username == null || username.isEmpty()) {
            throw new IllegalArgumentException("Username cannot be empty!");
        }

        if (password == null || password.isEmpty()) {
            throw new IllegalArgumentException("Password cannot be empty!");
        }
        if (role == null) {
            throw new IllegalArgumentException("Role must be selected!");
        }

        if (email == null || email.isEmpty()){
            throw new IllegalArgumentException("Email cannot be empty!");
        }
        String emailRegex = "^[\\w-\\.]+@([\\w-]+\\.)+[\\w-]{2,4}$";
        if (!email.matches(emailRegex)) {
            throw new IllegalArgumentException("Invalid email format!");
        }
        if (usersByEmail.containsKey(email)){
            throw new IllegalArgumentException("Email already exists!");
        }
        User newUser = new User(username, email, password, role);
        usersByEmail.put(email, newUser);
        saveUsers();
        System.out.println("User registered successfully");
    }

    public UserContext login(String email, String password) {
        User user = usersByEmail.get(email);

        if (user != null && user.getPassword().equals(password)) {
            System.out.println("Login successful");
            return new UserContext(email, user.getRole());
        }

        throw new IllegalArgumentException("Wrong email or password");
    }

    public boolean emailExists(String email) {
        return usersByEmail.containsKey(email);
    }

    public User findByEmail(String email) {
        return usersByEmail.get(email);
    }

    private void saveUsers() {
        try (FileWriter fw = new FileWriter("users.txt")) {
            for (User u : usersByEmail.values()) {
                fw.write(
                        u.getUsername() + ";" +
                                u.getEmail() + ";" +
                                u.getPassword() + ";" +
                                u.getRole() + "\n"
                );
            }
            fw.flush();
            System.out.println("Users saved!");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void loadUsers() {
        try {
            File f = new File("users.txt");
            if (!f.exists()) return;

            try (BufferedReader br = new BufferedReader(new FileReader(f))) {
                String line;
                while ((line = br.readLine()) != null) {
                    if (line.trim().isEmpty()) continue;

                    String[] p = line.split(";");
                    if (p.length < 4) continue;

                    String username = p[0];
                    String email = p[1];
                    String password = p[2];
                    Role role = Role.valueOf(p[3]);

                    usersByEmail.put(email, new User(username, email, password, role));
                }
            }
            System.out.println("Users loaded!");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    public UserContext forceLogin(String email) {
        User user = usersByEmail.get(email);
        if (user == null) return null;
        System.out.println("Force session login for " + email);
        return new UserContext(email, user.getRole());
    }

}
