package queueless_backend.dto;

import queueless_backend.entity.TokenStatus;

import java.time.LocalDateTime;

public class PatientQueueResponse {

    private Long tokenId;
    private Integer tokenNumber;

    private Long clinicId;
    private String clinicName;

    private String patientName;

    private TokenStatus status;

    private int peopleAhead;

    private int estimatedWaitMinutes;

    private LocalDateTime bookedAt;

    public PatientQueueResponse() {
    }

    public PatientQueueResponse(
            Long tokenId,
            Integer tokenNumber,
            Long clinicId,
            String clinicName,
            String patientName,
            TokenStatus status,
            int peopleAhead,
            int estimatedWaitMinutes,
            LocalDateTime bookedAt
    ) {
        this.tokenId = tokenId;
        this.tokenNumber = tokenNumber;
        this.clinicId = clinicId;
        this.clinicName = clinicName;
        this.patientName = patientName;
        this.status = status;
        this.peopleAhead = peopleAhead;
        this.estimatedWaitMinutes = estimatedWaitMinutes;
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

    public int getEstimatedWaitMinutes() {
        return estimatedWaitMinutes;
    }

    public LocalDateTime getBookedAt() {
        return bookedAt;
    }
}