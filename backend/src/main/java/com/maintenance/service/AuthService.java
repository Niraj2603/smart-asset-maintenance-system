package com.maintenance.service;

import com.maintenance.config.JwtUtil;
import com.maintenance.dto.AuthRequest;
import com.maintenance.dto.AuthResponse;
import com.maintenance.model.User;
import com.maintenance.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public AuthResponse login(AuthRequest request) {
        if (request == null || request.username() == null || request.password() == null) {
            throw new BadCredentialsException("Missing credentials.");
        }

        User user = userRepository.findByUsername(request.username())
                .orElseThrow(() -> new BadCredentialsException("Invalid username or password."));

        if (!passwordEncoder.matches(request.password(), user.getPassword())) {
            throw new BadCredentialsException("Invalid username or password.");
        }

        String role = user.getRole().name();
        return new AuthResponse(jwtUtil.generateToken(user.getUsername(), role), role, user.getUsername());
    }
}
