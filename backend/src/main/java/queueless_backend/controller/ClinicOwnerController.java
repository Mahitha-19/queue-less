package queueless_backend.controller;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import queueless_backend.dto.ClinicOwnerLoginRequest;
import queueless_backend.service.ClinicOwnerService;

import java.util.Map;

@RestController
@RequestMapping("/api/owners")
public class ClinicOwnerController {

    private final ClinicOwnerService ownerService;

    public ClinicOwnerController(
            ClinicOwnerService ownerService
    ) {
        this.ownerService = ownerService;
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, String>> login(
            @Valid @RequestBody ClinicOwnerLoginRequest request
    ) {

        String token = ownerService.login(
                request.getEmail(),
                request.getPassword()
        );

        return ResponseEntity.ok(
                Map.of(
                        "message", "Login successful",
                        "token", token
                )
        );
    }
}