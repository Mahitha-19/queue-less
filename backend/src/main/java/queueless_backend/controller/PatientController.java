package queueless_backend.controller;

import jakarta.validation.Valid;
import queueless_backend.exception.BadRequestException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import queueless_backend.dto.PatientOtpRequest;
import queueless_backend.dto.PatientProfileRequest;
import queueless_backend.dto.VerifyOtpRequest;
import queueless_backend.entity.Patient;
import queueless_backend.service.OtpService;
import queueless_backend.service.PatientService;
import org.springframework.transaction.annotation.Transactional;
import java.util.Map;

@RestController
@RequestMapping("/api/patients")
public class PatientController {

    private final OtpService otpService;
    private final PatientService patientService;

    public PatientController(
            OtpService otpService,
            PatientService patientService
    ) {
        this.otpService = otpService;
        this.patientService = patientService;
    }

    // ==========================================
    // REQUEST OTP
    // ==========================================

    @PostMapping("/request-otp")
    public ResponseEntity<Map<String, String>> requestOtp(
            @Valid @RequestBody PatientOtpRequest request
    ) {
        otpService.generateAndSaveOtp(request.getPhone());

        return ResponseEntity.accepted().body(
                Map.of(
                        "message",
                        "If the number is eligible, an OTP will be sent."
                )
        );
    }

    // ==========================================
    // VERIFY OTP
    // ==========================================

    @PostMapping("/verify-otp")
    public ResponseEntity<Map<String, Object>> verifyOtp(
            @Valid @RequestBody VerifyOtpRequest request
    ) {

        String phone = request.getPhone();

        // First verify OTP
        otpService.verifyOtp(
                phone,
                request.getOtp()
        );

        // Check whether patient already exists
        boolean patientExists =
                patientService.patientExists(phone);

        // ======================================
        // EXISTING PATIENT
        // ======================================

        if (patientExists) {

            Patient patient =
                    patientService.findByPhone(phone);

            String token =
                    patientService.generateToken(patient);

            // OTP has now fulfilled its purpose.
            // Consume it so it cannot be reused.
            otpService.consumeVerifiedOtp(phone);

            return ResponseEntity.ok(
                    Map.of(
                            "message",
                            "OTP verified successfully",

                            "isNewPatient",
                            false,

                            "token",
                            token
                    )
            );
        }

        // ======================================
        // NEW PATIENT
        // ======================================

        return ResponseEntity.ok(
                Map.of(
                        "message",
                        "OTP verified successfully",

                        "isNewPatient",
                        true,

                        "phone",
                        phone
                )
        );
    }

    // ==========================================
    // CREATE PATIENT PROFILE
    // ==========================================

    @Transactional
    @PostMapping("/profile")
    public ResponseEntity<Map<String, Object>> createProfile(
            @RequestParam String phone,
            @Valid @RequestBody PatientProfileRequest request
    ) {
        if (!otpService.isOtpVerified(phone)) {
            throw new BadRequestException(
                    "OTP verification required before creating profile"
            );
        }

        Patient patient = patientService.createPatient(
                phone,
                request
        );

        // Consume the verified OTP after profile creation.
        otpService.consumeVerifiedOtp(phone);

        String token = patientService.generateToken(patient);

        return ResponseEntity.status(HttpStatus.CREATED).body(
                Map.of(
                        "message", "Patient profile created successfully",
                        "token", token,
                        "patientId", patient.getId()
                )
        );
    }
}