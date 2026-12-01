package main.java.model;

import java.time.LocalDate;
import java.util.regex.Pattern;

public class Kasir extends Person {
    private String username;
    private String password;

    public Kasir(int id, String name, String role, String gender, LocalDate birthday, boolean subscribed, String username, String password) {
        super(id, name, role, gender, birthday, subscribed);
        this.username = username;
        this.password = password;
    }

    public Kasir(String name, String role, String gender, LocalDate birthday, boolean subscribed, String username, String password) {
        this(0, name, role, gender, birthday, subscribed, username, password);
    }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    @Override
    public boolean validate() {
        final String EMAIL_REGEX =
                "^[a-zA-Z0-9_!#$%&'*+/=?`{|}~^-]+(?:\\.[a-zA-Z0-9_!#$%&'*+/=?`{|}~^-]+)*" +
                "@[a-zA-Z0-9-]+(?:\\.[a-zA-Z0-9-]+)*$";
        final String PASSWORD_REGEX =
                "^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@#$%^&+=!._-])(?=\\S+$).{8,20}$";

        final Pattern EMAIL_PATTERN = Pattern.compile(EMAIL_REGEX);
        final Pattern PATTERN = Pattern.compile(PASSWORD_REGEX);

        if (getUsername() == null || getPassword() == null) {
            return false;
        }
        return EMAIL_PATTERN.matcher(getUsername()).matches() &&
               PATTERN.matcher(getPassword()).matches();
    }

    @Override
    public String toString() {
        return getName() + " [" + getUsername() + "]";
    }
}