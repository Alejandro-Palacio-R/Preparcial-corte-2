package com.openbanking.finlink.service;

import com.openbanking.finlink.dto.AuthDtos.AuthResponse;
import com.openbanking.finlink.dto.AuthDtos.LoginRequest;
import com.openbanking.finlink.dto.AuthDtos.RegisterRequest;
import com.openbanking.finlink.model.User;
import com.openbanking.finlink.repository.UserRepository;
import com.openbanking.finlink.security.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager,
            JwtService jwtService
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new IllegalArgumentException("El correo ya esta registrado");
        }
        User user = userRepository.save(new User(
                request.fullName(),
                request.email().toLowerCase(),
                passwordEncoder.encode(request.password())
        ));
        return new AuthResponse(jwtService.generateToken(user), user.getFullName(), user.getEmail());
    }

    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(
                request.email().toLowerCase(), request.password()));
        User user = userRepository.findByEmail(request.email().toLowerCase())
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado"));
        return new AuthResponse(jwtService.generateToken(user), user.getFullName(), user.getEmail());
    }

}
