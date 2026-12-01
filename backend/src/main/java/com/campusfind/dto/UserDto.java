package com.campusfind.dto;

import com.campusfind.entity.Role;

import java.time.LocalDateTime;

public class UserDto {

    public static class Response {
        private Long id;
        private String username;
        private String email;
        private String fullName;
        private String phoneNumber;
        private String department;
        private String studentId;
        private Role role;
        private boolean active;
        private LocalDateTime createdAt;

        public Response() {}

        public Response(Long id, String username, String email, String fullName, String phoneNumber, String department, String studentId, Role role, boolean active, LocalDateTime createdAt) {
            this.id = id;
            this.username = username;
            this.email = email;
            this.fullName = fullName;
            this.phoneNumber = phoneNumber;
            this.department = department;
            this.studentId = studentId;
            this.role = role;
            this.active = active;
            this.createdAt = createdAt;
        }

        public static Builder builder() {
            return new Builder();
        }

        public static class Builder {
            private Long id;
            private String username;
            private String email;
            private String fullName;
            private String phoneNumber;
            private String department;
            private String studentId;
            private Role role;
            private boolean active;
            private LocalDateTime createdAt;

            public Builder id(Long id) { this.id = id; return this; }
            public Builder username(String username) { this.username = username; return this; }
            public Builder email(String email) { this.email = email; return this; }
            public Builder fullName(String fullName) { this.fullName = fullName; return this; }
            public Builder phoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; return this; }
            public Builder department(String department) { this.department = department; return this; }
            public Builder studentId(String studentId) { this.studentId = studentId; return this; }
            public Builder role(Role role) { this.role = role; return this; }
            public Builder active(boolean active) { this.active = active; return this; }
            public Builder createdAt(LocalDateTime createdAt) { this.createdAt = createdAt; return this; }

            public Response build() {
                return new Response(id, username, email, fullName, phoneNumber, department, studentId, role, active, createdAt);
            }
        }

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getUsername() { return username; }
        public void setUsername(String username) { this.username = username; }
        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
        public String getFullName() { return fullName; }
        public void setFullName(String fullName) { this.fullName = fullName; }
        public String getPhoneNumber() { return phoneNumber; }
        public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }
        public String getDepartment() { return department; }
        public void setDepartment(String department) { this.department = department; }
        public String getStudentId() { return studentId; }
        public void setStudentId(String studentId) { this.studentId = studentId; }
        public Role getRole() { return role; }
        public void setRole(Role role) { this.role = role; }
        public boolean isActive() { return active; }
        public void setActive(boolean active) { this.active = active; }
        public LocalDateTime getCreatedAt() { return createdAt; }
        public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    }

    public static class UpdateProfileRequest {
        private String fullName;
        private String phoneNumber;
        private String department;
        private String studentId;

        public UpdateProfileRequest() {}

        public String getFullName() { return fullName; }
        public void setFullName(String fullName) { this.fullName = fullName; }
        public String getPhoneNumber() { return phoneNumber; }
        public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }
        public String getDepartment() { return department; }
        public void setDepartment(String department) { this.department = department; }
        public String getStudentId() { return studentId; }
        public void setStudentId(String studentId) { this.studentId = studentId; }
    }
}
