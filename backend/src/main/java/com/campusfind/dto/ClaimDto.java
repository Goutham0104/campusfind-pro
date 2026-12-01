package com.campusfind.dto;

import com.campusfind.entity.ClaimStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public class ClaimDto {

    public static class CreateRequest {
        @NotNull(message = "Item ID is required")
        private Long itemId;

        @NotBlank(message = "Proof description is required")
        private String proofDescription;

        private String studentIdNumber;

        public CreateRequest() {}
        public CreateRequest(Long itemId, String proofDescription) {
            this.itemId = itemId;
            this.proofDescription = proofDescription;
        }
        public CreateRequest(Long itemId, String proofDescription, String studentIdNumber) {
            this.itemId = itemId;
            this.proofDescription = proofDescription;
            this.studentIdNumber = studentIdNumber;
        }

        public Long getItemId() { return itemId; }
        public void setItemId(Long itemId) { this.itemId = itemId; }
        public String getProofDescription() { return proofDescription; }
        public void setProofDescription(String proofDescription) { this.proofDescription = proofDescription; }
        public String getStudentIdNumber() { return studentIdNumber; }
        public void setStudentIdNumber(String studentIdNumber) { this.studentIdNumber = studentIdNumber; }
    }

    public static class ReviewRequest {
        @NotNull(message = "Claim status is required (APPROVED or REJECTED)")
        private ClaimStatus status;

        @NotBlank(message = "Verification notes are required. Please provide official evidence verification details.")
        private String reviewNotes;

        public ReviewRequest() {}
        public ReviewRequest(ClaimStatus status, String reviewNotes) {
            this.status = status;
            this.reviewNotes = reviewNotes;
        }

        public ClaimStatus getStatus() { return status; }
        public void setStatus(ClaimStatus status) { this.status = status; }
        public String getReviewNotes() { return reviewNotes; }
        public void setReviewNotes(String reviewNotes) { this.reviewNotes = reviewNotes; }
    }

    public static class HandoverRequest {
        private String studentIdNumber;
        private Boolean verifiedIdentity;
        private String collectionAcknowledgment;
        private String handoverNotes;

        public HandoverRequest() {}
        public HandoverRequest(String studentIdNumber, Boolean verifiedIdentity, String collectionAcknowledgment, String handoverNotes) {
            this.studentIdNumber = studentIdNumber;
            this.verifiedIdentity = verifiedIdentity;
            this.collectionAcknowledgment = collectionAcknowledgment;
            this.handoverNotes = handoverNotes;
        }

        public String getStudentIdNumber() { return studentIdNumber; }
        public void setStudentIdNumber(String studentIdNumber) { this.studentIdNumber = studentIdNumber; }
        public Boolean getVerifiedIdentity() { return verifiedIdentity; }
        public void setVerifiedIdentity(Boolean verifiedIdentity) { this.verifiedIdentity = verifiedIdentity; }
        public String getCollectionAcknowledgment() { return collectionAcknowledgment; }
        public void setCollectionAcknowledgment(String collectionAcknowledgment) { this.collectionAcknowledgment = collectionAcknowledgment; }
        public String getHandoverNotes() { return handoverNotes; }
        public void setHandoverNotes(String handoverNotes) { this.handoverNotes = handoverNotes; }
    }

    public static class Response {
        private Long id;
        private Long itemId;
        private String itemTitle;
        private String itemCategory;
        private Long claimantId;
        private String claimantName;
        private String claimantEmail;
        private String studentIdNumber;
        private Boolean verifiedIdentity;
        private Boolean isDisputed;
        private String disputeNotes;
        private String collectionAcknowledgment;
        private String proofDescription;
        private String evidenceImageUrl;
        private ClaimStatus status;
        private com.campusfind.entity.ItemStatus itemStatus;
        private String reviewNotes;
        private String reviewedByName;
        private LocalDateTime reviewedAt;
        private LocalDateTime createdAt;

        public Response() {}

        public Response(Long id, Long itemId, String itemTitle, String itemCategory, Long claimantId, String claimantName, String claimantEmail, String studentIdNumber, Boolean verifiedIdentity, Boolean isDisputed, String disputeNotes, String collectionAcknowledgment, String proofDescription, String evidenceImageUrl, ClaimStatus status, com.campusfind.entity.ItemStatus itemStatus, String reviewNotes, String reviewedByName, LocalDateTime reviewedAt, LocalDateTime createdAt) {
            this.id = id;
            this.itemId = itemId;
            this.itemTitle = itemTitle;
            this.itemCategory = itemCategory;
            this.claimantId = claimantId;
            this.claimantName = claimantName;
            this.claimantEmail = claimantEmail;
            this.studentIdNumber = studentIdNumber;
            this.verifiedIdentity = verifiedIdentity;
            this.isDisputed = isDisputed;
            this.disputeNotes = disputeNotes;
            this.collectionAcknowledgment = collectionAcknowledgment;
            this.proofDescription = proofDescription;
            this.evidenceImageUrl = evidenceImageUrl;
            this.status = status;
            this.itemStatus = itemStatus;
            this.reviewNotes = reviewNotes;
            this.reviewedByName = reviewedByName;
            this.reviewedAt = reviewedAt;
            this.createdAt = createdAt;
        }

        public static Builder builder() {
            return new Builder();
        }

        public static class Builder {
            private Long id;
            private Long itemId;
            private String itemTitle;
            private String itemCategory;
            private Long claimantId;
            private String claimantName;
            private String claimantEmail;
            private String studentIdNumber;
            private Boolean verifiedIdentity;
            private Boolean isDisputed;
            private String disputeNotes;
            private String collectionAcknowledgment;
            private String proofDescription;
            private String evidenceImageUrl;
            private ClaimStatus status;
            private com.campusfind.entity.ItemStatus itemStatus;
            private String reviewNotes;
            private String reviewedByName;
            private LocalDateTime reviewedAt;
            private LocalDateTime createdAt;

            public Builder id(Long id) { this.id = id; return this; }
            public Builder itemId(Long itemId) { this.itemId = itemId; return this; }
            public Builder itemTitle(String itemTitle) { this.itemTitle = itemTitle; return this; }
            public Builder itemCategory(String itemCategory) { this.itemCategory = itemCategory; return this; }
            public Builder claimantId(Long claimantId) { this.claimantId = claimantId; return this; }
            public Builder claimantName(String claimantName) { this.claimantName = claimantName; return this; }
            public Builder claimantEmail(String claimantEmail) { this.claimantEmail = claimantEmail; return this; }
            public Builder studentIdNumber(String studentIdNumber) { this.studentIdNumber = studentIdNumber; return this; }
            public Builder verifiedIdentity(Boolean verifiedIdentity) { this.verifiedIdentity = verifiedIdentity; return this; }
            public Builder isDisputed(Boolean isDisputed) { this.isDisputed = isDisputed; return this; }
            public Builder disputeNotes(String disputeNotes) { this.disputeNotes = disputeNotes; return this; }
            public Builder collectionAcknowledgment(String collectionAcknowledgment) { this.collectionAcknowledgment = collectionAcknowledgment; return this; }
            public Builder proofDescription(String proofDescription) { this.proofDescription = proofDescription; return this; }
            public Builder evidenceImageUrl(String evidenceImageUrl) { this.evidenceImageUrl = evidenceImageUrl; return this; }
            public Builder status(ClaimStatus status) { this.status = status; return this; }
            public Builder itemStatus(com.campusfind.entity.ItemStatus itemStatus) { this.itemStatus = itemStatus; return this; }
            public Builder reviewNotes(String reviewNotes) { this.reviewNotes = reviewNotes; return this; }
            public Builder reviewedByName(String reviewedByName) { this.reviewedByName = reviewedByName; return this; }
            public Builder reviewedAt(LocalDateTime reviewedAt) { this.reviewedAt = reviewedAt; return this; }
            public Builder createdAt(LocalDateTime createdAt) { this.createdAt = createdAt; return this; }

            public Response build() {
                return new Response(id, itemId, itemTitle, itemCategory, claimantId, claimantName, claimantEmail, studentIdNumber, verifiedIdentity, isDisputed, disputeNotes, collectionAcknowledgment, proofDescription, evidenceImageUrl, status, itemStatus, reviewNotes, reviewedByName, reviewedAt, createdAt);
            }
        }

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public Long getItemId() { return itemId; }
        public void setItemId(Long itemId) { this.itemId = itemId; }
        public String getItemTitle() { return itemTitle; }
        public void setItemTitle(String itemTitle) { this.itemTitle = itemTitle; }
        public String getItemCategory() { return itemCategory; }
        public void setItemCategory(String itemCategory) { this.itemCategory = itemCategory; }
        public Long getClaimantId() { return claimantId; }
        public void setClaimantId(Long claimantId) { this.claimantId = claimantId; }
        public String getClaimantName() { return claimantName; }
        public void setClaimantName(String claimantName) { this.claimantName = claimantName; }
        public String getClaimantEmail() { return claimantEmail; }
        public void setClaimantEmail(String claimantEmail) { this.claimantEmail = claimantEmail; }
        public String getStudentIdNumber() { return studentIdNumber; }
        public void setStudentIdNumber(String studentIdNumber) { this.studentIdNumber = studentIdNumber; }
        public Boolean getVerifiedIdentity() { return verifiedIdentity; }
        public void setVerifiedIdentity(Boolean verifiedIdentity) { this.verifiedIdentity = verifiedIdentity; }
        public Boolean getIsDisputed() { return isDisputed; }
        public void setIsDisputed(Boolean isDisputed) { this.isDisputed = isDisputed; }
        public String getDisputeNotes() { return disputeNotes; }
        public void setDisputeNotes(String disputeNotes) { this.disputeNotes = disputeNotes; }
        public String getCollectionAcknowledgment() { return collectionAcknowledgment; }
        public void setCollectionAcknowledgment(String collectionAcknowledgment) { this.collectionAcknowledgment = collectionAcknowledgment; }
        public String getProofDescription() { return proofDescription; }
        public void setProofDescription(String proofDescription) { this.proofDescription = proofDescription; }
        public String getEvidenceImageUrl() { return evidenceImageUrl; }
        public void setEvidenceImageUrl(String evidenceImageUrl) { this.evidenceImageUrl = evidenceImageUrl; }
        public ClaimStatus getStatus() { return status; }
        public void setStatus(ClaimStatus status) { this.status = status; }
        public com.campusfind.entity.ItemStatus getItemStatus() { return itemStatus; }
        public void setItemStatus(com.campusfind.entity.ItemStatus itemStatus) { this.itemStatus = itemStatus; }
        public String getReviewNotes() { return reviewNotes; }
        public void setReviewNotes(String reviewNotes) { this.reviewNotes = reviewNotes; }
        public String getReviewedByName() { return reviewedByName; }
        public void setReviewedByName(String reviewedByName) { this.reviewedByName = reviewedByName; }
        public LocalDateTime getReviewedAt() { return reviewedAt; }
        public void setReviewedAt(LocalDateTime reviewedAt) { this.reviewedAt = reviewedAt; }
        public LocalDateTime getCreatedAt() { return createdAt; }
        public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    }
}
