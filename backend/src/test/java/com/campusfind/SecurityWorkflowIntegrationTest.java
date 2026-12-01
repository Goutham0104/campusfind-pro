package com.campusfind;

import com.campusfind.entity.*;
import com.campusfind.repository.ClaimRepository;
import com.campusfind.repository.ItemRepository;
import com.campusfind.repository.UserRepository;
import com.campusfind.security.JwtUtils;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Map;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
public class SecurityWorkflowIntegrationTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private UserRepository userRepository;
    @Autowired private ItemRepository itemRepository;
    @Autowired private ClaimRepository claimRepository;
    @Autowired private PasswordEncoder passwordEncoder;
    @Autowired private JwtUtils jwtUtils;
    @Autowired private ObjectMapper objectMapper;

    private User admin;
    private User reporter;
    private User studentA;
    private User studentB;
    private String adminToken;
    private String reporterToken;
    private String studentAToken;
    private String studentBToken;

    @BeforeEach
    void setup() {
        admin = createTestUser("sec_admin", "sec_admin@test.edu", Role.ROLE_ADMIN);
        reporter = createTestUser("sec_reporter", "sec_reporter@test.edu", Role.ROLE_USER);
        studentA = createTestUser("sec_student_a", "sec_a@test.edu", Role.ROLE_USER);
        studentB = createTestUser("sec_student_b", "sec_b@test.edu", Role.ROLE_USER);

        adminToken = "Bearer " + jwtUtils.generateToken(admin.getUsername(), admin.getRole().name());
        reporterToken = "Bearer " + jwtUtils.generateToken(reporter.getUsername(), reporter.getRole().name());
        studentAToken = "Bearer " + jwtUtils.generateToken(studentA.getUsername(), studentA.getRole().name());
        studentBToken = "Bearer " + jwtUtils.generateToken(studentB.getUsername(), studentB.getRole().name());
    }

    private User createTestUser(String username, String email, Role role) {
        return userRepository.save(User.builder()
                .username(username)
                .email(email)
                .password(passwordEncoder.encode("TestPass123!"))
                .fullName("Test " + username)
                .role(role)
                .active(true)
                .build());
    }

    private Item createFoundItem(String custodyStatus) {
        return itemRepository.save(Item.builder()
                .title("Test Laptop")
                .description("Silver laptop found in library")
                .type(ItemType.FOUND)
                .category("Electronics")
                .location("Library")
                .incidentDate(LocalDate.now())
                .status(ItemStatus.OPEN)
                .custodyStatus(custodyStatus)
                .reporter(reporter)
                .build());
    }

    @Test
    void unauthorizedAdminOperationsAreRejected() throws Exception {
        Item item = createFoundItem("REPORTED");

        // Unauthenticated
        mockMvc.perform(get("/api/admin/stats"))
                .andExpect(status().isForbidden());

        // Student accessing admin endpoints
        mockMvc.perform(get("/api/admin/stats").header("Authorization", studentAToken))
                .andExpect(status().isForbidden());

        mockMvc.perform(put("/api/items/" + item.getId() + "/receive")
                        .header("Authorization", studentAToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void studentCannotTamperWithItemWorkflowStatus() throws Exception {
        Item item = createFoundItem("REPORTED");

        mockMvc.perform(multipart("/api/items/" + item.getId())
                        .param("status", "RECOVERED")
                        .with(req -> { req.setMethod("PUT"); return req; })
                        .header("Authorization", reporterToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("OPEN"));
    }

    @Test
    void claimBeforePhysicalIntakeIsRejected() throws Exception {
        Item item = createFoundItem("REPORTED");

        mockMvc.perform(multipart("/api/claims")
                        .param("itemId", item.getId().toString())
                        .param("proofDescription", "My laptop has a blue sticker on the back.")
                        .header("Authorization", studentAToken))
                .andExpect(status().is4xxClientError())
                .andExpect(jsonPath("$.message", containsString("physical intake")));
    }

    @Test
    void duplicateActiveClaimsAreRejected() throws Exception {
        Item item = createFoundItem("IN_STORAGE");

        mockMvc.perform(multipart("/api/claims")
                        .param("itemId", item.getId().toString())
                        .param("proofDescription", "Serial number ends in 9988, blue sticker.")
                        .header("Authorization", studentAToken))
                .andExpect(status().isOk());

        // Duplicate PENDING claim
        mockMvc.perform(multipart("/api/claims")
                        .param("itemId", item.getId().toString())
                        .param("proofDescription", "Submitting again rapidly.")
                        .header("Authorization", studentAToken))
                .andExpect(status().is4xxClientError());
    }

    @Test
    void multipleCompetingClaimsOnlyOneApprovedAndHandoverIsIdempotent() throws Exception {
        Item item = createFoundItem("IN_STORAGE");

        Claim claimA = claimRepository.save(Claim.builder()
                .item(item).claimant(studentA)
                .proofDescription("Claim A valid proof description")
                .status(ClaimStatus.PENDING).build());

        Claim claimB = claimRepository.save(Claim.builder()
                .item(item).claimant(studentB)
                .proofDescription("Claim B valid proof description")
                .status(ClaimStatus.PENDING).build());

        // Approve Claim A
        mockMvc.perform(put("/api/claims/" + claimA.getId() + "/review")
                        .header("Authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "status", "APPROVED",
                                "reviewNotes", "Verified serial number"
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("APPROVED"));

        // Claim B should now be REJECTED and cannot be approved
        mockMvc.perform(put("/api/claims/" + claimB.getId() + "/review")
                        .header("Authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "status", "APPROVED",
                                "reviewNotes", "Trying to approve second claim"
                        ))))
                .andExpect(status().is4xxClientError());

        // Handover Claim A
        mockMvc.perform(put("/api/claims/" + claimA.getId() + "/handover")
                        .header("Authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "verifiedIdentity", true,
                                "collectionAcknowledgment", "Received in good condition"
                        ))))
                .andExpect(status().isOk());

        // Repeated handover must fail
        mockMvc.perform(put("/api/claims/" + claimA.getId() + "/handover")
                        .header("Authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "verifiedIdentity", true,
                                "collectionAcknowledgment", "Second attempt"
                        ))))
                .andExpect(status().is4xxClientError());
    }

    @Test
    void claimRejectionRequiresReasonAndAllowsOtherStudentsToClaim() throws Exception {
        Item item = createFoundItem("IN_STORAGE");

        Claim claimA = claimRepository.save(Claim.builder()
                .item(item).claimant(studentA)
                .proofDescription("Weak proof")
                .status(ClaimStatus.PENDING).build());

        // Reject without reason fails
        mockMvc.perform(put("/api/claims/" + claimA.getId() + "/review")
                        .header("Authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "status", "REJECTED",
                                "reviewNotes", ""
                        ))))
                .andExpect(status().is4xxClientError());

        // Reject with reason succeeds
        mockMvc.perform(put("/api/claims/" + claimA.getId() + "/review")
                        .header("Authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "status", "REJECTED",
                                "reviewNotes", "Insufficient proof of ownership"
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("REJECTED"));

        // Student B can still submit a legitimate claim
        mockMvc.perform(multipart("/api/claims")
                        .param("itemId", item.getId().toString())
                        .param("proofDescription", "Legitimate owner with exact serial number.")
                        .header("Authorization", studentBToken))
                .andExpect(status().isOk());
    }

    @Test
    void invalidEvidenceUploadIsRejectedAndEvidenceEndpointRequiresAuth() throws Exception {
        Item item = createFoundItem("IN_STORAGE");

        // Disguised executable (MZ header) with image/png content type
        MockMultipartFile disguisedExe = new MockMultipartFile(
                "evidenceImage", "malware.png", "image/png",
                new byte[]{0x4D, 0x5A, 0x00, 0x01, 0x02, 0x03});

        mockMvc.perform(multipart("/api/claims")
                        .file(disguisedExe)
                        .param("itemId", item.getId().toString())
                        .param("proofDescription", "Valid description for test")
                        .header("Authorization", studentAToken))
                .andExpect(status().is4xxClientError());

        // Unauthenticated access to /uploads/evidence/** must be blocked
        mockMvc.perform(get("/uploads/evidence/secret.png"))
                .andExpect(status().isForbidden());
    }

    @Test
    void productionConfigDisablesH2ConsoleAndRequiresSecrets() throws Exception {
        var resource = new org.springframework.core.io.ClassPathResource("application-prod.properties");
        org.junit.jupiter.api.Assertions.assertTrue(resource.exists(), "application-prod.properties must exist");
        String content = new String(resource.getInputStream().readAllBytes(), java.nio.charset.StandardCharsets.UTF_8);
        org.junit.jupiter.api.Assertions.assertTrue(content.contains("spring.h2.console.enabled=false"));
        org.junit.jupiter.api.Assertions.assertTrue(content.contains("campusfind.jwt.secret=${JWT_SECRET}"));
        org.junit.jupiter.api.Assertions.assertTrue(content.contains("spring.datasource.password=${DB_PASSWORD}"));
    }

    @Test
    void registrationCreatesPendingAccountWithoutJwtAndBlocksLoginUntilApproved() throws Exception {
        // 1. Register new student
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "username", "new_student",
                                "email", "new_student@campus.edu",
                                "password", "StrongPass123!",
                                "fullName", "New Student"
                        ))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.accountStatus").value("PENDING_APPROVAL"))
                .andExpect(jsonPath("$.token").doesNotExist());

        // 2. Pending user cannot log in
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "username", "new_student",
                                "password", "StrongPass123!"
                        ))))
                .andExpect(status().isForbidden());

        User pendingUser = userRepository.findByUsername("new_student").orElseThrow();

        // 3. Non-admin cannot approve
        mockMvc.perform(patch("/api/admin/users/" + pendingUser.getId() + "/approve")
                        .header("Authorization", studentAToken))
                .andExpect(status().isForbidden());

        // 4. Admin can list pending & approve
        mockMvc.perform(get("/api/admin/users/pending")
                        .header("Authorization", adminToken))
                .andExpect(status().isOk());

        mockMvc.perform(patch("/api/admin/users/" + pendingUser.getId() + "/approve")
                        .header("Authorization", adminToken))
                .andExpect(status().isOk());

        // 5. Approved user can now log in and use protected endpoints
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "username", "new_student",
                                "password", "StrongPass123!"
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").exists());
    }

    @Test
    void previouslyIssuedJwtIsBlockedAfterRejectionOrDeactivation() throws Exception {
        // studentA has a valid JWT; now admin rejects studentA
        mockMvc.perform(patch("/api/admin/users/" + studentA.getId() + "/reject")
                        .header("Authorization", adminToken))
                .andExpect(status().isOk());

        // Previously issued JWT must be rejected on protected endpoints
        mockMvc.perform(get("/api/claims/my-claims")
                        .header("Authorization", studentAToken))
                .andExpect(status().isForbidden());

        // Rejected user cannot log in
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "username", "sec_student_a",
                                "password", "TestPass123!"
                        ))))
                .andExpect(status().isForbidden());
    }

    @Test
    void authorizedEvidenceEndpointEnforcesOwnershipAndDeniesLegacyRoute() throws Exception {
        Item item = createFoundItem("IN_STORAGE");
        byte[] validPng = new byte[]{(byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A};
        MockMultipartFile pngFile = new MockMultipartFile(
                "evidenceImage", "proof.png", "image/png", validPng);

        String responseJson = mockMvc.perform(multipart("/api/claims")
                        .file(pngFile)
                        .param("itemId", item.getId().toString())
                        .param("proofDescription", "Valid proof with PNG evidence")
                        .header("Authorization", studentAToken))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        Long claimId = objectMapper.readTree(responseJson).get("id").asLong();
        String evidenceUrl = objectMapper.readTree(responseJson).get("evidenceImageUrl").asText();

        // Claim owner: 200
        mockMvc.perform(get("/api/claims/" + claimId + "/evidence")
                        .header("Authorization", studentAToken))
                .andExpect(status().isOk());

        // Admin: 200
        mockMvc.perform(get("/api/claims/" + claimId + "/evidence")
                        .header("Authorization", adminToken))
                .andExpect(status().isOk());

        // Other student: 403
        mockMvc.perform(get("/api/claims/" + claimId + "/evidence")
                        .header("Authorization", studentBToken))
                .andExpect(status().isForbidden());

        // Unauthenticated: 403
        mockMvc.perform(get("/api/claims/" + claimId + "/evidence"))
                .andExpect(status().isForbidden());

        // Legacy /uploads/evidence/** route: 403 even with admin token
        mockMvc.perform(get(evidenceUrl)
                        .header("Authorization", adminToken))
                .andExpect(status().isForbidden());
    }

    @Test
    void flywayMigrationsExecuteCleanlyInPostgresCompatibilityMode() {
        org.flywaydb.core.Flyway flyway = org.flywaydb.core.Flyway.configure()
                .dataSource("jdbc:h2:mem:flyway_pg_test;MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1", "sa", "")
                .locations("classpath:db/migration")
                .load();
        var result = flyway.migrate();
        org.junit.jupiter.api.Assertions.assertEquals(3, result.migrationsExecuted);
    }

    @Test
    void supabaseStorageServiceRejectsMissingConfiguration() {
        org.junit.jupiter.api.Assertions.assertThrows(IllegalStateException.class, () ->
                new com.campusfind.service.SupabaseStorageService("", "service-key", "campusfind-items", "campusfind-evidence")
        );
    }
}
