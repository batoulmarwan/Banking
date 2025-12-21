package auth;

import java.io.*;

public class SessionManager {

    private static SessionManager instance;
    private String lastLoggedEmail;
    private final String file = "session.txt";

    private SessionManager() {
        loadSession();
    }

    public static SessionManager getInstance() {
        if (instance == null)
            instance = new SessionManager();
        return instance;
    }

    public void saveSession(String email) {
        try (FileWriter fw = new FileWriter(file)) {
            fw.write(email);
            fw.flush();
        } catch (Exception e) {
            e.printStackTrace();
        }
        lastLoggedEmail = email;
    }

    public String getLastSession() {
        return lastLoggedEmail;
    }

    private void loadSession() {
        try {
            File f = new File(file);
            if (!f.exists()) return;

            try (BufferedReader br = new BufferedReader(new FileReader(f))) {
                lastLoggedEmail = br.readLine();
            }
        } catch (Exception ignored) {}
    }

    public void clear() {
        lastLoggedEmail = null;
        new File(file).delete();
    }
    
}
