package queueless_backend.repository;

import queueless_backend.entity.PatientOtp;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PatientOtpRepository
        extends JpaRepository<PatientOtp, Long> {

    Optional<PatientOtp> findTopByPhoneOrderByIdDesc(String phone);
}