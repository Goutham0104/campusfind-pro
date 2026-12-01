package com.campusfind.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "claims")
public class Claim {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "item_id", nullable = false)
    private Item item;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "claimant_id", nullable = false)
    private User claimant;

    @Column(nullable = false, length = 2000)
    private String proofDescription;

    private String evidenceImageUrl;

    @Column(length = 50)
    private String studentIdNumber; // Verified university student ID number

    private Boolean verifiedIdentity = false; // Verified student identity during intake / review

    private Boolean isDisputed = false; // Flagged when multiple competing claims conflict

    @Column(length = 1000)
    private String disputeNotes;

    @Column(length = 1000)
    private String collectionAcknowledgment; // Claimant receipt & physical collection acknowledgement

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ClaimStatus status = ClaimStatus.PENDING;

    @Column(length = 1000)
    private String reviewNotes;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reviewed_by_id")
    private User reviewedBy;

    private LocalDateTime reviewedAt;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    public Claim() {}

    public Claim(Long id, Item item, User claimant, String proofDescription, String evidenceImageUrl, String studentIdNumber, Boolean verifiedIdentity, Boolean isDisputed, String disputeNotes, String collectionAcknowledgment, ClaimStatus status, String reviewNotes, User reviewedBy, LocalDateTime reviewedAt, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.item = item;
        this.claimant = claimant;
        this.proofDescription = proofDescription;
        this.evidenceImageUrl = evidenceImageUrl;
        this.studentIdNumber = studentIdNumber;
        this.verifiedIdentity = verifiedIdentity != null ? verifiedIdentity : false;
        this.isDisputed = isDisputed != null ? isDisputed : false;
        this.disputeNotes = disputeNotes;
        this.collectionAcknowledgment = collectionAcknowledgment;
        this.status = status != null ? status : ClaimStatus.PENDING;
        this.reviewNotes = reviewNotes;
        this.reviewedBy = reviewedBy;
        this.reviewedAt = reviewedAt;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private Long id;
        private Item item;
        private User claimant;
        private String proofDescription;
        private String evidenceImageUrl;
        private String studentIdNumber;
        private Boolean verifiedIdentity = false;
        private Boolean isDisputed = false;
        private String disputeNotes;
        private String collectionAcknowledgment;
        private ClaimStatus status = ClaimStatus.PENDING;
        private String reviewNotes;
        private User reviewedBy;
        private LocalDateTime reviewedAt;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;

        public Builder id(Long id) { this.id = id; return this; }
        public Builder item(Item item) { this.item = item; return this; }
        public Builder claimant(User claimant) { this.claimant = claimant; return this; }
        public Builder proofDescription(String proofDescription) { this.proofDescription = proofDescription; return this; }
        public Builder evidenceImageUrl(String evidenceImageUrl) { this.evidenceImageUrl = evidenceImageUrl; return this; }
        public Builder studentIdNumber(String studentIdNumber) { this.studentIdNumber = studentIdNumber; return this; }
        public Builder verifiedIdentity(Boolean verifiedIdentity) { this.verifiedIdentity = verifiedIdentity; return this; }
        public Builder isDisputed(Boolean isDisputed) { this.isDisputed = isDisputed; return this; }
        public Builder disputeNotes(String disputeNotes) { this.disputeNotes = disputeNotes; return this; }
        public Builder collectionAcknowledgment(String collectionAcknowledgment) { this.collectionAcknowledgment = collectionAcknowledgment; return this; }
        public Builder status(ClaimStatus status) { this.status = status; return this; }
        public Builder reviewNotes(String reviewNotes) { this.reviewNotes = reviewNotes; return this; }
        public Builder reviewedBy(User reviewedBy) { this.reviewedBy = reviewedBy; return this; }
        public Builder reviewedAt(LocalDateTime reviewedAt) { this.reviewedAt = reviewedAt; return this; }
        public Builder createdAt(LocalDateTime createdAt) { this.createdAt = createdAt; return this; }
        public Builder updatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; return this; }

        public Claim build() {
            return new Claim(id, item, claimant, proofDescription, evidenceImageUrl, studentIdNumber, verifiedIdentity, isDisputed, disputeNotes, collectionAcknowledgment, status, reviewNotes, reviewedBy, reviewedAt, createdAt, updatedAt);
        }
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Item getItem() { return item; }
    public void setItem(Item item) { this.item = item; }
    public User getClaimant() { return claimant; }
    public void setClaimant(User claimant) { this.claimant = claimant; }
    public String getProofDescription() { return proofDescription; }
    public void setProofDescription(String proofDescription) { this.proofDescription = proofDescription; }
    public String getEvidenceImageUrl() { return evidenceImageUrl; }
    public void setEvidenceImageUrl(String evidenceImageUrl) { this.evidenceImageUrl = evidenceImageUrl; }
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
    public ClaimStatus getStatus() { return status; }
    public void setStatus(ClaimStatus status) { this.status = status; }
    public String getReviewNotes() { return reviewNotes; }
    public void setReviewNotes(String reviewNotes) { this.reviewNotes = reviewNotes; }
    public User getReviewedBy() { return reviewedBy; }
    public void setReviewedBy(User reviewedBy) { this.reviewedBy = reviewedBy; }
    public LocalDateTime getReviewedAt() { return reviewedAt; }
    public void setReviewedAt(LocalDateTime reviewedAt) { this.reviewedAt = reviewedAt; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
