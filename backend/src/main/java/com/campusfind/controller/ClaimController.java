package com.campusfind.controller;

import com.campusfind.dto.ClaimDto;
import com.campusfind.service.ClaimService;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/claims")
public class ClaimController {

    private final ClaimService claimService;

    public ClaimController(ClaimService claimService) {
        this.claimService = claimService;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ClaimDto.Response> createClaim(
            @RequestParam("itemId") Long itemId,
            @RequestParam("proofDescription") String proofDescription,
            @RequestParam(value = "studentIdNumber", required = false) String studentIdNumber,
            @RequestPart(value = "evidenceImage", required = false) MultipartFile evidenceImage,
            Authentication authentication
    ) {
        ClaimDto.CreateRequest request = new ClaimDto.CreateRequest(itemId, proofDescription, studentIdNumber);
        ClaimDto.Response response = claimService.createClaim(request, evidenceImage, authentication.getName());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/my-claims")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<ClaimDto.Response>> getMyClaims(Authentication authentication) {
        return ResponseEntity.ok(claimService.getMyClaims(authentication.getName()));
    }

    @GetMapping("/item/{itemId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<ClaimDto.Response>> getClaimsForItem(@PathVariable Long itemId, Authentication authentication) {
        boolean isAdmin = authentication.getAuthorities().contains(new SimpleGrantedAuthority("ROLE_ADMIN"));
        return ResponseEntity.ok(claimService.getClaimsForItem(itemId, authentication.getName(), isAdmin));
    }

    @PutMapping("/{id}/review")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ClaimDto.Response> reviewClaim(
            @PathVariable Long id,
            @jakarta.validation.Valid @RequestBody ClaimDto.ReviewRequest request,
            Authentication authentication
    ) {
        boolean isAdmin = authentication.getAuthorities().contains(new SimpleGrantedAuthority("ROLE_ADMIN"));
        return ResponseEntity.ok(claimService.reviewClaim(id, request, authentication.getName(), isAdmin));
    }

    @PutMapping("/{id}/handover")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ClaimDto.Response> confirmHandover(
            @PathVariable Long id,
            @RequestBody(required = false) ClaimDto.HandoverRequest handoverRequest,
            Authentication authentication
    ) {
        boolean isAdmin = authentication.getAuthorities().contains(new SimpleGrantedAuthority("ROLE_ADMIN"));
        return ResponseEntity.ok(claimService.confirmHandover(id, handoverRequest, authentication.getName(), isAdmin));
    }

    @GetMapping("/{id}/evidence")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<org.springframework.core.io.Resource> getClaimEvidence(
            @PathVariable Long id,
            Authentication authentication
    ) {
        boolean isAdmin = authentication.getAuthorities().contains(new SimpleGrantedAuthority("ROLE_ADMIN"));
        org.springframework.core.io.Resource resource = claimService.getClaimEvidence(id, authentication.getName(), isAdmin);
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(resource);
    }
}
