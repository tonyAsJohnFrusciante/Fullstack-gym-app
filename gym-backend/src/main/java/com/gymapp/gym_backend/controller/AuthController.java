package com.gymapp.gym_backend.controller;

import com.gymapp.gym_backend.dto.*;
import com.gymapp.gym_backend.entity.User;
import com.gymapp.gym_backend.entity.enums.Role;
import com.gymapp.gym_backend.security.JwtUtil;
import com.gymapp.gym_backend.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserService userService;
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;


    public AuthController(
            UserService userService,
            AuthenticationManager authenticationManager,
            JwtUtil jwtUtil)
    {
        this.userService = userService;
        this.authenticationManager = authenticationManager;
        this.jwtUtil = jwtUtil;
    }

    @PostMapping("/register")
    public ResponseEntity<UserResponse> register(@Valid @RequestBody RegisterRequest request) {

        User user = new User(
                request.getName(),
                request.getLastName(),
                request.getEmail(),
                request.getTelephone(),
                request.getPassword(),
                Role.MEMBER
        );

        User saved = userService.registerUser(user);

        UserResponse response = new UserResponse(
                saved.getId(),
                saved.getName(),
                saved.getLastName(),
                saved.getEmail(),
                saved.getTelephone(),
                saved.getRole().name()
        );

        return ResponseEntity.ok(response);
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest request) {

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(),
                        request.getPassword()
                )
        );

        UserDetails userDetails = (UserDetails) authentication.getPrincipal();

        String role = userDetails.getAuthorities()
                .iterator()
                .next()
                .getAuthority();

        String token = jwtUtil.generateToken(
                userDetails.getUsername(),
                role
        );

        return ResponseEntity.ok(new LoginResponse(token));
    }

}
