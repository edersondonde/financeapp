package com.financeapp.transfer;

import com.financeapp.user.User;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/transfers")
@RequiredArgsConstructor
public class TransferController {

    private final TransferService transferService;
    private final TransferMapper transferMapper;

    @GetMapping
    public ResponseEntity<List<TransferResponse>> findAll(@AuthenticationPrincipal User user) {
        return ResponseEntity.ok(transferService.findAll(user, transferMapper));
    }

    @GetMapping("/{id}")
    public ResponseEntity<TransferResponse> findById(@PathVariable UUID id,
                                                     @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(transferService.findById(id, user, transferMapper));
    }

    @PostMapping
    public ResponseEntity<TransferResponse> create(@RequestBody @Valid TransferRequest request,
                                                   @AuthenticationPrincipal User user) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(transferService.create(request, user, transferMapper));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id,
                                       @AuthenticationPrincipal User user) {
        transferService.delete(id, user);
        return ResponseEntity.noContent().build();
    }
}