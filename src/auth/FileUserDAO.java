package auth;

import admin.Role;
import admin.User;

import java.io.*;
import java.util.*;

public class FileUserDAO implements UserDAO {

    private File file = new File("users.txt");

    @Override
    public void save(User user) {
        List<User> users = findAll();

        for (User u : users) {
            if (u.getEmail().equals(user.getEmail())) {
                throw new IllegalArgumentException("Email already exists!");
            }
        }

        users.add(user);
        writeAll(users);
    }

    private void writeAll(List<User> users) {
        try (FileWriter fw = new FileWriter(file)) {
            for (User u : users) {
                fw.write(u.getUsername() + ";" +
                        u.getEmail() + ";" +
                        u.getPassword() + ";" +
                        u.getRole() + "\n");
            }
            fw.flush();
        } catch (Exception e) { e.printStackTrace(); }
    }

    @Override
    public User findByEmail(String email) {
        for (User u : findAll()) {
            if (u.getEmail().equals(email)) {
                return u;
            }
        }
        return null;
    }

    @Override
    public List<User> findAll() {
        List<User> list = new ArrayList<>();
        if (!file.exists()) return list;

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while((line = br.readLine()) != null) {
                String[] parts = line.split(";");
                if (parts.length < 4) continue;

                list.add(new User(
                        parts[0],
                        parts[1],
                        parts[2],
                        Role.valueOf(parts[3])
                ));
            }
        } catch (Exception e) { e.printStackTrace(); }

        return list;
    }
}
