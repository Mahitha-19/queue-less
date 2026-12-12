package queueless_backend.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import queueless_backend.dto.PatientQueueResponse;
import queueless_backend.service.PatientQueueService;

@RestController
@RequestMapping("/api/patients/queue")
public class PatientQueueController {

    private final PatientQueueService patientQueueService;

    public PatientQueueController(
            PatientQueueService patientQueueService
    ) {
        this.patientQueueService = patientQueueService;
    }

    @GetMapping("/my")
    public ResponseEntity<PatientQueueResponse> getMyQueue(
            Authentication authentication
    ) {

        String phone = authentication.getName();

        return ResponseEntity.ok(
                patientQueueService.getMyQueue(phone)
        );
    }
}