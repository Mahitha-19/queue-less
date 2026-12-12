package queueless_backend.service;

import queueless_backend.entity.PatientOtp;
import queueless_backend.repository.PatientOtpRepository;
import queueless_backend.exception.BadRequestException;
import queueless_backend.exception.ResourceNotFoundException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;

@Service
public class OtpService {

    private final PatientOtpRepository patientOtpRepository;

    private final SecureRandom secureRandom = new SecureRandom();

    public OtpService(
            PatientOtpRepository patientOtpRepository
    ) {
        this.patientOtpRepository = patientOtpRepository;
    }

    @Transactional
    public String generateAndSaveOtp(String phone) {

        String otp = String.format(
                "%06d",
                secureRandom.nextInt(1_000_000)
        );

        LocalDateTime expiresAt =
                LocalDateTime.now().plusMinutes(5);

        PatientOtp patientOtp =
                new PatientOtp(
                        phone,
                        otp,
                        expiresAt
                );

        patientOtpRepository.save(patientOtp);

        return otp;
    }

    @Transactional
    public void verifyOtp(
            String phone,
            String enteredOtp
    ) {

        PatientOtp patientOtp =
                patientOtpRepository
                        .findTopByPhoneOrderByIdDesc(phone)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "OTP not found"
                                )
                        );

        // OTP has already been successfully verified
        if (patientOtp.isVerified()) {

            throw new BadRequestException(
                    "OTP already used"
            );
        }

        // Check expiry
        if (LocalDateTime.now()
                .isAfter(patientOtp.getExpiresAt())) {

            throw new BadRequestException(
                    "OTP expired"
            );
        }

        // Check OTP value
        if (!patientOtp.getOtp()
                .equals(enteredOtp)) {

            throw new BadRequestException(
                    "Invalid OTP"
            );
        }

        // Mark OTP as successfully verified
        patientOtp.setVerified(true);

        patientOtpRepository.save(patientOtp);
    }

    /**
     * Checks whether the latest OTP for this phone
     * was successfully verified.
     */
    public boolean isOtpVerified(String phone) {

        return patientOtpRepository
                .findTopByPhoneOrderByIdDesc(phone)
                .map(PatientOtp::isVerified)
                .orElse(false);
    }

    /**
     * Consumes the verified OTP so that it cannot
     * be reused again.
     */
    @Transactional
    public void consumeVerifiedOtp(String phone) {

        PatientOtp patientOtp =
                patientOtpRepository
                        .findTopByPhoneOrderByIdDesc(phone)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Verified OTP not found"
                                )
                        );

        if (!patientOtp.isVerified()) {

            throw new BadRequestException(
                    "OTP verification required"
            );
        }

        patientOtpRepository.delete(patientOtp);
    }
}