package queueless_backend.controller;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import queueless_backend.dto.RegistrationRequest;
import queueless_backend.service.RegistrationService;

@RestController
@RequestMapping("/api")
public class RegistrationController {

    private final RegistrationService registrationService;

    public RegistrationController(
            RegistrationService registrationService
    ) {
        this.registrationService = registrationService;
    }

    @PostMapping("/register")
    public String registerClinic(
            @Valid @RequestBody RegistrationRequest request
    ) {
        return registrationService.registerClinic(request);
    }
}