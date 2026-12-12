package queueless_backend.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalTime;

public class RegistrationRequest {

    // ==========================================
    // OWNER DETAILS
    // ==========================================

    @NotBlank(message = "Owner name is required")
    @Size(
            min = 2,
            max = 50,
            message = "Owner name must be between 2 and 50 characters"
    )
    private String ownerName;

    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email address")
    private String email;

    @NotBlank(message = "Phone number is required")
    @Pattern(
            regexp = "^[6-9][0-9]{9}$",
            message = "Invalid Indian phone number"
    )
    private String phoneNumber;

    @NotBlank(message = "Password is required")
    @Size(
            min = 8,
            max = 72,
            message = "Password must be between 8 and 72 characters"
    )
    private String password;


    // ==========================================
    // CLINIC DETAILS
    // ==========================================

    @NotBlank(message = "Clinic name is required")
    @Size(
            min = 2,
            max = 100,
            message = "Clinic name must be between 2 and 100 characters"
    )
    private String clinicName;

    @NotBlank(message = "Address is required")
    @Size(
            min = 5,
            max = 255,
            message = "Address must be between 5 and 255 characters"
    )
    private String address;

    @NotNull(message = "Opening time is required")
    private LocalTime openingTime;

    @NotNull(message = "Closing time is required")
    private LocalTime closingTime;


    // ==========================================
    // CONSTRUCTOR
    // ==========================================

    public RegistrationRequest() {
    }


    // ==========================================
    // GETTERS
    // ==========================================

    public String getOwnerName() {
        return ownerName;
    }

    public String getEmail() {
        return email;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public String getPassword() {
        return password;
    }

    public String getClinicName() {
        return clinicName;
    }

    public String getAddress() {
        return address;
    }

    public LocalTime getOpeningTime() {
        return openingTime;
    }

    public LocalTime getClosingTime() {
        return closingTime;
    }


    // ==========================================
    // SETTERS
    // ==========================================

    public void setOwnerName(String ownerName) {
        this.ownerName = ownerName;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public void setClinicName(String clinicName) {
        this.clinicName = clinicName;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public void setOpeningTime(LocalTime openingTime) {
        this.openingTime = openingTime;
    }

    public void setClosingTime(LocalTime closingTime) {
        this.closingTime = closingTime;
    }
}