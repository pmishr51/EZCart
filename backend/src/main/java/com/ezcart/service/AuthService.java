package com.ezcart.service;

import com.ezcart.domain.*;
import com.ezcart.dto.Dtos.*;
import com.ezcart.repository.UserRepository;
import com.ezcart.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {
  private final UserRepository users;
  private final PasswordEncoder encoder;
  private final JwtService jwt;

  public AuthResponse signup(SignupRequest r) {
    users.findByUsername(r.username())
        .ifPresent(u -> {
          throw new IllegalArgumentException("Username already exists");
        });

    users.findByEmail(r.email())
        .ifPresent(u -> {
          throw new IllegalArgumentException("Account with this email already exists");
        });

    User u = User.builder()
        .username(r.username().trim())
        .password(encoder.encode(r.password()))
        .email(r.email().trim().toLowerCase())
        .firstName(r.firstName().trim())
        .lastName(r.lastName().trim())
        .telephone(r.telephone().trim())
        .role(Role.CUSTOMER)
        .build();

    users.save(u);

    return login(new LoginRequest(r.username(), r.password()));
  }

  public AuthResponse login(LoginRequest r) {
    User u = users.findByUsername(r.username())
        .orElseThrow(() -> new IllegalArgumentException("Invalid username"));

    if (u.getPassword() == null || !u.getPassword().startsWith("$2")) {
      throw new IllegalStateException("Stored password is not securely hashed");
    }

    boolean ok = encoder.matches(r.password(), u.getPassword());

    if (!ok) {
      throw new IllegalArgumentException("Wrong password");
    }

    return new AuthResponse(
        jwt.createToken(u),
        new AuthUser(
            u.getId(),
            u.getUsername(),
            u.getFirstName(),
            u.getLastName(),
            u.getEmail(),
            u.getRole()));
  }
}