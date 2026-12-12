package queueless_backend.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import queueless_backend.dto.TokenBookingRequest;
import queueless_backend.dto.TokenResponse;
import queueless_backend.service.TokenService;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/tokens")
public class TokenController {

    private final TokenService tokenService;

    public TokenController(TokenService tokenService) {
        this.tokenService = tokenService;
    }

    @PostMapping("/book")
    public ResponseEntity<TokenResponse> bookToken(
            Authentication authentication,
            @Valid @RequestBody TokenBookingRequest request
    ) {

        String phone = authentication.getName();

        TokenResponse response =
                tokenService.bookToken(
                        phone,
                        request.getClinicId()
                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @GetMapping("/my")
    public ResponseEntity<List<TokenResponse>> getMyTokens(
            Authentication authentication
    ) {

        String phone = authentication.getName();

        return ResponseEntity.ok(
                tokenService.getMyTokens(phone)
        );
    }

    @GetMapping("/{tokenId}")
    public ResponseEntity<TokenResponse> getToken(
            Authentication authentication,
            @PathVariable Long tokenId
    ) {

        String phone = authentication.getName();

        return ResponseEntity.ok(
                tokenService.getMyToken(
                        phone,
                        tokenId
                )
        );
    }

    @DeleteMapping("/{tokenId}")
    public ResponseEntity<Map<String, String>> cancelToken(
            Authentication authentication,
            @PathVariable Long tokenId
    ) {

        String phone = authentication.getName();

        tokenService.cancelToken(
                phone,
                tokenId
        );

        return ResponseEntity.ok(
                Map.of(
                        "message",
                        "Token cancelled successfully"
                )
        );
    }
}