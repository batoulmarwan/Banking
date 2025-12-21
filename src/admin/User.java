
//package auth;
//import admin.Role;
//
//public class User {
//    private String username;
//    private String password;
//    private Role role;
//
//    public User(String username, String password, Role role) {
//        this.username = username;

package admin;

public class User {
    private String username;
    private String email;
    private String password;
    private Role role;

    public User(String username, String email, String password, Role role) {
        this.username = username;
        this.email = email;
        this.password = password;
        this.role = role;
    }

    public String getUsername() { return username; }
    public String getEmail() { return email; }
    public String getPassword() { return password; }
    public Role getRole() { return role; }
}
