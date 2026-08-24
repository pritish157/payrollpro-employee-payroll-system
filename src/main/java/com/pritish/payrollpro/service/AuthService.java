package com.pritish.payrollpro.service;

import com.pritish.payrollpro.dto.AuthRequest;
import com.pritish.payrollpro.dto.AuthResponse;
import com.pritish.payrollpro.dto.RegisterRequest;
import com.pritish.payrollpro.entity.Role;
import com.pritish.payrollpro.entity.User;
import com.pritish.payrollpro.exception.ResourceAlreadyExistsException;
import com.pritish.payrollpro.repository.UserRepository;
import com.pritish.payrollpro.security.JwtTokenProvider;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;

    public AuthService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       AuthenticationManager authenticationManager,
                       JwtTokenProvider jwtTokenProvider) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtTokenProvider = jwtTokenProvider;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new ResourceAlreadyExistsException("Email is already registered: " + request.getEmail());
        }

        Role role = request.getRole() != null ? request.getRole() : Role.HR;
        User user = new User(
                request.getName(),
                request.getEmail(),
                passwordEncoder.encode(request.getPassword()),
                role
        );
        userRepository.save(user);

        String token = jwtTokenProvider.generateTokenForUser(user.getEmail(), user.getRole().name());
        return new AuthResponse(token, "User registered successfully", user.getEmail(), user.getRole().name());
    }

    public AuthResponse login(AuthRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );

        String token = jwtTokenProvider.generateToken(authentication);
        String role = authentication.getAuthorities().stream()
                .findFirst()
                .map(r -> r.getAuthority().replace("ROLE_", ""))
                .orElse("HR");

        return new AuthResponse(token, "Login successful", request.getEmail(), role);
    }
}
