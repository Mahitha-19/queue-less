package queueless_backend.service;
import queueless_backend.exception.BadRequestException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import queueless_backend.entity.ClinicOwner;
import queueless_backend.repository.ClinicOwnerRepository;
import queueless_backend.security.JwtService;

@Service
public class ClinicOwnerService {

    private final ClinicOwnerRepository ownerRepository;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;

    public ClinicOwnerService(
            ClinicOwnerRepository ownerRepository,
            JwtService jwtService,
            PasswordEncoder passwordEncoder
    ) {
        this.ownerRepository = ownerRepository;
        this.jwtService = jwtService;
        this.passwordEncoder = passwordEncoder;
    }

    public String login(String email, String password) {

        ClinicOwner owner = ownerRepository
                .findByEmail(email)
                .orElseThrow(() ->
         new BadRequestException("Invalid email or password"));

        if (!passwordEncoder.matches(
                password,
                owner.getPassword()
        )) {
            throw new RuntimeException(
                    "Invalid email or password"
            );
        }

        return jwtService.generateOwnerToken(owner);
    }
}