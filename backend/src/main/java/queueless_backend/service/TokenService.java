

package queueless_backend.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import queueless_backend.dto.TokenResponse;
import queueless_backend.entity.Clinic;
import queueless_backend.entity.Patient;
import queueless_backend.entity.Token;
import queueless_backend.entity.TokenStatus;
import queueless_backend.exception.ConflictException;
import queueless_backend.exception.ResourceNotFoundException;
import queueless_backend.repository.ClinicRepository;
import queueless_backend.repository.PatientRepository;
import queueless_backend.repository.TokenRepositoryyy;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class TokenService {

    private final TokenRepositoryyy tokenRepository;
    private final PatientRepository patientRepository;
    private final ClinicRepository clinicRepository;

    public TokenService(
            TokenRepositoryyy tokenRepository,
            PatientRepository patientRepository,
            ClinicRepository clinicRepository
    ) {
        this.tokenRepository = tokenRepository;
        this.patientRepository = patientRepository;
        this.clinicRepository = clinicRepository;
    }

    // Book a new token
    @Transactional
    public TokenResponse bookToken(String phone, Long clinicId) {

        // 1. Find patient
        Patient patient = patientRepository
                .findByPhone(phone)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Patient not found")
                );

        // 2. Lock the clinic row before generating a token number.
        // Concurrent bookings for this clinic must wait for this transaction.
        Clinic clinic = clinicRepository
                .findByIdForUpdate(clinicId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Clinic not found")
                );

        // 3. Check whether patient already has an active token
        boolean alreadyHasToken =
                tokenRepository.existsByPatientIdAndClinicIdAndStatusIn(
                        patient.getId(),
                        clinicId,
                        List.of(
                                TokenStatus.WAITING,
                                TokenStatus.SERVING
                        )
                );

        if (alreadyHasToken) {
            throw new ConflictException(
                    "You already have an active token for this clinic"
            );
        }

        // 4. Get the latest token number for today
        LocalDate today = LocalDate.now();

        List<Token> lastTokens =
                tokenRepository.findLastTokenForUpdate(
                        clinicId,
                        today
                );

        int lastTokenNumber = lastTokens
                .stream()
                .findFirst()
                .map(Token::getTokenNumber)
                .orElse(0);

        // 5. Generate the next token number
        int nextTokenNumber = lastTokenNumber + 1;

        // 6. Create the token
        Token token = new Token();

        token.setTokenNumber(nextTokenNumber);
        token.setTokenDate(today);
        token.setPatient(patient);
        token.setClinic(clinic);
        token.setBookedAt(LocalDateTime.now());
        token.setStatus(TokenStatus.WAITING);

        // 7. Save the token
        Token savedToken = tokenRepository.saveAndFlush(token);

        // 8. Calculate people ahead
        int peopleAhead = calculatePeopleAhead(savedToken);

        // 9. Return the response
        return createResponse(savedToken, peopleAhead);
    }

    // Get all tokens belonging to the patient
    public List<TokenResponse> getMyTokens(String phone) {

        Patient patient = patientRepository
                .findByPhone(phone)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Patient not found")
                );

        List<Token> tokens =
                tokenRepository.findByPatientIdOrderByBookedAtDesc(
                        patient.getId()
                );

        return tokens.stream()
                .map(token ->
                        createResponse(
                                token,
                                calculatePeopleAhead(token)
                        )
                )
                .toList();
    }

    // Get one token belonging to the patient
    public TokenResponse getMyToken(String phone, Long tokenId) {

        Patient patient = patientRepository
                .findByPhone(phone)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Patient not found")
                );

        Token token = tokenRepository
                .findByIdAndPatientId(tokenId, patient.getId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Token not found")
                );

        return createResponse(
                token,
                calculatePeopleAhead(token)
        );
    }

    // Cancel a waiting token
    @Transactional
    public void cancelToken(String phone, Long tokenId) {

        Patient patient = patientRepository
                .findByPhone(phone)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Patient not found")
                );

        Token token = tokenRepository
                .findByIdAndPatientId(tokenId, patient.getId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Token not found")
                );

        if (token.getStatus() != TokenStatus.WAITING) {
            throw new ConflictException(
                    "Only waiting tokens can be cancelled"
            );
        }

        token.setStatus(TokenStatus.CANCELLED);

        tokenRepository.save(token);
    }

    // Calculate how many waiting patients are ahead of this token
    private int calculatePeopleAhead(Token token) {

        if (token.getStatus() != TokenStatus.WAITING) {
            return 0;
        }

        List<Token> waitingTokens =
                tokenRepository
                        .findByClinicIdAndTokenDateAndStatusOrderByTokenNumberAsc(
                                token.getClinic().getId(),
                                token.getTokenDate(),
                                TokenStatus.WAITING
                        );

        int count = 0;

        for (Token waitingToken : waitingTokens) {
            if (waitingToken.getTokenNumber() < token.getTokenNumber()) {
                count++;
            }
        }

        return count;
    }

    // Convert Token entity into TokenResponse DTO
    private TokenResponse createResponse(
            Token token,
            int peopleAhead
    ) {
        return new TokenResponse(
                token.getId(),
                token.getTokenNumber(),
                token.getClinic().getId(),
                token.getClinic().getClinicName(),
                token.getPatient().getName(),
                token.getStatus(),
                peopleAhead,
                token.getBookedAt()
        );
    }
}
