package queueless_backend.dto;

import jakarta.validation.constraints.NotNull;

public class TokenBookingRequest {

    @NotNull(message = "Clinic ID is required")
    private Long clinicId;

    public TokenBookingRequest() {
    }

    public Long getClinicId() {
        return clinicId;
    }

    public void setClinicId(Long clinicId) {
        this.clinicId = clinicId;
    }
}