package collabhub.service;

import collabhub.data.DataStore;
import collabhub.model.User;
import collabhub.util.Passwords;

import java.util.List;
import java.util.regex.Pattern;

/** Registration, login and session management. */
public class AuthService {
    private static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    private final DataStore db;
    private User currentUser;

    public AuthService(DataStore db) { this.db = db; }

    public User currentUser() { return currentUser; }
    public void logout() { currentUser = null; }

    public User login(String email, String password) {
        User u = db.userByEmail(email);
        if (u == null || !Passwords.verify(password, u.getSalt(), u.getPasswordHash())) {
            throw new IllegalArgumentException("Incorrect email or password.");
        }
        currentUser = u;
        return u;
    }

    public User register(String name, String email, String password, String confirm,
                         String university, String department, String year,
                         List<String> skills, List<String> interests) {
        if (name == null || name.trim().length() < 2)
            throw new IllegalArgumentException("Please enter your full name.");
        if (email == null || !EMAIL.matcher(email.trim()).matches())
            throw new IllegalArgumentException("Please enter a valid email address.");
        if (db.userByEmail(email) != null)
            throw new IllegalArgumentException("An account with this email already exists.");
        if (password == null || password.length() < 6)
            throw new IllegalArgumentException("Password must be at least 6 characters.");
        if (!password.equals(confirm))
            throw new IllegalArgumentException("Passwords do not match.");
        if (university == null || university.trim().isEmpty())
            throw new IllegalArgumentException("Please enter your university / college.");

        String salt = Passwords.newSalt();
        User u = new User(db.newId("u"), name.trim(), email.trim().toLowerCase(),
                Passwords.hash(password, salt), salt);
        u.setUniversity(university.trim());
        u.setDepartment(department == null ? "" : department.trim());
        u.setYear(year == null ? "" : year.trim());
        u.setSkills(skills);
        u.setInterests(interests);
        db.addUser(u);
        db.save();
        currentUser = u;
        return u;
    }

    public void updateProfile(String name, String university, String department, String year,
                              String bio, List<String> skills, List<String> interests, List<String> achievements) {
        User u = requireUser();
        if (name == null || name.trim().length() < 2)
            throw new IllegalArgumentException("Please enter your full name.");
        u.setName(name.trim());
        u.setUniversity(university == null ? "" : university.trim());
        u.setDepartment(department == null ? "" : department.trim());
        u.setYear(year == null ? "" : year.trim());
        u.setBio(bio == null ? "" : bio.trim());
        u.setSkills(skills);
        u.setInterests(interests);
        u.setAchievements(achievements);
        db.save();
    }

    public void changePassword(String oldPassword, String newPassword, String confirm) {
        User u = requireUser();
        if (!Passwords.verify(oldPassword, u.getSalt(), u.getPasswordHash()))
            throw new IllegalArgumentException("Current password is incorrect.");
        if (newPassword == null || newPassword.length() < 6)
            throw new IllegalArgumentException("New password must be at least 6 characters.");
        if (!newPassword.equals(confirm))
            throw new IllegalArgumentException("New passwords do not match.");
        String salt = Passwords.newSalt();
        String hash = Passwords.hash(newPassword, salt);
        u.setCredentials(hash, salt);
        db.save();
    }

    private User requireUser() {
        if (currentUser == null) throw new IllegalStateException("Not signed in.");
        return currentUser;
    }
}
