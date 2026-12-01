package com.campusfind.service;

import com.campusfind.dto.UserDto;
import com.campusfind.entity.AccountStatus;
import com.campusfind.entity.Role;
import com.campusfind.entity.User;
import com.campusfind.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public UserDto.Response getUserProfile(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + username));
        return mapToDto(user);
    }

    @Transactional
    public UserDto.Response updateProfile(String username, UserDto.UpdateProfileRequest request) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + username));

        if (request.getFullName() != null && !request.getFullName().isBlank()) {
            user.setFullName(request.getFullName());
        }
        if (request.getPhoneNumber() != null) user.setPhoneNumber(request.getPhoneNumber());
        if (request.getDepartment() != null) user.setDepartment(request.getDepartment());
        if (request.getStudentId() != null) user.setStudentId(request.getStudentId());

        return mapToDto(userRepository.save(user));
    }

    public List<UserDto.Response> getAllUsers() {
        return userRepository.findAll().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    public List<UserDto.Response> getPendingUsers() {
        return userRepository.findAll().stream()
                .filter(u -> u.getAccountStatus() == AccountStatus.PENDING_APPROVAL)
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public UserDto.Response approveUser(Long userId, String adminUsername) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found with id: " + userId));
        user.setAccountStatus(AccountStatus.APPROVED);
        user.setReviewedBy(adminUsername);
        user.setReviewedAt(LocalDateTime.now());
        return mapToDto(userRepository.save(user));
    }

    @Transactional
    public UserDto.Response rejectUser(Long userId, String adminUsername) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found with id: " + userId));
        user.setAccountStatus(AccountStatus.REJECTED);
        user.setReviewedBy(adminUsername);
        user.setReviewedAt(LocalDateTime.now());
        return mapToDto(userRepository.save(user));
    }

    @Transactional
    public UserDto.Response toggleUserStatus(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found with id: " + userId));
        user.setActive(!user.isActive());
        return mapToDto(userRepository.save(user));
    }

    @Transactional
    public UserDto.Response changeUserRole(Long userId, Role newRole) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found with id: " + userId));
        user.setRole(newRole);
        return mapToDto(userRepository.save(user));
    }

    public UserDto.Response mapToDto(User u) {
        return UserDto.Response.builder()
                .id(u.getId())
                .username(u.getUsername())
                .email(u.getEmail())
                .fullName(u.getFullName())
                .phoneNumber(u.getPhoneNumber())
                .department(u.getDepartment())
                .studentId(u.getStudentId())
                .role(u.getRole())
                .active(u.isActive())
                .createdAt(u.getCreatedAt())
                .build();
    }
}
