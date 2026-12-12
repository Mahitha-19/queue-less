package queueless_backend.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;
import queueless_backend.entity.Token;
import queueless_backend.entity.TokenStatus;

public interface TokenRepositoryyy extends JpaRepository<Token, Long> {

    // Find tokens by clinic, date, and status
    List<Token> findByClinicIdAndTokenDateAndStatusOrderByTokenNumberAsc(
            Long clinicId,
            LocalDate tokenDate,
            TokenStatus status
    );

    // Find the latest token number for a clinic on a particular date
    Optional<Token> findTopByClinicIdAndTokenDateOrderByTokenNumberDesc(
            Long clinicId,
            LocalDate tokenDate
    );

    // Lock the latest token records
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
           SELECT t FROM Token t
           WHERE t.clinic.id = :clinicId
             AND t.tokenDate = :tokenDate
           ORDER BY t.tokenNumber DESC
           """)
    List<Token> findLastTokenForUpdate(
            @Param("clinicId") Long clinicId,
            @Param("tokenDate") LocalDate tokenDate
    );

    // Check whether the patient already has an active token
    boolean existsByPatientIdAndClinicIdAndStatusIn(
            Long patientId,
            Long clinicId,
            List<TokenStatus> statuses
    );


    List<Token> findByClinicIdAndTokenDateAndStatusAndStartedAtIsNotNullAndCompletedAtIsNotNull(
            Long clinicId,
            LocalDate tokenDate,
            TokenStatus status
    );

    // Find all tokens belonging to a patient
    List<Token> findByPatientIdOrderByBookedAtDesc(Long patientId);

    // Find a specific token belonging to a patient
    Optional<Token> findByIdAndPatientId(Long tokenId, Long patientId);

    // Find the patient's latest token
    List<Token> findByPatientIdOrderByIdDesc(Long patientId);
}