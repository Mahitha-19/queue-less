package queueless_backend.service;
import queueless_backend.exception.ConflictException;
import queueless_backend.exception.ResourceNotFoundException;
import queueless_backend.dto.PatientProfileRequest;
import queueless_backend.entity.Patient;
import queueless_backend.repository.PatientRepository;
import queueless_backend.security.JwtService;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PatientService {

    private final PatientRepository patientRepository;
    private final JwtService jwtService;

    public PatientService(
            PatientRepository patientRepository,
            JwtService jwtService
    ) {
        this.patientRepository = patientRepository;
        this.jwtService = jwtService;
    }

    @Transactional
    public Patient createPatient(
            String phone,
            PatientProfileRequest request
    ) {

        if (patientRepository.existsByPhone(phone)) {
            throw new ConflictException("Patient already exists");
        }

        if (request.getEmail() != null &&
                !request.getEmail().isBlank() &&
                patientRepository.existsByEmail(request.getEmail())) {

            throw new ConflictException("Email already registered");
        }

        Patient patient = new Patient();

        patient.setName(request.getName());
        patient.setPhone(phone);
        patient.setEmail(request.getEmail());
        patient.setVerified(true);

        return patientRepository.save(patient);
    }

    public Patient findByPhone(String phone) {

        return patientRepository.findByPhone(phone)
                .orElseThrow(() ->
         new ResourceNotFoundException("Patient not found"));
    }

    public boolean patientExists(String phone) {

        return patientRepository.existsByPhone(phone);
    }

    public String generateToken(Patient patient) {

        return jwtService.generateToken(patient);
    }
}