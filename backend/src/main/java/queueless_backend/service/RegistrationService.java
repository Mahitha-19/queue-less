
package queueless_backend.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import queueless_backend.dto.RegistrationRequest;
import queueless_backend.entity.Clinic;
import queueless_backend.entity.ClinicOwner;
import queueless_backend.exception.BadRequestException;
import queueless_backend.exception.ConflictException;
import queueless_backend.repository.ClinicOwnerRepository;
import queueless_backend.repository.ClinicRepository;

import java.time.LocalDateTime;

@Service
public class RegistrationService {

    private final ClinicOwnerRepository ownerRepository;
    private final ClinicRepository clinicRepository;
    private final PasswordEncoder passwordEncoder;

    public RegistrationService(
            ClinicOwnerRepository ownerRepository,
            ClinicRepository clinicRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.ownerRepository = ownerRepository;
        this.clinicRepository = clinicRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public String registerClinic(RegistrationRequest request) {

        // Validate clinic timings
        if (!request.getOpeningTime().isBefore(request.getClosingTime())) {
            throw new BadRequestException(
                    "Opening time must be before closing time"
            );
        }

        // Check owner email
        String email = request.getEmail().trim().toLowerCase();

        if (ownerRepository.existsByEmail(email)) {
            throw new ConflictException("Email already exists");
        }

        // Check owner phone
        String phoneNumber = request.getPhoneNumber().trim();

        if (ownerRepository.existsByPhoneNumber(phoneNumber)) {
            throw new ConflictException("Phone number already exists");
        }

        // Create clinic owner
        ClinicOwner owner = new ClinicOwner();

        owner.setOwnerName(request.getOwnerName().trim());
        owner.setEmail(email);
        owner.setPhoneNumber(phoneNumber);

        // Store the encoded password, never the raw password
        owner.setPassword(
                passwordEncoder.encode(request.getPassword())
        );

        // Save owner
        ClinicOwner savedOwner = ownerRepository.save(owner);

        // Create clinic
        Clinic clinic = new Clinic();

        clinic.setClinicName(request.getClinicName().trim());
        clinic.setAddress(request.getAddress().trim());
        clinic.setOpeningTime(request.getOpeningTime());
        clinic.setClosingTime(request.getClosingTime());
        clinic.setCreatedAt(LocalDateTime.now());

        // Connect clinic to its owner
        clinic.setOwner(savedOwner);

        // Save clinic
        clinicRepository.save(clinic);

        return "Clinic Registered Successfully";
    }
}
