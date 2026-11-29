package com.busfleetmanagement.system.service;

import com.busfleetmanagement.system.dto.LoginRequest;
import com.busfleetmanagement.system.dto.LoginResponse;
import com.busfleetmanagement.system.entity.Owner;
import com.busfleetmanagement.system.exception.BadRequestException;
import com.busfleetmanagement.system.repository.OwnerRepository;
import com.busfleetmanagement.system.security.SessionManager;
import org.springframework.security.crypto.argon2.Argon2PasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class AuthService {

    private final OwnerRepository ownerRepository;
    private final SessionManager sessionManager;

    PasswordEncoder encoder = Argon2PasswordEncoder.defaultsForSpringSecurity_v5_8();

    public AuthService(
            OwnerRepository ownerRepository,
            SessionManager sessionManager
    ) {
        this.ownerRepository = ownerRepository;
        this.sessionManager = sessionManager;
    }

    public LoginResponse login(LoginRequest request) {

        Optional<Owner> ownerOptional =
                ownerRepository.findByUsername(request.getUsername());

        if (ownerOptional.isEmpty()) {
            throw new RuntimeException("Invalid username or password");
        }

        Owner owner = ownerOptional.get();

        if (!encoder.matches(request.getPassword(), owner.getPassword())) {
            throw new RuntimeException("Invalid username or password");
        }

        // Create server-side session
        String sessionId = sessionManager.createSession(owner.getOwnerId());

        return new LoginResponse(
                "Login successful",
                owner.getOwnerId(),
                owner.getUsername(),
                owner.getName(),
                sessionId
        );
    }

    public void changePassword(String userID, String oldPassword, String newPassword) {
        Integer userIDInt = Integer.parseInt(userID);

        Optional<Owner> ownerOptional =
                ownerRepository.findById(userIDInt);

        if (ownerOptional.isEmpty()) {
            throw new BadRequestException("Invalid user id");
        }

        Owner owner = ownerOptional.get();

        if (!encoder.matches(oldPassword, owner.getPassword())) {
            throw new RuntimeException("Invalid password");
        }

        String newHashedPassword = encoder.encode(newPassword);

        owner.setPassword(newHashedPassword);

        ownerRepository.save(owner);
    }

    public void logout(String sessionId) {
        sessionManager.removeSession(sessionId);
    }
}