package queueless_backend.dto;

import queueless_backend.entity.TokenStatus;

import java.time.LocalDateTime;

public class TokenResponse {

    private Long tokenId;
    private Integer tokenNumber;
    private Long clinicId;
    private String clinicName;
    private String patientName;
    private TokenStatus status;
    private int peopleAhead;
    private LocalDateTime bookedAt;

    public TokenResponse() {
    }

    public TokenResponse(
            Long tokenId,
            Integer tokenNumber,
            Long clinicId,
            String clinicName,
            String patientName,
            TokenStatus status,
            int peopleAhead,
            LocalDateTime bookedAt
    ) {
        this.tokenId = tokenId;
        this.tokenNumber = tokenNumber;
        this.clinicId = clinicId;
        this.clinicName = clinicName;
        this.patientName = patientName;
        this.status = status;
        this.peopleAhead = peopleAhead;
        this.bookedAt = bookedAt;
    }

    public Long getTokenId() {
        return tokenId;
    }

    public Integer getTokenNumber() {
        return tokenNumber;
    }

    public Long getClinicId() {
        return clinicId;
    }

    public String getClinicName() {
        return clinicName;
    }

    public String getPatientName() {
        return patientName;
    }

    public TokenStatus getStatus() {
        return status;
    }

    public int getPeopleAhead() {
        return peopleAhead;
    }

    public LocalDateTime getBookedAt() {
        return bookedAt;
    }
}