package com.campusfind.dto;

import com.campusfind.entity.ItemStatus;
import com.campusfind.entity.ItemType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class ItemDto {

    public static class CreateRequest {
        @NotBlank(message = "Title is required")
        private String title;

        @NotBlank(message = "Description is required")
        private String description;

        @NotNull(message = "Item type is required (LOST or FOUND)")
        private ItemType type;

        @NotBlank(message = "Category is required")
        private String category;

        @NotBlank(message = "Location is required")
        private String location;

        @NotNull(message = "Incident date is required")
        private LocalDate incidentDate;

        private String contactInfo;

        public CreateRequest() {}

        public CreateRequest(String title, String description, ItemType type, String category, String location, LocalDate incidentDate, String contactInfo) {
            this.title = title;
            this.description = description;
            this.type = type;
            this.category = category;
            this.location = location;
            this.incidentDate = incidentDate;
            this.contactInfo = contactInfo;
        }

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
        public String getContactInfo() { return contactInfo; }
        public void setContactInfo(String contactInfo) { this.contactInfo = contactInfo; }
    }

    public static class UpdateRequest {
        private String title;
        private String description;
        private String category;
        private String location;
        private LocalDate incidentDate;
        private ItemStatus status;
        private String contactInfo;
        private String itemCondition;
        private String storageLocation;
        private String custodyStatus;
        private String custodyLogNote;

        public UpdateRequest() {}

        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
        public String getCategory() { return category; }
        public void setCategory(String category) { this.category = category; }
        public String getLocation() { return location; }
        public void setLocation(String location) { this.location = location; }
        public LocalDate getIncidentDate() { return incidentDate; }
        public void setIncidentDate(LocalDate incidentDate) { this.incidentDate = incidentDate; }
        public ItemStatus getStatus() { return status; }
        public void setStatus(ItemStatus status) { this.status = status; }
        public String getContactInfo() { return contactInfo; }
        public void setContactInfo(String contactInfo) { this.contactInfo = contactInfo; }
        public String getItemCondition() { return itemCondition; }
        public void setItemCondition(String itemCondition) { this.itemCondition = itemCondition; }
        public String getStorageLocation() { return storageLocation; }
        public void setStorageLocation(String storageLocation) { this.storageLocation = storageLocation; }
        public String getCustodyStatus() { return custodyStatus; }
        public void setCustodyStatus(String custodyStatus) { this.custodyStatus = custodyStatus; }
        public String getCustodyLogNote() { return custodyLogNote; }
        public void setCustodyLogNote(String custodyLogNote) { this.custodyLogNote = custodyLogNote; }
    }

    public static class ReceiveRequest {
        private String receivedFrom;
        private String itemCondition;
        private String storageLocation;
        private String intakeNotes;

        public ReceiveRequest() {}
        public ReceiveRequest(String receivedFrom, String itemCondition, String storageLocation, String intakeNotes) {
            this.receivedFrom = receivedFrom;
            this.itemCondition = itemCondition;
            this.storageLocation = storageLocation;
            this.intakeNotes = intakeNotes;
        }

        public String getReceivedFrom() { return receivedFrom; }
        public void setReceivedFrom(String receivedFrom) { this.receivedFrom = receivedFrom; }
        public String getItemCondition() { return itemCondition; }
        public void setItemCondition(String itemCondition) { this.itemCondition = itemCondition; }
        public String getStorageLocation() { return storageLocation; }
        public void setStorageLocation(String storageLocation) { this.storageLocation = storageLocation; }
        public String getIntakeNotes() { return intakeNotes; }
        public void setIntakeNotes(String intakeNotes) { this.intakeNotes = intakeNotes; }
    }

    public static class Response {
        private Long id;
        private String title;
        private String description;
        private ItemType type;
        private String category;
        private String location;
        private LocalDate incidentDate;
        private ItemStatus status;
        private String imageUrl;
        private String contactInfo;
        private String itemCondition;
        private String storageLocation;
        private String custodyStatus;
        private String custodyLog;
        private String intakeAdminName;
        private LocalDateTime physicalIntakeAt;
        private Long reporterId;
        private String reporterName;
        private String reporterEmail;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;

        public Response() {}

        public Response(Long id, String title, String description, ItemType type, String category, String location, LocalDate incidentDate, ItemStatus status, String imageUrl, String contactInfo, String itemCondition, String storageLocation, String custodyStatus, String custodyLog, String intakeAdminName, LocalDateTime physicalIntakeAt, Long reporterId, String reporterName, String reporterEmail, LocalDateTime createdAt, LocalDateTime updatedAt) {
            this.id = id;
            this.title = title;
            this.description = description;
            this.type = type;
            this.category = category;
            this.location = location;
            this.incidentDate = incidentDate;
            this.status = status;
            this.imageUrl = imageUrl;
            this.contactInfo = contactInfo;
            this.itemCondition = itemCondition;
            this.storageLocation = storageLocation;
            this.custodyStatus = custodyStatus;
            this.custodyLog = custodyLog;
            this.intakeAdminName = intakeAdminName;
            this.physicalIntakeAt = physicalIntakeAt;
            this.reporterId = reporterId;
            this.reporterName = reporterName;
            this.reporterEmail = reporterEmail;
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
            private ItemStatus status;
            private String imageUrl;
            private String contactInfo;
            private String itemCondition;
            private String storageLocation;
            private String custodyStatus;
            private String custodyLog;
            private String intakeAdminName;
            private LocalDateTime physicalIntakeAt;
            private Long reporterId;
            private String reporterName;
            private String reporterEmail;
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
            public Builder intakeAdminName(String intakeAdminName) { this.intakeAdminName = intakeAdminName; return this; }
            public Builder physicalIntakeAt(LocalDateTime physicalIntakeAt) { this.physicalIntakeAt = physicalIntakeAt; return this; }
            public Builder reporterId(Long reporterId) { this.reporterId = reporterId; return this; }
            public Builder reporterName(String reporterName) { this.reporterName = reporterName; return this; }
            public Builder reporterEmail(String reporterEmail) { this.reporterEmail = reporterEmail; return this; }
            public Builder createdAt(LocalDateTime createdAt) { this.createdAt = createdAt; return this; }
            public Builder updatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; return this; }

            public Response build() {
                return new Response(id, title, description, type, category, location, incidentDate, status, imageUrl, contactInfo, itemCondition, storageLocation, custodyStatus, custodyLog, intakeAdminName, physicalIntakeAt, reporterId, reporterName, reporterEmail, createdAt, updatedAt);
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
        public String getItemCondition() { return itemCondition; }
        public void setItemCondition(String itemCondition) { this.itemCondition = itemCondition; }
        public String getStorageLocation() { return storageLocation; }
        public void setStorageLocation(String storageLocation) { this.storageLocation = storageLocation; }
        public String getCustodyStatus() { return custodyStatus; }
        public void setCustodyStatus(String custodyStatus) { this.custodyStatus = custodyStatus; }
        public String getCustodyLog() { return custodyLog; }
        public void setCustodyLog(String custodyLog) { this.custodyLog = custodyLog; }
        public String getIntakeAdminName() { return intakeAdminName; }
        public void setIntakeAdminName(String intakeAdminName) { this.intakeAdminName = intakeAdminName; }
        public LocalDateTime getPhysicalIntakeAt() { return physicalIntakeAt; }
        public void setPhysicalIntakeAt(LocalDateTime physicalIntakeAt) { this.physicalIntakeAt = physicalIntakeAt; }
        public Long getReporterId() { return reporterId; }
        public void setReporterId(Long reporterId) { this.reporterId = reporterId; }
        public String getReporterName() { return reporterName; }
        public void setReporterName(String reporterName) { this.reporterName = reporterName; }
        public String getReporterEmail() { return reporterEmail; }
        public void setReporterEmail(String reporterEmail) { this.reporterEmail = reporterEmail; }
        public LocalDateTime getCreatedAt() { return createdAt; }
        public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
        public LocalDateTime getUpdatedAt() { return updatedAt; }
        public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
    }

    public static class MatchResult {
        private Response item;
        private double matchScore;
        private String matchReason;

        public MatchResult() {}

        public MatchResult(Response item, double matchScore, String matchReason) {
            this.item = item;
            this.matchScore = matchScore;
            this.matchReason = matchReason;
        }

        public static Builder builder() {
            return new Builder();
        }

        public static class Builder {
            private Response item;
            private double matchScore;
            private String matchReason;

            public Builder item(Response item) { this.item = item; return this; }
            public Builder matchScore(double matchScore) { this.matchScore = matchScore; return this; }
            public Builder matchReason(String matchReason) { this.matchReason = matchReason; return this; }

            public MatchResult build() {
                return new MatchResult(item, matchScore, matchReason);
            }
        }

        public Response getItem() { return item; }
        public void setItem(Response item) { this.item = item; }
        public double getMatchScore() { return matchScore; }
        public void setMatchScore(double matchScore) { this.matchScore = matchScore; }
        public String getMatchReason() { return matchReason; }
        public void setMatchReason(String matchReason) { this.matchReason = matchReason; }
    }
}
