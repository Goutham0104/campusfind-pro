package com.campusfind.controller;

import com.campusfind.dto.ClaimDto;
import com.campusfind.dto.DashboardStatsDto;
import com.campusfind.dto.UserDto;
import com.campusfind.entity.Role;
import com.campusfind.service.ClaimService;
import com.campusfind.service.DashboardService;
import com.campusfind.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final DashboardService dashboardService;
    private final UserService userService;
    private final ClaimService claimService;

    public AdminController(DashboardService dashboardService, UserService userService, ClaimService claimService) {
        this.dashboardService = dashboardService;
        this.userService = userService;
        this.claimService = claimService;
    }

    @GetMapping("/stats")
    public ResponseEntity<DashboardStatsDto> getStats() {
        return ResponseEntity.ok(dashboardService.getStats());
    }

    @GetMapping("/users")
    public ResponseEntity<List<UserDto.Response>> getAllUsers() {
        return ResponseEntity.ok(userService.getAllUsers());
    }

    @GetMapping("/users/pending")
    public ResponseEntity<List<UserDto.Response>> getPendingUsers() {
        return ResponseEntity.ok(userService.getPendingUsers());
    }

    @PatchMapping("/users/{id}/approve")
    public ResponseEntity<UserDto.Response> approveUser(
            @PathVariable Long id,
            org.springframework.security.core.Authentication authentication
    ) {
        return ResponseEntity.ok(userService.approveUser(id, authentication.getName()));
    }

    @PatchMapping("/users/{id}/reject")
    public ResponseEntity<UserDto.Response> rejectUser(
            @PathVariable Long id,
            org.springframework.security.core.Authentication authentication
    ) {
        return ResponseEntity.ok(userService.rejectUser(id, authentication.getName()));
    }

    @PatchMapping("/users/{id}/toggle-status")
    public ResponseEntity<UserDto.Response> toggleUserStatus(@PathVariable Long id) {
        return ResponseEntity.ok(userService.toggleUserStatus(id));
    }

    @PatchMapping("/users/{id}/role")
    public ResponseEntity<UserDto.Response> changeUserRole(
            @PathVariable Long id,
            @RequestBody Map<String, String> body
    ) {
        Role role = Role.valueOf(body.get("role"));
        return ResponseEntity.ok(userService.changeUserRole(id, role));
    }

    @GetMapping("/claims")
    public ResponseEntity<List<ClaimDto.Response>> getAllClaims() {
        return ResponseEntity.ok(claimService.getAllClaims());
    }
}
