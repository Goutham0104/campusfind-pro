package com.campusfind.service;

import com.campusfind.dto.ClaimDto;
import com.campusfind.entity.*;
import com.campusfind.repository.ClaimRepository;
import com.campusfind.repository.ItemRepository;
import com.campusfind.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ClaimService {

    private final ClaimRepository claimRepository;
    private final ItemRepository itemRepository;
    private final UserRepository userRepository;
    private final StorageProvider fileStorageService;
    private final NotificationService notificationService;

    public ClaimService(ClaimRepository claimRepository, ItemRepository itemRepository, UserRepository userRepository, StorageProvider fileStorageService, NotificationService notificationService) {
        this.claimRepository = claimRepository;
        this.itemRepository = itemRepository;
        this.userRepository = userRepository;
        this.fileStorageService = fileStorageService;
        this.notificationService = notificationService;
    }

    @Transactional
    public ClaimDto.Response createClaim(ClaimDto.CreateRequest request, MultipartFile evidenceImage, String username) {
        User claimant = userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        Item item = itemRepository.findByIdWithLock(request.getItemId())
                .orElseThrow(() -> new IllegalArgumentException("Item not found"));

        if (item.getStatus() == ItemStatus.RECOVERED || item.getStatus() == ItemStatus.CLOSED) {
            throw new IllegalStateException("Cannot claim an item that is already recovered or closed.");
        }

        if (item.getType() == ItemType.FOUND && !"IN_STORAGE".equals(item.getCustodyStatus())) {
            throw new IllegalStateException("This item has been reported found but has not yet been physically turned in and received by Campus Administration into secure storage. Claims will open once physical intake is completed.");
        }

        if (item.getReporter().getId().equals(claimant.getId())) {
            throw new IllegalArgumentException("You cannot submit a claim on an item you reported yourself.");
        }

        if (claimRepository.existsByItemIdAndClaimantIdAndStatus(item.getId(), claimant.getId(), ClaimStatus.PENDING)
                || claimRepository.existsByItemIdAndClaimantIdAndStatus(item.getId(), claimant.getId(), ClaimStatus.APPROVED)) {
            throw new IllegalStateException("You already have an active claim for this item.");
        }

        String evidenceImageUrl = null;
        if (evidenceImage != null && !evidenceImage.isEmpty()) {
            evidenceImageUrl = fileStorageService.storeFile(evidenceImage, true);
        }

        String studentIdNum = (request.getStudentIdNumber() != null && !request.getStudentIdNumber().isBlank())
                ? request.getStudentIdNumber().trim()
                : claimant.getStudentId();

        // Check if there are other pending or approved claims for this item
        List<Claim> existingClaims = claimRepository.findByItemIdOrderByCreatedAtDesc(item.getId());
        boolean hasCompetingClaims = existingClaims.stream()
                .anyMatch(c -> c.getStatus() == ClaimStatus.PENDING || c.getStatus() == ClaimStatus.APPROVED);

        Claim claim = Claim.builder()
                .item(item)
                .claimant(claimant)
                .proofDescription(request.getProofDescription())
                .evidenceImageUrl(evidenceImageUrl)
                .status(ClaimStatus.PENDING)
                .studentIdNumber(studentIdNum)
                .verifiedIdentity(false)
                .isDisputed(hasCompetingClaims)
                .disputeNotes(hasCompetingClaims ? "Competing claim detected: Multiple parties claim ownership for this item. Detailed administrative verification and physical ID match required." : null)
                .build();

        Claim savedClaim = claimRepository.save(claim);

        // Mark existing competing claims as disputed as well
        if (hasCompetingClaims) {
            for (Claim existing : existingClaims) {
                if (existing.getStatus() == ClaimStatus.PENDING || existing.getStatus() == ClaimStatus.APPROVED) {
                    existing.setIsDisputed(true);
                    existing.setDisputeNotes("Competing claim detected: Multiple parties claim ownership for this item. Detailed administrative verification and physical ID match required.");
                    claimRepository.save(existing);
                }
            }
        }

        if (item.getStatus() == ItemStatus.OPEN) {
            item.setStatus(ItemStatus.CLAIM_PENDING);
            itemRepository.save(item);
        }

        notificationService.createNotification(
                item.getReporter(),
                "New Claim Submitted for '" + item.getTitle() + "'",
                claimant.getFullName() + " submitted a claim with ownership proof for your reported item." + (hasCompetingClaims ? " [DISPUTE ALERT: Multiple claims filed]" : ""),
                "CLAIM_STATUS",
                item.getId(),
                savedClaim.getId()
        );

        return mapToDto(savedClaim);
    }

    public List<ClaimDto.Response> getMyClaims(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        return claimRepository.findByClaimantIdOrderByCreatedAtDesc(user.getId())
                .stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    public List<ClaimDto.Response> getClaimsForItem(Long itemId, String username, boolean isAdmin) {
        Item item = itemRepository.findById(itemId)
                .orElseThrow(() -> new IllegalArgumentException("Item not found"));

        if (!isAdmin && !item.getReporter().getUsername().equals(username)) {
            throw new SecurityException("Unauthorized to view claims for this item");
        }

        return claimRepository.findByItemIdOrderByCreatedAtDesc(itemId)
                .stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    public List<ClaimDto.Response> getAllClaims() {
        return claimRepository.findAll()
                .stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public ClaimDto.Response reviewClaim(Long claimId, ClaimDto.ReviewRequest request, String reviewerUsername, boolean isAdmin) {
        if (!isAdmin) {
            throw new SecurityException("Only campus administrators can verify, approve, or reject ownership claims.");
        }

        Claim claim = claimRepository.findById(claimId)
                .orElseThrow(() -> new IllegalArgumentException("Claim not found"));

        User reviewer = userRepository.findByUsername(reviewerUsername)
                .orElseThrow(() -> new IllegalArgumentException("Reviewer user not found"));

        Item item = itemRepository.findByIdWithLock(claim.getItem().getId())
                .orElseThrow(() -> new IllegalArgumentException("Item not found"));

        if (claim.getStatus() != ClaimStatus.PENDING) {
            throw new IllegalStateException("Claim has already been resolved as " + claim.getStatus());
        }

        // Require verification notes for all reviews
        if (request.getReviewNotes() == null || request.getReviewNotes().trim().isEmpty()) {
            throw new IllegalArgumentException("Verification notes are required. Please provide official verification details.");
        }

        if (request.getStatus() == ClaimStatus.APPROVED) {
            if (item.getStatus() == ItemStatus.RECOVERED || item.getStatus() == ItemStatus.CLOSED) {
                throw new IllegalStateException("Cannot approve a claim for an item that is already recovered or closed.");
            }
            if (claimRepository.existsByItemIdAndStatus(item.getId(), ClaimStatus.APPROVED)) {
                throw new IllegalStateException("Another claim for this item has already been approved.");
            }
            // Require admin to verify ownership evidence before approving a claim
            String proof = claim.getProofDescription();
            String evidenceUrl = claim.getEvidenceImageUrl();
            boolean hasSubstantialNarrative = proof != null && proof.trim().length() >= 10;
            boolean hasEvidenceDoc = evidenceUrl != null && !evidenceUrl.trim().isEmpty();

            // If evidence is insufficient, prevent approval and keep claim PENDING
            if (!hasSubstantialNarrative && !hasEvidenceDoc) {
                throw new IllegalStateException("Ownership evidence is insufficient for approval. Claims must remain PENDING until valid ownership proof or evidence documents are provided.");
            }
        }

        claim.setStatus(request.getStatus());
        claim.setReviewNotes(request.getReviewNotes().trim());
        claim.setReviewedBy(reviewer);
        claim.setReviewedAt(LocalDateTime.now());

        if (request.getStatus() == ClaimStatus.APPROVED) {
            // Approval must NOT mark items recovered. It leaves the item in CLAIM_PENDING or keeps it awaiting physical handover.
            if (item.getStatus() == ItemStatus.OPEN) {
                item.setStatus(ItemStatus.CLAIM_PENDING);
                itemRepository.save(item);
            }

            // Reject any competing claims for this item
            List<Claim> otherClaims = claimRepository.findByItemIdOrderByCreatedAtDesc(item.getId());
            for (Claim other : otherClaims) {
                if (!other.getId().equals(claim.getId()) && other.getStatus() == ClaimStatus.PENDING) {
                    other.setStatus(ClaimStatus.REJECTED);
                    other.setReviewNotes("Ownership verified for another claimant.");
                    other.setReviewedBy(reviewer);
                    other.setReviewedAt(LocalDateTime.now());
                    claimRepository.save(other);

                    notificationService.createNotification(
                            other.getClaimant(),
                            "Claim Closed for '" + item.getTitle() + "'",
                            "Your claim was closed because ownership was verified for another party.",
                            "CLAIM_STATUS",
                            item.getId(),
                            other.getId()
                    );
                }
            }

            notificationService.createNotification(
                    claim.getClaimant(),
                    "Claim Approved! Awaiting Handover ('" + item.getTitle() + "')",
                    "Your claim for '" + item.getTitle() + "' was verified and approved by administration. Please visit Campus Security with your university ID for physical handover. Notes: " + (request.getReviewNotes() != null ? request.getReviewNotes() : "Approved"),
                    "CLAIM_STATUS",
                    item.getId(),
                    claim.getId()
            );
        } else if (request.getStatus() == ClaimStatus.REJECTED) {
            List<Claim> allClaims = claimRepository.findByItemIdOrderByCreatedAtDesc(item.getId());
            boolean hasOtherPending = allClaims.stream()
                    .anyMatch(c -> !c.getId().equals(claim.getId()) && c.getStatus() == ClaimStatus.PENDING);
            boolean hasApproved = allClaims.stream()
                    .anyMatch(c -> !c.getId().equals(claim.getId()) && c.getStatus() == ClaimStatus.APPROVED);

            if (!hasOtherPending && !hasApproved && item.getStatus() == ItemStatus.CLAIM_PENDING) {
                item.setStatus(ItemStatus.OPEN);
                itemRepository.save(item);
            }

            notificationService.createNotification(
                    claim.getClaimant(),
                    "Claim Rejected for '" + item.getTitle() + "'",
                    "Your claim for '" + item.getTitle() + "' was reviewed and rejected. Notes: " + (request.getReviewNotes() != null ? request.getReviewNotes() : "Insufficient proof"),
                    "CLAIM_STATUS",
                    item.getId(),
                    claim.getId()
            );
        }

        return mapToDto(claimRepository.save(claim));
    }

    public org.springframework.core.io.Resource getClaimEvidence(Long claimId, String username, boolean isAdmin) {
        Claim claim = claimRepository.findById(claimId)
                .orElseThrow(() -> new IllegalArgumentException("Claim not found"));

        if (!isAdmin && !claim.getClaimant().getUsername().equals(username)) {
            throw new SecurityException("Unauthorized to access this claim's evidence.");
        }

        if (claim.getEvidenceImageUrl() == null || claim.getEvidenceImageUrl().isBlank()) {
            throw new IllegalArgumentException("No evidence file attached to this claim.");
        }

        return fileStorageService.loadFileAsResource(claim.getEvidenceImageUrl());
    }

    @Transactional
    public ClaimDto.Response confirmHandover(Long claimId, ClaimDto.HandoverRequest handoverRequest, String adminUsername, boolean isAdmin) {
        if (!isAdmin) {
            throw new SecurityException("Only campus administrators can confirm physical handover and mark items recovered.");
        }

        Claim claim = claimRepository.findById(claimId)
                .orElseThrow(() -> new IllegalArgumentException("Claim not found"));

        if (claim.getStatus() != ClaimStatus.APPROVED) {
            throw new IllegalStateException("Only approved claims can proceed to physical handover.");
        }

        Item item = itemRepository.findByIdWithLock(claim.getItem().getId())
                .orElseThrow(() -> new IllegalArgumentException("Item not found"));
        if (item.getStatus() == ItemStatus.RECOVERED) {
            throw new IllegalStateException("Item has already been marked as recovered.");
        }

        User admin = userRepository.findByUsername(adminUsername)
                .orElseThrow(() -> new IllegalArgumentException("Admin user not found"));

        // Validate identity verification and collection acknowledgement
        boolean verifiedIdentity = (handoverRequest != null && Boolean.TRUE.equals(handoverRequest.getVerifiedIdentity()));
        if (!verifiedIdentity && !Boolean.TRUE.equals(claim.getVerifiedIdentity())) {
            throw new IllegalStateException("Student identity must be verified against university photo ID before handing over property.");
        }

        String acknowledgment = handoverRequest != null ? handoverRequest.getCollectionAcknowledgment() : null;
        if (acknowledgment == null || acknowledgment.trim().isEmpty()) {
            throw new IllegalStateException("Claimant collection acknowledgement is required prior to completing physical handover.");
        }

        String studentId = (handoverRequest != null && handoverRequest.getStudentIdNumber() != null && !handoverRequest.getStudentIdNumber().isBlank())
                ? handoverRequest.getStudentIdNumber().trim()
                : claim.getStudentIdNumber();

        claim.setVerifiedIdentity(true);
        if (studentId != null) {
            claim.setStudentIdNumber(studentId);
        }
        claim.setCollectionAcknowledgment(acknowledgment.trim());

        // Full custody audit trail update
        String handoverNotes = handoverRequest != null ? handoverRequest.getHandoverNotes() : null;
        String notes = (handoverNotes != null && !handoverNotes.isBlank())
                ? handoverNotes
                : "Physical handover completed to verified claimant " + claim.getClaimant().getFullName() + " (ID: " + (studentId != null ? studentId : "Verified") + ").";

        String timestamp = LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
        String custodyEntry = "[" + timestamp + " - " + admin.getFullName() + "] CUSTODY TRANSFERRED: Handed over to student "
                + claim.getClaimant().getFullName() + " (ID: " + (studentId != null ? studentId : "N/A") + "). Acknowledged: \"" + acknowledgment.trim() + "\". Notes: " + notes;

        item.setCustodyStatus("HANDED_OVER");
        item.setCustodyLog(item.getCustodyLog() != null ? item.getCustodyLog() + "\n" + custodyEntry : custodyEntry);

        // Only mark RECOVERED after admin confirms physical handover & identity verification
        item.setStatus(ItemStatus.RECOVERED);
        itemRepository.save(item);

        claim.setReviewNotes(claim.getReviewNotes() != null ? claim.getReviewNotes() + " | Handover: " + notes : "Handover: " + notes);
        Claim updatedClaim = claimRepository.save(claim);

        notificationService.createNotification(
                claim.getClaimant(),
                "Handover Confirmed! Item Recovered \uD83C\uDF89 ('" + item.getTitle() + "')",
                "Physical handover for '" + item.getTitle() + "' has been confirmed by administration. The report is now officially marked as Recovered.",
                "RECOVERY_UPDATE",
                item.getId(),
                claim.getId()
        );

        if (item.getReporter() != null && !item.getReporter().getId().equals(claim.getClaimant().getId())) {
            notificationService.createNotification(
                    item.getReporter(),
                    "Item Successfully Returned to Owner ('" + item.getTitle() + "')",
                    "Administration has confirmed the physical handover of '" + item.getTitle() + "' to its verified owner. Thank you for your honesty!",
                    "RECOVERY_UPDATE",
                    item.getId(),
                    claim.getId()
            );
        }

        return mapToDto(updatedClaim);
    }

    private ClaimDto.Response mapToDto(Claim c) {
        return ClaimDto.Response.builder()
                .id(c.getId())
                .itemId(c.getItem().getId())
                .itemTitle(c.getItem().getTitle())
                .itemCategory(c.getItem().getCategory())
                .claimantId(c.getClaimant().getId())
                .claimantName(c.getClaimant().getFullName())
                .claimantEmail(c.getClaimant().getEmail())
                .studentIdNumber(c.getStudentIdNumber())
                .verifiedIdentity(c.getVerifiedIdentity())
                .isDisputed(c.getIsDisputed())
                .disputeNotes(c.getDisputeNotes())
                .collectionAcknowledgment(c.getCollectionAcknowledgment())
                .proofDescription(c.getProofDescription())
                .evidenceImageUrl(c.getEvidenceImageUrl())
                .status(c.getStatus())
                .itemStatus(c.getItem() != null ? c.getItem().getStatus() : null)
                .reviewNotes(c.getReviewNotes())
                .reviewedByName(c.getReviewedBy() != null ? c.getReviewedBy().getFullName() : null)
                .reviewedAt(c.getReviewedAt())
                .createdAt(c.getCreatedAt())
                .build();
    }
}
