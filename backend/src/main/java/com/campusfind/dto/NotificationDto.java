package com.campusfind.dto;

import java.time.LocalDateTime;

public class NotificationDto {

    public static class Response {
        private Long id;
        private String title;
        private String message;
        private String type;
        private Long relatedItemId;
        private Long relatedClaimId;
        private boolean read;
        private LocalDateTime createdAt;

        public Response() {}

        public Response(Long id, String title, String message, String type, Long relatedItemId, Long relatedClaimId, boolean read, LocalDateTime createdAt) {
            this.id = id;
            this.title = title;
            this.message = message;
            this.type = type;
            this.relatedItemId = relatedItemId;
            this.relatedClaimId = relatedClaimId;
            this.read = read;
            this.createdAt = createdAt;
        }

        public static Builder builder() {
            return new Builder();
        }

        public static class Builder {
            private Long id;
            private String title;
            private String message;
            private String type;
            private Long relatedItemId;
            private Long relatedClaimId;
            private boolean read;
            private LocalDateTime createdAt;

            public Builder id(Long id) { this.id = id; return this; }
            public Builder title(String title) { this.title = title; return this; }
            public Builder message(String message) { this.message = message; return this; }
            public Builder type(String type) { this.type = type; return this; }
            public Builder relatedItemId(Long relatedItemId) { this.relatedItemId = relatedItemId; return this; }
            public Builder relatedClaimId(Long relatedClaimId) { this.relatedClaimId = relatedClaimId; return this; }
            public Builder read(boolean read) { this.read = read; return this; }
            public Builder createdAt(LocalDateTime createdAt) { this.createdAt = createdAt; return this; }

            public Response build() {
                return new Response(id, title, message, type, relatedItemId, relatedClaimId, read, createdAt);
            }
        }

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }
        public String getMessage() { return message; }
        public void setMessage(String message) { this.message = message; }
        public String getType() { return type; }
        public void setType(String type) { this.type = type; }
        public Long getRelatedItemId() { return relatedItemId; }
        public void setRelatedItemId(Long relatedItemId) { this.relatedItemId = relatedItemId; }
        public Long getRelatedClaimId() { return relatedClaimId; }
        public void setRelatedClaimId(Long relatedClaimId) { this.relatedClaimId = relatedClaimId; }
        public boolean isRead() { return read; }
        public void setRead(boolean read) { this.read = read; }
        public LocalDateTime getCreatedAt() { return createdAt; }
        public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    }
}
