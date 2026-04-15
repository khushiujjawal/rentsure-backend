package com.rentsure.backend.auth.service;

import com.rentsure.backend.auth.dto.*;
import com.rentsure.backend.auth.entity.BlacklistedToken;
import com.rentsure.backend.auth.repository.BlacklistedTokenRepository;
import com.rentsure.backend.security.JwtUtil;
import com.rentsure.backend.user.entity.User;
import com.rentsure.backend.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final BlacklistedTokenRepository blacklistRepo;
    private final PasswordEncoder encoder;
    private final JwtUtil jwtUtil;

    public void register(RegisterRequest req) {

        userRepository.findByEmail(req.getEmail())
                .ifPresent(u -> {
                    throw new RuntimeException("User already exists");
                });

        User user = new User();
        user.setName(req.getName());
        user.setEmail(req.getEmail());
        user.setPassword(encoder.encode(req.getPassword()));
        user.setRole(req.getRole());

        userRepository.save(user);
    }

    public AuthResponse login(LoginRequest req) {

        User user = userRepository.findByEmail(req.getEmail())
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!encoder.matches(req.getPassword(), user.getPassword())) {
            throw new RuntimeException("Invalid password");
        }

        String token = jwtUtil.generateToken(user.getEmail());

        return new AuthResponse(token, user.getRole().name());
    }

    public void logout(String token) {

        if (blacklistRepo.existsByToken(token)) {
            return;
        }

        BlacklistedToken bt = new BlacklistedToken();
        bt.setToken(token);

        blacklistRepo.save(bt);

    }

}