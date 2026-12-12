package queueless_backend.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import queueless_backend.dto.OwnerQueueResponse;
import queueless_backend.service.OwnerQueueService;

import java.util.List;

@RestController
@RequestMapping("/api/owner/queue")
public class OwnerQueueController {

    private final OwnerQueueService ownerQueueService;

    public OwnerQueueController(
            OwnerQueueService ownerQueueService
    ) {
        this.ownerQueueService = ownerQueueService;
    }

    // =========================================================
    // VIEW WAITING QUEUE
    // =========================================================

    @GetMapping("/{clinicId}")
    public ResponseEntity<List<OwnerQueueResponse>> getQueue(
            @PathVariable Long clinicId,
            Authentication authentication
    ) {

        String ownerEmail =
                authentication.getName();

        return ResponseEntity.ok(
                ownerQueueService.getWaitingQueue(
                        clinicId,
                        ownerEmail
                )
        );
    }

    // =========================================================
    // VIEW CURRENTLY SERVING PATIENT
    // =========================================================

    @GetMapping("/{clinicId}/current")
    public ResponseEntity<OwnerQueueResponse> getCurrentPatient(
            @PathVariable Long clinicId,
            Authentication authentication
    ) {

        String ownerEmail =
                authentication.getName();

        return ResponseEntity.ok(
                ownerQueueService.getCurrentPatient(
                        clinicId,
                        ownerEmail
                )
        );
    }

    // =========================================================
    // CALL NEXT PATIENT
    // =========================================================

    @PutMapping("/{clinicId}/next")
    public ResponseEntity<OwnerQueueResponse> callNextPatient(
            @PathVariable Long clinicId,
            Authentication authentication
    ) {

        String ownerEmail =
                authentication.getName();

        return ResponseEntity.ok(
                ownerQueueService.callNextPatient(
                        clinicId,
                        ownerEmail
                )
        );
    }

    // =========================================================
    // COMPLETE CURRENT PATIENT
    // =========================================================

    @PutMapping("/{clinicId}/complete")
    public ResponseEntity<OwnerQueueResponse> completePatient(
            @PathVariable Long clinicId,
            Authentication authentication
    ) {

        String ownerEmail =
                authentication.getName();

        return ResponseEntity.ok(
                ownerQueueService.completePatient(
                        clinicId,
                        ownerEmail
                )
        );
    }
}