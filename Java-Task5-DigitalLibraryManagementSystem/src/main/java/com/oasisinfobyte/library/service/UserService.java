package com.oasisinfobyte.library.service;

import com.oasisinfobyte.library.model.Role;
import com.oasisinfobyte.library.model.User;
import com.oasisinfobyte.library.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    public boolean emailExists(String email) {
        return userRepository.existsByEmail(email);
    }

    public User register(String name, String email, String rawPassword) {
        User user = new User(name, email, PasswordUtil.hash(rawPassword), Role.USER);
        return userRepository.save(user);
    }

    public Optional<User> authenticate(String email, String rawPassword) {
        Optional<User> userOpt = userRepository.findByEmail(email);
        if (userOpt.isPresent() && PasswordUtil.matches(rawPassword, userOpt.get().getPassword())) {
            return userOpt;
        }
        return Optional.empty();
    }

    public List<User> getAllMembers() {
        return userRepository.findAll();
    }

    public void ensureAdminExists() {
        if (!userRepository.existsByEmail("admin@oasisinfobyte.com")) {
            User admin = new User("Library Admin", "admin@oasisinfobyte.com",
                    PasswordUtil.hash("admin123"), Role.ADMIN);
            userRepository.save(admin);
        }
    }
}
