
package queueless_backend.service;

import org.springframework.stereotype.Service;

import queueless_backend.dto.PatientQueueResponse;
import queueless_backend.entity.Patient;
import queueless_backend.entity.Token;
import queueless_backend.entity.TokenStatus;
import queueless_backend.repository.PatientRepository;
import queueless_backend.repository.TokenRepositoryyy;
import queueless_backend.exception.ResourceNotFoundException;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class PatientQueueService {

    private final TokenRepositoryyy tokenRepository;
    private final PatientRepository patientRepository;

    // Default consultation time when no completed consultations exist
    private static final int DEFAULT_SERVING_TIME = 10;

    public PatientQueueService(
            TokenRepositoryyy tokenRepository,
            PatientRepository patientRepository
    ) {
        this.tokenRepository = tokenRepository;
        this.patientRepository = patientRepository;
    }

    public PatientQueueResponse getMyQueue(String phone) {

        Patient patient = patientRepository
                .findByPhone(phone)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Patient not found")
                );

        Token token = tokenRepository
                .findByPatientIdOrderByIdDesc(patient.getId())
                .stream()
                .findFirst()
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "No token found for this patient"
                        )
                );

        int peopleAhead = 0;
        int estimatedWaitMinutes = 0;

        // Calculate waiting patients ahead
        if (token.getStatus() == TokenStatus.WAITING) {

            List<Token> waitingTokens = tokenRepository
                    .findByClinicIdAndTokenDateAndStatusOrderByTokenNumberAsc(
                            token.getClinic().getId(),
                            token.getTokenDate(),
                            TokenStatus.WAITING
                    );

            for (Token waitingToken : waitingTokens) {

                if (waitingToken.getTokenNumber()
                        < token.getTokenNumber()) {

                    peopleAhead++;
                }
            }
        }

        // Get completed consultations for this clinic today
        List<Token> completedTokens = tokenRepository
                .findByClinicIdAndTokenDateAndStatusAndStartedAtIsNotNullAndCompletedAtIsNotNull(
                        token.getClinic().getId(),
                        token.getTokenDate(),
                        TokenStatus.COMPLETED
                );

        // Calculate average consultation duration in seconds
        double averageServingSeconds = completedTokens.stream()
                .mapToLong(completedToken ->
                        Duration.between(
                                completedToken.getStartedAt(),
                                completedToken.getCompletedAt()
                        ).getSeconds()
                )
                .average()
                .orElse(DEFAULT_SERVING_TIME * 60.0);

        // Average consultation time in minutes, rounded up
        int averageServingMinutes =
                (int) Math.ceil(averageServingSeconds / 60.0);

        // Calculate remaining time of currently serving patient
        int remainingCurrentMinutes = 0;

        if (token.getStatus() == TokenStatus.WAITING) {

            List<Token> servingTokens = tokenRepository
                    .findByClinicIdAndTokenDateAndStatusOrderByTokenNumberAsc(
                            token.getClinic().getId(),
                            token.getTokenDate(),
                            TokenStatus.SERVING
                    );

            Token currentPatient = servingTokens
                    .stream()
                    .findFirst()
                    .orElse(null);

            if (currentPatient != null
                    && currentPatient.getStartedAt() != null) {

                long elapsedSeconds = Duration.between(
                        currentPatient.getStartedAt(),
                        LocalDateTime.now()
                ).getSeconds();

                double remainingSeconds = Math.max(
                        0,
                        averageServingSeconds - elapsedSeconds
                );

                remainingCurrentMinutes =
                        (int) Math.ceil(remainingSeconds / 60.0);
            }

            // Final waiting time calculation
            estimatedWaitMinutes =
                    remainingCurrentMinutes
                            + (peopleAhead * averageServingMinutes);
        }

        return new PatientQueueResponse(
                token.getId(),
                token.getTokenNumber(),
                token.getClinic().getId(),
                token.getClinic().getClinicName(),
                token.getPatient().getName(),
                token.getStatus(),
                peopleAhead,
                estimatedWaitMinutes,
                token.getBookedAt()
        );
    }
}
