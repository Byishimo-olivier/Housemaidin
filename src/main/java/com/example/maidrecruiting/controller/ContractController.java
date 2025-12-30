package com.example.maidrecruiting.controller;

import com.example.maidrecruiting.domain.Contract;
import com.example.maidrecruiting.dto.CreateContractRequest;
import com.example.maidrecruiting.security.SecurityUtils;
import com.example.maidrecruiting.service.ContractService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/contracts")
public class ContractController {

    private final ContractService contractService;

    public ContractController(ContractService contractService) {
        this.contractService = contractService;
    }

    @PostMapping
    @PreAuthorize("hasRole('EMPLOYER')")
    public ResponseEntity<Contract> createContract(@Valid @RequestBody CreateContractRequest req) {
        String email = SecurityUtils.getCurrentUserEmail();
        Contract c = contractService.createContract(req, email);
        return ResponseEntity.ok(c);
    }

    @GetMapping("/me")
    @PreAuthorize("hasRole('EMPLOYER')")
    public ResponseEntity<List<Contract>> myContracts() {
        String email = SecurityUtils.getCurrentUserEmail();
        return ResponseEntity.ok(contractService.listByEmployer(email));
    }

    @PostMapping("/{id}/terminate")
    @PreAuthorize("hasRole('EMPLOYER')")
    public ResponseEntity<Contract> terminate(@PathVariable Integer id) {
        String email = SecurityUtils.getCurrentUserEmail();
        return ResponseEntity.ok(contractService.terminateContract(id, email));
    }

    @GetMapping("/{id}/download")
    @PreAuthorize("hasRole('EMPLOYER') or hasRole('MAID')")
    public ResponseEntity<byte[]> download(@PathVariable Integer id) {
        byte[] data = contractService.renderContractAttachment(id);
        return ResponseEntity.ok()
                .header("Content-Disposition", "attachment; filename=contract-" + id + ".txt")
                .contentLength(data.length)
                .contentType(org.springframework.http.MediaType.APPLICATION_OCTET_STREAM)
                .body(data);
    }
}
