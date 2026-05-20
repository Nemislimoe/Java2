package com.wallet.service;

import com.wallet.dto.ChangePasswordDto;
import com.wallet.dto.UserRegistrationDto;
import com.wallet.exception.ResourceNotFoundException;
import com.wallet.model.User;
import com.wallet.model.enums.Role;
import com.wallet.model.enums.UserStatus;
import com.wallet.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class UserService {
    private static final Logger log = LoggerFactory.getLogger(UserService.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public User register(UserRegistrationDto dto) {
        if (userRepository.existsByEmail(dto.getEmail()))
            throw new IllegalArgumentException("Email вже використовується: " + dto.getEmail());
        if (!dto.isPasswordMatch())
            throw new IllegalArgumentException("Паролі не співпадають");

        User user = new User();
        user.setName(dto.getName());
        user.setEmail(dto.getEmail());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setRole(Role.USER);
        user.setStatus(UserStatus.ACTIVE);

        User saved = userRepository.save(user);
        log.info("New user registered: {}", saved.getEmail());
        return saved;
    }

    @Transactional(readOnly = true)
    public User findByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Користувача не знайдено: " + email));
    }

    @Transactional(readOnly = true)
    public User findById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Користувача не знайдено: " + id));
    }

    @Transactional(readOnly = true)
    public List<User> findAll() {
        return userRepository.findAllByOrderByCreatedAtDesc();
    }

    public void changePassword(User user, ChangePasswordDto dto) {
        if (!passwordEncoder.matches(dto.getCurrentPassword(), user.getPassword()))
            throw new IllegalArgumentException("Поточний пароль невірний");
        if (!dto.isPasswordMatch())
            throw new IllegalArgumentException("Нові паролі не співпадають");
        user.setPassword(passwordEncoder.encode(dto.getNewPassword()));
        userRepository.save(user);
        log.info("Password changed for user: {}", user.getEmail());
    }

    public void blockUser(Long userId) {
        User user = findById(userId);
        user.setStatus(UserStatus.BLOCKED);
        userRepository.save(user);
        log.info("User blocked: {}", user.getEmail());
    }

    public void unblockUser(Long userId) {
        User user = findById(userId);
        user.setStatus(UserStatus.ACTIVE);
        userRepository.save(user);
        log.info("User unblocked: {}", user.getEmail());
    }

    @Transactional(readOnly = true)
    public long countAll() { return userRepository.count(); }
}
