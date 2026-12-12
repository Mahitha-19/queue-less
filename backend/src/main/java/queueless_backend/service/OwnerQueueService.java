
package queueless_backend.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import queueless_backend.dto.OwnerQueueResponse;
import queueless_backend.entity.Clinic;
import queueless_backend.entity.Token;
import queueless_backend.entity.TokenStatus;
import queueless_backend.exception.ConflictException;
import queueless_backend.exception.ResourceNotFoundException;
import queueless_backend.repository.ClinicRepository;
import queueless_backend.repository.TokenRepositoryyy;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class OwnerQueueService {

    private final TokenRepositoryyy tokenRepository;
    private final ClinicRepository clinicRepository;

    public OwnerQueueService(
            TokenRepositoryyy tokenRepository,
            ClinicRepository clinicRepository
    ) {
        this.tokenRepository = tokenRepository;
        this.clinicRepository = clinicRepository;
    }

    // Verify that the logged-in owner owns the clinic
    private Clinic getOwnerClinic(Long clinicId, String ownerEmail) {
        return clinicRepository
                .findByIdAndOwnerEmail(clinicId, ownerEmail)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Clinic not found or you are not authorized to access this clinic"
                        )
                );
    }

    // View waiting queue
    public List<OwnerQueueResponse> getWaitingQueue(
            Long clinicId,
            String ownerEmail
    ) {
        getOwnerClinic(clinicId, ownerEmail);

        LocalDate today = LocalDate.now();

        List<Token> tokens = tokenRepository
                .findByClinicIdAndTokenDateAndStatusOrderByTokenNumberAsc(
                        clinicId,
                        today,
                        TokenStatus.WAITING
                );

        return tokens.stream()
                .map(this::convertToResponse)
                .toList();
    }

    // View currently serving patient
    public OwnerQueueResponse getCurrentPatient(
            Long clinicId,
            String ownerEmail
    ) {
        getOwnerClinic(clinicId, ownerEmail);

        LocalDate today = LocalDate.now();

        Token token = tokenRepository
                .findByClinicIdAndTokenDateAndStatusOrderByTokenNumberAsc(
                        clinicId,
                        today,
                        TokenStatus.SERVING
                )
                .stream()
                .findFirst()
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "No patient is currently being served"
                        )
                );

        return convertToResponse(token);
    }

    // Call next patient
    @Transactional
    public OwnerQueueResponse callNextPatient(
            Long clinicId,
            String ownerEmail
    ) {
        getOwnerClinic(clinicId, ownerEmail);

        LocalDate today = LocalDate.now();

        boolean servingExists = !tokenRepository
                .findByClinicIdAndTokenDateAndStatusOrderByTokenNumberAsc(
                        clinicId,
                        today,
                        TokenStatus.SERVING
                )
                .isEmpty();

        if (servingExists) {
            throw new ConflictException(
                    "A patient is already being served"
            );
        }

        Token token = tokenRepository
                .findByClinicIdAndTokenDateAndStatusOrderByTokenNumberAsc(
                        clinicId,
                        today,
                        TokenStatus.WAITING
                )
                .stream()
                .findFirst()
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "No waiting patients"
                        )
                );

        // Mark patient as serving and record start time
        token.setStatus(TokenStatus.SERVING);
        token.setStartedAt(LocalDateTime.now());

        tokenRepository.save(token);

        return convertToResponse(token);
    }

    // Complete current patient
    @Transactional
    public OwnerQueueResponse completePatient(
            Long clinicId,
            String ownerEmail
    ) {
        getOwnerClinic(clinicId, ownerEmail);

        LocalDate today = LocalDate.now();

        Token token = tokenRepository
                .findByClinicIdAndTokenDateAndStatusOrderByTokenNumberAsc(
                        clinicId,
                        today,
                        TokenStatus.SERVING
                )
                .stream()
                .findFirst()
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "No patient is currently being served"
                        )
                );

        // Mark consultation completed and record completion time
        token.setStatus(TokenStatus.COMPLETED);
        token.setCompletedAt(LocalDateTime.now());

        tokenRepository.save(token);

        return convertToResponse(token);
    }

    // Convert Token entity to OwnerQueueResponse DTO
    private OwnerQueueResponse convertToResponse(Token token) {
        return new OwnerQueueResponse(
                token.getId(),
                token.getTokenNumber(),
                token.getPatient().getId(),
                token.getPatient().getName(),
                token.getPatient().getPhone(),
                token.getStatus(),
                token.getBookedAt()
        );
    }
}
