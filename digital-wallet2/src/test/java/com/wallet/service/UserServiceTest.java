package com.wallet.service;

import com.wallet.dto.ChangePasswordDto;
import com.wallet.dto.UserRegistrationDto;
import com.wallet.exception.ResourceNotFoundException;
import com.wallet.model.User;
import com.wallet.model.enums.UserStatus;
import com.wallet.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("UserService Tests")
class UserServiceTest {

    @Mock UserRepository userRepository;
    @Mock PasswordEncoder passwordEncoder;
    @InjectMocks UserService userService;

    private UserRegistrationDto validDto;

    @BeforeEach
    void setUp() {
        validDto = new UserRegistrationDto();
        validDto.setName("Іван Петренко");
        validDto.setEmail("ivan@test.com");
        validDto.setPassword("password123");
        validDto.setConfirmPassword("password123");
    }

    @Test
    @DisplayName("Успішна реєстрація нового користувача")
    void register_validDto_returnsUser() {
        when(userRepository.existsByEmail(anyString())).thenReturn(false);
        when(passwordEncoder.encode(anyString())).thenReturn("encoded_password");
        when(userRepository.save(any(User.class))).thenAnswer(inv -> {
            User u = inv.getArgument(0);
            u.setId(1L);
            return u;
        });
        User result = userService.register(validDto);
        assertThat(result).isNotNull();
        assertThat(result.getEmail()).isEqualTo("ivan@test.com");
        assertThat(result.getPassword()).isEqualTo("encoded_password");
        verify(userRepository).save(any(User.class));
    }

    @Test
    @DisplayName("Реєстрація з існуючим email кидає виняток")
    void register_duplicateEmail_throws() {
        when(userRepository.existsByEmail("ivan@test.com")).thenReturn(true);
        assertThatThrownBy(() -> userService.register(validDto))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Email вже використовується");
        verify(userRepository, never()).save(any());
    }

    @Test
    @DisplayName("Реєстрація з різними паролями кидає виняток")
    void register_passwordMismatch_throws() {
        validDto.setConfirmPassword("different");
        when(userRepository.existsByEmail(anyString())).thenReturn(false);
        assertThatThrownBy(() -> userService.register(validDto))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Паролі не співпадають");
    }

    @Test
    @DisplayName("Пошук неіснуючого email кидає ResourceNotFoundException")
    void findByEmail_notFound_throws() {
        when(userRepository.findByEmail("nobody@test.com")).thenReturn(Optional.empty());
        assertThatThrownBy(() -> userService.findByEmail("nobody@test.com"))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    @DisplayName("Блокування користувача змінює статус на BLOCKED")
    void blockUser_setsBlocked() {
        User user = new User();
        user.setId(1L);
        user.setEmail("u@test.com");
        user.setStatus(UserStatus.ACTIVE);
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(userRepository.save(any())).thenReturn(user);
        userService.blockUser(1L);
        assertThat(user.getStatus()).isEqualTo(UserStatus.BLOCKED);
    }

    @Test
    @DisplayName("Зміна пароля з невірним поточним паролем кидає виняток")
    void changePassword_wrongCurrent_throws() {
        User user = new User();
        user.setPassword("hashed");
        ChangePasswordDto dto = new ChangePasswordDto();
        dto.setCurrentPassword("wrong");
        dto.setNewPassword("new123");
        dto.setConfirmPassword("new123");
        when(passwordEncoder.matches("wrong", "hashed")).thenReturn(false);
        assertThatThrownBy(() -> userService.changePassword(user, dto))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Поточний пароль невірний");
    }

    @Test
    @DisplayName("Розблокування користувача змінює статус на ACTIVE")
    void unblockUser_setsActive() {
        User user = new User();
        user.setId(1L);
        user.setStatus(UserStatus.BLOCKED);
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(userRepository.save(any())).thenReturn(user);
        userService.unblockUser(1L);
        assertThat(user.getStatus()).isEqualTo(UserStatus.ACTIVE);
    }
}
