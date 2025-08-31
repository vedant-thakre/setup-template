package com.project.ghibli.services;


import com.project.ghibli.util.AuthProvider;
import com.project.ghibli.model.User;
import com.project.ghibli.repository.UserRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    @Autowired
    private UserRepo repo;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public User register(User user) {
        System.out.println(user);
        if (repo.findByEmail(user.getEmail()).isPresent()) {
            throw new IllegalArgumentException("Email already registered");
        }
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setProvider(AuthProvider.EMAIL);
        return repo.save(user);
    }

    public User login(User user) {
        // 1. Check if email exists
        System.out.println("login " + user);
        User existingUser = repo.findByEmail(user.getEmail())
                .orElseThrow(() -> new IllegalArgumentException("User not found please register first."));

        // 2. Check password
        if (!passwordEncoder.matches(user.getPassword(), existingUser.getPassword())) {
            throw new IllegalArgumentException("Incorrect password");
        }

        // 3. Return user (excluding password in DTO later)
        return existingUser;
    }

}
