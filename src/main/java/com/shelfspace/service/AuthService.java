package com.shelfspace.service;

import com.shelfspace.dao.AuditDao;
import com.shelfspace.dao.AuditDaoImpl;
import com.shelfspace.dao.UserDao;
import com.shelfspace.dao.UserDaoImpl;
import com.shelfspace.model.AuditLog;
import com.shelfspace.model.Role;
import com.shelfspace.model.User;
import com.shelfspace.util.PasswordUtil;
import com.shelfspace.util.ValidationUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Optional;

public class AuthService {
    private static final Logger logger = LoggerFactory.getLogger(AuthService.class);
    private static AuthService instance;

    private final UserDao userDao;
    private final AuditDao auditDao;
    private User currentUser;

    public AuthService(UserDao userDao, AuditDao auditDao) {
        this.userDao = userDao;
        this.auditDao = auditDao;
    }

    public AuthService() {
        this(new UserDaoImpl(), new AuditDaoImpl());
    }

    public static synchronized AuthService getInstance() {
        if (instance == null) {
            instance = new AuthService();
        }
        return instance;
    }

    public synchronized boolean login(String username, String password) {
        if (!ValidationUtil.isNotBlank(username) || !ValidationUtil.isNotBlank(password)) {
            return false;
        }

        Optional<User> optUser = userDao.findByUsername(username.trim());
        if (optUser.isEmpty()) {
            logger.warn("Authentication failed: User '{}' does not exist.", username);
            return false;
        }

        User user = optUser.get();
        if (!user.isActive()) {
            logger.warn("Authentication failed: User '{}' is deactivated.", username);
            return false;
        }

        if (PasswordUtil.checkPassword(password, user.getPasswordHash())) {
            this.currentUser = user;
            auditDao.insert(new AuditLog(user.getId(), "LOGIN", "USER", String.valueOf(user.getId()), "Successful user login"));
            logger.info("User '{}' ({}) successfully logged in.", user.getUsername(), user.getRole());
            return true;
        } else {
            logger.warn("Authentication failed: Incorrect password for '{}'.", username);
            return false;
        }
    }

    public synchronized void logout() {
        if (currentUser != null) {
            auditDao.insert(new AuditLog(currentUser.getId(), "LOGOUT", "USER", String.valueOf(currentUser.getId()), "User logged out"));
            logger.info("User '{}' logged out.", currentUser.getUsername());
            currentUser = null;
        }
    }

    public synchronized User getCurrentUser() {
        return currentUser;
    }

    public synchronized boolean isLoggedIn() {
        return currentUser != null;
    }

    public synchronized boolean isAdmin() {
        return currentUser != null && currentUser.isAdmin();
    }

    public boolean hasAnyAdmin() {
        return userDao.countAdmins() > 0;
    }

    public User bootstrapAdmin(String username, String password, String fullName, String email) {
        if (hasAnyAdmin()) {
            throw new IllegalStateException("An Administrator account is already registered.");
        }
        if (!ValidationUtil.isNotBlank(username) || username.trim().length() < 3) {
            throw new IllegalArgumentException("Username must be at least 3 characters.");
        }
        if (!ValidationUtil.isNotBlank(password) || password.length() < 6) {
            throw new IllegalArgumentException("Password must be at least 6 characters.");
        }
        if (!ValidationUtil.isValidEmail(email)) {
            throw new IllegalArgumentException("Please provide a valid email address.");
        }

        User admin = new User();
        admin.setUsername(username.trim());
        admin.setPasswordHash(PasswordUtil.hashPassword(password));
        admin.setFullName(ValidationUtil.isNotBlank(fullName) ? fullName.trim() : "System Administrator");
        admin.setEmail(email.trim());
        admin.setRole(Role.ADMIN);
        admin.setActive(true);

        int id = userDao.insert(admin);
        admin.setId(id);
        auditDao.insert(new AuditLog(id, "BOOTSTRAP", "USER", String.valueOf(id), "Initial administrator bootstrapped"));
        logger.info("Bootstrap admin '{}' created successfully.", username);
        return admin;
    }

    public User createUser(User user, String plaintextPassword) {
        if (!isAdmin()) {
            throw new SecurityException("Only Administrators can create accounts.");
        }
        if (userDao.findByUsername(user.getUsername()).isPresent()) {
            throw new IllegalArgumentException("Username '" + user.getUsername() + "' is already taken.");
        }
        if (userDao.findByEmail(user.getEmail()).isPresent()) {
            throw new IllegalArgumentException("Email '" + user.getEmail() + "' is already registered.");
        }
        user.setPasswordHash(PasswordUtil.hashPassword(plaintextPassword));
        int id = userDao.insert(user);
        user.setId(id);
        auditDao.insert(new AuditLog(currentUser != null ? currentUser.getId() : null, "CREATE_USER", "USER", String.valueOf(id), "Created user " + user.getUsername()));
        return user;
    }

    public List<User> getAllUsers() {
        return userDao.findAll();
    }
}
