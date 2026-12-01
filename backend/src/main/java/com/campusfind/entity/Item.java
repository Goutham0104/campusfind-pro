package com.campusfind.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "items")
public class Item {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String title;

    @Column(nullable = false, length = 2000)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ItemType type;

    @Column(nullable = false, length = 50)
    private String category;

    @Column(nullable = false, length = 150)
    private String location;

    @Column(nullable = false)
    private LocalDate incidentDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ItemStatus status = ItemStatus.OPEN;

    private String imageUrl;

    @Column(length = 150)
    private String contactInfo;

    @Column(length = 100)
    private String itemCondition; // e.g. "EXCELLENT", "GOOD", "DAMAGED", "MINOR_WEAR"

    @Column(length = 150)
    private String storageLocation; // e.g. "Security Vault Locker 4B", "Lost & Found Bin 12"

    @Column(length = 50)
    private String custodyStatus = "REPORTED"; // "REPORTED", "RECEIVED_BY_ADMIN", "IN_STORAGE", "HANDED_OVER", "UNCLAIMED"

    @Column(length = 4000)
    private String custodyLog; // Chronological custody audit trail entries

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "intake_admin_id")
    private User intakeAdmin;

    private LocalDateTime physicalIntakeAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reporter_id", nullable = false)
    private User reporter;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    public Item() {}

    public Item(Long id, String title, String description, ItemType type, String category, String location, LocalDate incidentDate, ItemStatus status, String imageUrl, String contactInfo, String itemCondition, String storageLocation, String custodyStatus, String custodyLog, User intakeAdmin, LocalDateTime physicalIntakeAt, User reporter, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.type = type;
        this.category = category;
        this.location = location;
        this.incidentDate = incidentDate;
        this.status = status != null ? status : ItemStatus.OPEN;
        this.imageUrl = imageUrl;
        this.contactInfo = contactInfo;
        this.itemCondition = itemCondition;
        this.storageLocation = storageLocation;
        this.custodyStatus = custodyStatus != null ? custodyStatus : "REPORTED";
        this.custodyLog = custodyLog;
        this.intakeAdmin = intakeAdmin;
        this.physicalIntakeAt = physicalIntakeAt;
        this.reporter = reporter;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private Long id;
        private String title;
        private String description;
        private ItemType type;
        private String category;
        private String location;
        private LocalDate incidentDate;
        private ItemStatus status = ItemStatus.OPEN;
        private String imageUrl;
        private String contactInfo;
        private String itemCondition;
        private String storageLocation;
        private String custodyStatus = "REPORTED";
        private String custodyLog;
        private User intakeAdmin;
        private LocalDateTime physicalIntakeAt;
        private User reporter;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;

        public Builder id(Long id) { this.id = id; return this; }
        public Builder title(String title) { this.title = title; return this; }
        public Builder description(String description) { this.description = description; return this; }
        public Builder type(ItemType type) { this.type = type; return this; }
        public Builder category(String category) { this.category = category; return this; }
        public Builder location(String location) { this.location = location; return this; }
        public Builder incidentDate(LocalDate incidentDate) { this.incidentDate = incidentDate; return this; }
        public Builder status(ItemStatus status) { this.status = status; return this; }
        public Builder imageUrl(String imageUrl) { this.imageUrl = imageUrl; return this; }
        public Builder contactInfo(String contactInfo) { this.contactInfo = contactInfo; return this; }
        public Builder itemCondition(String itemCondition) { this.itemCondition = itemCondition; return this; }
        public Builder storageLocation(String storageLocation) { this.storageLocation = storageLocation; return this; }
        public Builder custodyStatus(String custodyStatus) { this.custodyStatus = custodyStatus; return this; }
        public Builder custodyLog(String custodyLog) { this.custodyLog = custodyLog; return this; }
        public Builder intakeAdmin(User intakeAdmin) { this.intakeAdmin = intakeAdmin; return this; }
        public Builder physicalIntakeAt(LocalDateTime physicalIntakeAt) { this.physicalIntakeAt = physicalIntakeAt; return this; }
        public Builder reporter(User reporter) { this.reporter = reporter; return this; }
        public Builder createdAt(LocalDateTime createdAt) { this.createdAt = createdAt; return this; }
        public Builder updatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; return this; }

        public Item build() {
            return new Item(id, title, description, type, category, location, incidentDate, status, imageUrl, contactInfo, itemCondition, storageLocation, custodyStatus, custodyLog, intakeAdmin, physicalIntakeAt, reporter, createdAt, updatedAt);
        }
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public ItemType getType() { return type; }
    public void setType(ItemType type) { this.type = type; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public LocalDate getIncidentDate() { return incidentDate; }
    public void setIncidentDate(LocalDate incidentDate) { this.incidentDate = incidentDate; }
    public ItemStatus getStatus() { return status; }
    public void setStatus(ItemStatus status) { this.status = status; }
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    public String getContactInfo() { return contactInfo; }
    public void setContactInfo(String contactInfo) { this.contactInfo = contactInfo; }
    public String getItemCondition() { return itemCondition; }
    public void setItemCondition(String itemCondition) { this.itemCondition = itemCondition; }
    public String getStorageLocation() { return storageLocation; }
    public void setStorageLocation(String storageLocation) { this.storageLocation = storageLocation; }
    public String getCustodyStatus() { return custodyStatus; }
    public void setCustodyStatus(String custodyStatus) { this.custodyStatus = custodyStatus; }
    public String getCustodyLog() { return custodyLog; }
    public void setCustodyLog(String custodyLog) { this.custodyLog = custodyLog; }
    public User getIntakeAdmin() { return intakeAdmin; }
    public void setIntakeAdmin(User intakeAdmin) { this.intakeAdmin = intakeAdmin; }
    public LocalDateTime getPhysicalIntakeAt() { return physicalIntakeAt; }
    public void setPhysicalIntakeAt(LocalDateTime physicalIntakeAt) { this.physicalIntakeAt = physicalIntakeAt; }
    public User getReporter() { return reporter; }
    public void setReporter(User reporter) { this.reporter = reporter; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
