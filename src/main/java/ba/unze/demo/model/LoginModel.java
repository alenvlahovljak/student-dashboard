package ba.unze.demo.model;

public class LoginModel {
    private static final String DEMO_USERNAME = "admin";
    private static final String DEMO_PASSWORD = "admin";

    private String currentUsername;

    public boolean authenticate(String username, String password) {
        if (DEMO_USERNAME.equals(username) && DEMO_PASSWORD.equals(password)) {
            currentUsername = username;
            return true;
        }

        currentUsername = null;
        return false;
    }

    public String getCurrentUsername() {
        return currentUsername;
    }

    public void signOut() {
        currentUsername = null;
    }
}
