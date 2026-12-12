package queueless_backend.dto;

import queueless_backend.entity.TokenStatus;

import java.time.LocalDateTime;

public class OwnerQueueResponse {

    private Long tokenId;
    private Integer tokenNumber;

    private Long patientId;
    private String patientName;
    private String patientPhone;

    private TokenStatus status;
    private LocalDateTime bookedAt;

    public OwnerQueueResponse() {
    }

    public OwnerQueueResponse(
            Long tokenId,
            Integer tokenNumber,
            Long patientId,
            String patientName,
            String patientPhone,
            TokenStatus status,
            LocalDateTime bookedAt
    ) {
        this.tokenId = tokenId;
        this.tokenNumber = tokenNumber;
        this.patientId = patientId;
        this.patientName = patientName;
        this.patientPhone = patientPhone;
        this.status = status;
        this.bookedAt = bookedAt;
    }

    public Long getTokenId() {
        return tokenId;
    }

    public Integer getTokenNumber() {
        return tokenNumber;
    }

    public Long getPatientId() {
        return patientId;
    }

    public String getPatientName() {
        return patientName;
    }

    public String getPatientPhone() {
        return patientPhone;
    }

    public TokenStatus getStatus() {
        return status;
    }

    public LocalDateTime getBookedAt() {
        return bookedAt;
    }
}