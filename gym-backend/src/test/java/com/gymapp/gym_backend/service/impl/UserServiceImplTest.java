package com.gymapp.gym_backend.service.impl;

import com.gymapp.gym_backend.entity.User;
import com.gymapp.gym_backend.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UserServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserServiceImpl service;

    @Test
    void registerUser_throwsException_whenEmailAlreadyRegistered() {
        User newUser = new User();
        newUser.setEmail("existing@example.com");

        when(userRepository.findByEmail("existing@example.com"))
                .thenReturn(Optional.of(new User()));

        assertThatThrownBy(() -> service.registerUser(newUser))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("already registered");
    }

    @Test
    void registerUser_encodesPasswordAndSavesUser_whenEmailNotTaken() {
        User newUser = new User();
        newUser.setEmail("new@example.com");
        newUser.setPassword("plainTextPassword123");

        when(userRepository.findByEmail("new@example.com")).thenReturn(Optional.empty());
        when(passwordEncoder.encode("plainTextPassword123")).thenReturn("$2a$encodedHash");

        User savedUser = new User();
        when(userRepository.save(any(User.class))).thenReturn(savedUser);

        User result = service.registerUser(newUser);

        verify(passwordEncoder, times(1)).encode("plainTextPassword123");
        assertThat(newUser.getPassword()).isEqualTo("$2a$encodedHash");
        assertThat(result).isEqualTo(savedUser);
    }

}
