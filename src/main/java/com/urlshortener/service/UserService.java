package com.urlshortener.service;

import com.urlshortener.entity.User;
import com.urlshortener.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordService passwordService;

    /**
     * Creates a new user with encrypted password
     * @param username the username
     * @param email the email
     * @param plainPassword the plain text password (will be encrypted)
     * @return the created user
     */
    public User createUser(String username, String email, String plainPassword) {
        // Validate password strength
        if (!passwordService.isPasswordValid(plainPassword)) {
            throw new IllegalArgumentException("Password must be at least 8 characters long and contain uppercase, lowercase, digit, and special character");
        }

        // Check if user already exists
        if (userRepository.findByUsername(username).isPresent()) {
            throw new IllegalArgumentException("Username already exists");
        }

        if (userRepository.findByEmail(email).isPresent()) {
            throw new IllegalArgumentException("Email already exists");
        }

        // Encrypt the password
        String encryptedPassword = passwordService.encryptPassword(plainPassword);

        // Create and save user
        User user = new User(username, email, encryptedPassword);
        return userRepository.save(user);
    }

    /**
     * Authenticates a user by username and password
     * @param username the username
     * @param plainPassword the plain text password
     * @return the user if authentication successful, null otherwise
     */
    public User authenticateUser(String username, String plainPassword) {
        Optional<User> userOpt = userRepository.findByUsername(username);
        
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            if (passwordService.verifyPassword(plainPassword, user.getPassword())) {
                return user;
            }
        }
        
        return null;
    }

    /**
     * Updates a user's password
     * @param userId the user ID
     * @param oldPassword the current password
     * @param newPassword the new password
     * @return true if password updated successfully
     */
    public boolean updatePassword(Long userId, String oldPassword, String newPassword) {
        Optional<User> userOpt = userRepository.findById(userId);
        
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            
            // Verify old password
            if (passwordService.verifyPassword(oldPassword, user.getPassword())) {
                // Validate new password
                if (passwordService.isPasswordValid(newPassword)) {
                    // Encrypt and update password
                    String encryptedNewPassword = passwordService.encryptPassword(newPassword);
                    user.setPassword(encryptedNewPassword);
                    userRepository.save(user);
                    return true;
                } else {
                    throw new IllegalArgumentException("New password must be at least 8 characters long and contain uppercase, lowercase, digit, and special character");
                }
            } else {
                throw new IllegalArgumentException("Current password is incorrect");
            }
        }
        
        return false;
    }

    /**
     * Resets a user's password (admin function)
     * @param userId the user ID
     * @param newPassword the new password
     * @return true if password reset successfully
     */
    public boolean resetPassword(Long userId, String newPassword) {
        Optional<User> userOpt = userRepository.findById(userId);
        
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            
            // Validate new password
            if (passwordService.isPasswordValid(newPassword)) {
                // Encrypt and update password
                String encryptedNewPassword = passwordService.encryptPassword(newPassword);
                user.setPassword(encryptedNewPassword);
                userRepository.save(user);
                return true;
            } else {
                throw new IllegalArgumentException("New password must be at least 8 characters long and contain uppercase, lowercase, digit, and special character");
            }
        }
        
        return false;
    }

    /**
     * Gets a user by ID
     * @param id the user ID
     * @return the user if found
     */
    public Optional<User> getUserById(Long id) {
        return userRepository.findById(id);
    }

    /**
     * Gets a user by username
     * @param username the username
     * @return the user if found
     */
    public Optional<User> getUserByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    /**
     * Gets a user by email
     * @param email the email
     * @return the user if found
     */
    public Optional<User> getUserByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    /**
     * Gets all users
     * @return list of all users
     */
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    /**
     * Deletes a user
     * @param id the user ID
     * @return true if user deleted successfully
     */
    public boolean deleteUser(Long id) {
        if (userRepository.existsById(id)) {
            userRepository.deleteById(id);
            return true;
        }
        return false;
    }
}
