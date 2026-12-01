package com.campusfind;

import com.campusfind.dto.AuthDto;
import com.campusfind.dto.ClaimDto;
import com.campusfind.dto.ItemDto;
import com.campusfind.entity.ItemStatus;
import com.campusfind.entity.ItemType;
import com.campusfind.entity.Role;
import com.campusfind.entity.User;
import com.campusfind.repository.ItemRepository;
import com.campusfind.repository.UserRepository;
import com.campusfind.service.ClaimService;
import com.campusfind.service.ItemService;
import com.campusfind.service.MatchingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class CampusFindApplicationTests {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ItemRepository itemRepository;

    @Autowired
    private ItemService itemService;

    @Autowired
    private MatchingService matchingService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private User testUser;
    private User testFinder;

    @BeforeEach
    void setUp() {
        testUser = userRepository.save(User.builder()
                .username("teststudent_" + System.currentTimeMillis())
                .email("teststudent_" + System.currentTimeMillis() + "@campus.edu")
                .password(passwordEncoder.encode("secret123"))
                .fullName("Test Student")
                .role(Role.ROLE_USER)
                .active(true)
                .build());

        testFinder = userRepository.save(User.builder()
                .username("testfinder_" + System.currentTimeMillis())
                .email("testfinder_" + System.currentTimeMillis() + "@campus.edu")
                .password(passwordEncoder.encode("secret123"))
                .fullName("Test Finder")
                .role(Role.ROLE_USER)
                .active(true)
                .build());
    }

    @Test
    void testPasswordHashingAndUserPersistence() {
        assertNotNull(testUser.getId());
        assertTrue(passwordEncoder.matches("secret123", testUser.getPassword()));
    }

    @Test
    void testItemCreationAndSmartMatching() {
        // Create Lost Item
        ItemDto.CreateRequest lostReq = new ItemDto.CreateRequest(
                "Blue Anker PowerBank 20000mAh",
                "Left it in room 302 of Smith Engineering Hall during lab session",
                ItemType.LOST,
                "Electronics",
                "Smith Engineering Hall 302",
                LocalDate.now(),
                "test@campus.edu"
        );
        ItemDto.Response lostItem = itemService.createItem(lostReq, null, testUser.getUsername());
        assertNotNull(lostItem.getId());
        assertEquals("Electronics", lostItem.getCategory());

        // Create Found Item
        ItemDto.CreateRequest foundReq = new ItemDto.CreateRequest(
                "Anker PowerBank battery charger blue",
                "Found on desk in Smith Hall 302 room",
                ItemType.FOUND,
                "Electronics",
                "Smith Engineering Hall 302",
                LocalDate.now(),
                "finder@campus.edu"
        );
        ItemDto.Response foundItem = itemService.createItem(foundReq, null, testFinder.getUsername());
        assertNotNull(foundItem.getId());

        // Check Smart Matching
        List<ItemDto.MatchResult> matches = itemService.getMatchesForItem(lostItem.getId());
        assertFalse(matches.isEmpty(), "Should find matches for Anker powerbank");
        assertTrue(matches.get(0).getMatchScore() >= 50.0, "Score should reflect high category and keyword match");
        assertTrue(matches.get(0).getMatchReason().contains("Exact category match"));
    }

    @Test
    void testOppositeTypeMatchingWithLaptopKeywords() {
        // Lost laptop
        ItemDto.CreateRequest lostReq = new ItemDto.CreateRequest(
                "laptop",
                "blue color,dell 14 plus ultra 5",
                ItemType.LOST,
                "Electronics",
                "near aryabhatta block 2nd floor",
                LocalDate.of(2026, 10, 28),
                "alex.johnson@campus.edu"
        );
        ItemDto.Response lostItem = itemService.createItem(lostReq, null, testUser.getUsername());

        // Found laptop with matching keywords, same category, same location, same date
        ItemDto.CreateRequest foundReq = new ItemDto.CreateRequest(
                "laptop",
                "blue color dell 14 plus",
                ItemType.FOUND,
                "Electronics",
                "near aryabhatta block 2nd floor",
                LocalDate.of(2026, 10, 28),
                "alex.johnson@campus.edu"
        );
        ItemDto.Response foundItem = itemService.createItem(foundReq, null, testUser.getUsername());

        List<ItemDto.MatchResult> matchesFromLost = itemService.getMatchesForItem(lostItem.getId());
        assertFalse(matchesFromLost.isEmpty(), "Lost laptop must match the found laptop");
        assertEquals(foundItem.getId(), matchesFromLost.get(0).getItem().getId());
        assertTrue(matchesFromLost.get(0).getMatchScore() >= 80.0, "Strong match score should be >= 80% for identical keywords, location, date, and category");
        assertTrue(matchesFromLost.get(0).getMatchReason().contains("laptop"));

        List<ItemDto.MatchResult> matchesFromFound = itemService.getMatchesForItem(foundItem.getId());
        assertFalse(matchesFromFound.isEmpty(), "Found laptop must match the lost laptop");
        assertEquals(lostItem.getId(), matchesFromFound.get(0).getItem().getId());
    }

    @Test
    void testSmartMatchGradedScenarios() {
        // Source: Lost Silver MacBook Air
        ItemDto.CreateRequest sourceReq = new ItemDto.CreateRequest(
                "MacBook Air 13 M2 Silver",
                "Silver MacBook laptop with Apple sticker left on study desk",
                ItemType.LOST,
                "Electronics",
                "Central Library Floor 2",
                LocalDate.of(2026, 10, 20),
                "alex.johnson@campus.edu"
        );
        ItemDto.Response sourceItem = itemService.createItem(sourceReq, null, testUser.getUsername());

        // 1. Strong Match: Exact category, high keyword overlap, exact location, identical date
        ItemDto.CreateRequest strongReq = new ItemDto.CreateRequest(
                "Silver Apple MacBook Air",
                "Found MacBook laptop with Apple logo sticker on study desk",
                ItemType.FOUND,
                "Electronics",
                "Central Library Floor 2",
                LocalDate.of(2026, 10, 20),
                "finder@campus.edu"
        );
        ItemDto.Response strongItem = itemService.createItem(strongReq, null, testFinder.getUsername());

        // 2. Moderate Match: Same category, partial keywords, different location, within 3 days
        ItemDto.CreateRequest moderateReq = new ItemDto.CreateRequest(
                "Laptop Computer",
                "Black sleeve containing a silver laptop",
                ItemType.FOUND,
                "Electronics",
                "Student Union Cafeteria",
                LocalDate.of(2026, 10, 22),
                "finder@campus.edu"
        );
        ItemDto.Response moderateItem = itemService.createItem(moderateReq, null, testFinder.getUsername());

        // 3. Unrelated / Insufficient Evidence Match: Completely different category and zero keywords
        ItemDto.CreateRequest unrelatedReq = new ItemDto.CreateRequest(
                "Winter Wool Scarf",
                "Red knit wool scarf left on chair",
                ItemType.FOUND,
                "Clothing",
                "Gymnasium Bleachers",
                LocalDate.of(2026, 9, 1),
                "finder@campus.edu"
        );
        ItemDto.Response unrelatedItem = itemService.createItem(unrelatedReq, null, testFinder.getUsername());

        List<ItemDto.MatchResult> matches = itemService.getMatchesForItem(sourceItem.getId());

        // Verify ordering and grading
        assertFalse(matches.isEmpty(), "Candidates with evidence should be returned");

        // Strong match should rank #1 with a score >= 75
        assertEquals(strongItem.getId(), matches.get(0).getItem().getId());
        assertTrue(matches.get(0).getMatchScore() >= 75.0, "Strong candidate score should be >= 75%");

        // If moderate candidate is returned, its score must be lower than the strong candidate
        boolean containsModerate = matches.stream().anyMatch(m -> m.getItem().getId().equals(moderateItem.getId()));
        if (containsModerate) {
            ItemDto.MatchResult modMatch = matches.stream()
                    .filter(m -> m.getItem().getId().equals(moderateItem.getId()))
                    .findFirst().get();
            assertTrue(modMatch.getMatchScore() < matches.get(0).getMatchScore(),
                    "Moderate candidate score must be strictly lower than strong candidate");
            assertTrue(modMatch.getMatchScore() <= 65.0,
                    "Moderate candidate should not have inflated score");
        }

        // Unrelated item with insufficient evidence must NOT be in the results
        boolean containsUnrelated = matches.stream().anyMatch(m -> m.getItem().getId().equals(unrelatedItem.getId()));
        assertFalse(containsUnrelated, "Unrelated item with no matching category or keywords must not be returned");
    }

    @Autowired
    private com.campusfind.repository.ClaimRepository claimRepository;

    @Autowired
    private com.campusfind.repository.NotificationRepository notificationRepository;

    @Test
    void testItemUnauthorizedDeletionProtection() {
        ItemDto.CreateRequest lostReq = new ItemDto.CreateRequest(
                "Sony Headphones WH-1000XM4",
                "Black headphones in case",
                ItemType.LOST,
                "Electronics",
                "Student Lounge",
                LocalDate.now(),
                "test@campus.edu"
        );
        ItemDto.Response item = itemService.createItem(lostReq, null, testUser.getUsername());

        // Attempt deletion by non-owner and non-admin must throw SecurityException
        assertThrows(SecurityException.class, () -> {
            itemService.deleteItem(item.getId(), testFinder.getUsername(), false);
        });

        // Verify report is still present
        assertTrue(itemRepository.findById(item.getId()).isPresent());
    }

    @Test
    void testStudentCanDeleteOwnEligibleReport() {
        ItemDto.CreateRequest lostReq = new ItemDto.CreateRequest(
                "HydroFlask Water Bottle",
                "Blue 32oz insulated bottle left in gym",
                ItemType.LOST,
                "Accessories",
                "Campus Rec Center",
                LocalDate.now(),
                "test@campus.edu"
        );
        ItemDto.Response item = itemService.createItem(lostReq, null, testUser.getUsername());
        assertNotNull(item.getId());

        // Student deletes their own eligible open report
        itemService.deleteItem(item.getId(), testUser.getUsername(), false);

        // Verify report is deleted from repository
        assertFalse(itemRepository.findById(item.getId()).isPresent());
    }

    @Test
    void testAdminCanDeleteAnyEligibleReport() {
        User adminUser = userRepository.save(User.builder()
                .username("testadmin_" + System.currentTimeMillis())
                .email("testadmin_" + System.currentTimeMillis() + "@campus.edu")
                .password(passwordEncoder.encode("secret123"))
                .fullName("Campus Admin")
                .role(Role.ROLE_ADMIN)
                .active(true)
                .build());

        ItemDto.CreateRequest foundReq = new ItemDto.CreateRequest(
                "Umbrella Green",
                "Found near science building entrance",
                ItemType.FOUND,
                "Accessories",
                "Science Building",
                LocalDate.now(),
                "finder@campus.edu"
        );
        ItemDto.Response item = itemService.createItem(foundReq, null, testFinder.getUsername());
        assertNotNull(item.getId());

        // Admin deletes student report (isAdmin = true)
        itemService.deleteItem(item.getId(), adminUser.getUsername(), true);

        // Verify report is deleted
        assertFalse(itemRepository.findById(item.getId()).isPresent());
    }

    @Test
    void testCannotDeleteReportWithPendingClaim() {
        ItemDto.CreateRequest foundReq = new ItemDto.CreateRequest(
                "Silver Watch",
                "Found analog silver watch",
                ItemType.FOUND,
                "Accessories",
                "Library 1st floor",
                LocalDate.now(),
                "finder@campus.edu"
        );
        ItemDto.Response itemDto = itemService.createItem(foundReq, null, testFinder.getUsername());
        var item = itemRepository.findById(itemDto.getId()).orElseThrow();

        // Create a pending claim on the item
        com.campusfind.entity.Claim claim = com.campusfind.entity.Claim.builder()
                .item(item)
                .claimant(testUser)
                .proofDescription("I lost this watch on Tuesday, engraved on back")
                .status(com.campusfind.entity.ClaimStatus.PENDING)
                .build();
        claimRepository.save(claim);

        // Also update item status to CLAIM_PENDING
        item.setStatus(ItemStatus.CLAIM_PENDING);
        itemRepository.save(item);

        // Attempting to delete report should throw IllegalStateException
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> {
            itemService.deleteItem(item.getId(), testFinder.getUsername(), false);
        });
        assertTrue(ex.getMessage().contains("pending claims"));

        // Admin attempting to delete item with pending claims should also be prevented
        assertThrows(IllegalStateException.class, () -> {
            itemService.deleteItem(item.getId(), "admin", true);
        });

        // Item still exists
        assertTrue(itemRepository.findById(item.getId()).isPresent());
    }

    @Test
    void testCannotDeleteRecoveredReport() {
        ItemDto.CreateRequest lostReq = new ItemDto.CreateRequest(
                "Car Keys Keychain",
                "Toyota keys with lanyard",
                ItemType.LOST,
                "Keys",
                "Parking Lot B",
                LocalDate.now(),
                "test@campus.edu"
        );
        ItemDto.Response itemDto = itemService.createItem(lostReq, null, testUser.getUsername());
        var item = itemRepository.findById(itemDto.getId()).orElseThrow();
        item.setStatus(ItemStatus.RECOVERED);
        itemRepository.save(item);

        // Attempting to delete a recovered report should throw IllegalStateException
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> {
            itemService.deleteItem(item.getId(), testUser.getUsername(), false);
        });
        assertTrue(ex.getMessage().contains("recovered or closed"));

        // Admin should also be prevented to maintain recovery audit records
        assertThrows(IllegalStateException.class, () -> {
            itemService.deleteItem(item.getId(), "admin", true);
        });

        // Item still exists
        assertTrue(itemRepository.findById(item.getId()).isPresent());
    }

    @Autowired
    private ClaimService claimService;

    @Test
    void testClaimReviewRequiresAdminAndApprovalDoesNotMarkRecoveredUntilHandover() {
        // Create admin user
        User admin = userRepository.save(User.builder()
                .username("testadmin_" + System.currentTimeMillis())
                .email("testadmin_" + System.currentTimeMillis() + "@campus.edu")
                .password(passwordEncoder.encode("secret123"))
                .fullName("Security Officer")
                .role(Role.ROLE_ADMIN)
                .active(true)
                .build());

        // Finder reports found AirPods
        ItemDto.CreateRequest foundReq = new ItemDto.CreateRequest(
                "White AirPods Pro Case",
                "Found in Science Lecture Hall",
                ItemType.FOUND,
                "Electronics",
                "Science Lecture Hall",
                LocalDate.now(),
                "finder@campus.edu"
        );
        ItemDto.Response foundItem = itemService.createItem(foundReq, null, testFinder.getUsername());

        // Attempting to claim before admin physical intake must fail!
        ClaimDto.CreateRequest prematureClaimReq = new ClaimDto.CreateRequest(
                foundItem.getId(),
                "Serial number ends with 4821"
        );
        IllegalStateException intakeEx = assertThrows(IllegalStateException.class, () -> {
            claimService.createClaim(prematureClaimReq, null, testUser.getUsername());
        });
        assertTrue(intakeEx.getMessage().contains("physically turned in"));

        // Admin performs "Receive Item" intake action
        ItemDto.ReceiveRequest receiveReq = new ItemDto.ReceiveRequest(
                testFinder.getFullName(),
                "GOOD",
                "Central Security Locker 2",
                "Turned in by student finder."
        );
        ItemDto.Response receivedItem = itemService.receiveItem(foundItem.getId(), receiveReq, admin.getUsername(), true);
        assertEquals("IN_STORAGE", receivedItem.getCustodyStatus());
        assertEquals("GOOD", receivedItem.getItemCondition());

        // Student submits ownership claim now that item is in storage
        ClaimDto.CreateRequest claimReq = new ClaimDto.CreateRequest(
                foundItem.getId(),
                "Serial number ends with 4821 and left pod has slight scuff"
        );
        ClaimDto.Response claim = claimService.createClaim(claimReq, null, testUser.getUsername());
        assertEquals(com.campusfind.entity.ClaimStatus.PENDING, claim.getStatus());

        // Item should now have status CLAIM_PENDING
        var itemAfterClaim = itemRepository.findById(foundItem.getId()).orElseThrow();
        assertEquals(ItemStatus.CLAIM_PENDING, itemAfterClaim.getStatus());

        // 1. Non-admin attempting to review claim must be rejected with SecurityException
        assertThrows(SecurityException.class, () -> {
            claimService.reviewClaim(claim.getId(), new ClaimDto.ReviewRequest(com.campusfind.entity.ClaimStatus.APPROVED, "Approved by finder"), testFinder.getUsername(), false);
        });

        // 2. Admin approves claim
        ClaimDto.Response approvedClaim = claimService.reviewClaim(
                claim.getId(),
                new ClaimDto.ReviewRequest(com.campusfind.entity.ClaimStatus.APPROVED, "Serial number verified with packaging receipt."),
                admin.getUsername(),
                true
        );
        assertEquals(com.campusfind.entity.ClaimStatus.APPROVED, approvedClaim.getStatus());

        // 3. Approval must NOT mark item as RECOVERED! Item remains CLAIM_PENDING awaiting physical handover.
        var itemAfterApproval = itemRepository.findById(foundItem.getId()).orElseThrow();
        assertNotEquals(ItemStatus.RECOVERED, itemAfterApproval.getStatus(), "Item MUST NOT be marked RECOVERED upon claim approval!");
        assertEquals(ItemStatus.CLAIM_PENDING, itemAfterApproval.getStatus());

        // 4. Non-admin attempting physical handover must be rejected
        ClaimDto.HandoverRequest handoverReq = new ClaimDto.HandoverRequest("STU-12345", true, "I confirm receipt of my AirPods Pro in good condition.", "Handed over to student in security office after ID check.");
        assertThrows(SecurityException.class, () -> {
            claimService.confirmHandover(claim.getId(), handoverReq, testUser.getUsername(), false);
        });

        // 5. Admin confirms physical handover
        ClaimDto.Response handedOverClaim = claimService.confirmHandover(
                claim.getId(),
                handoverReq,
                admin.getUsername(),
                true
        );
        assertNotNull(handedOverClaim);
        assertTrue(handedOverClaim.getVerifiedIdentity());
        assertEquals("I confirm receipt of my AirPods Pro in good condition.", handedOverClaim.getCollectionAcknowledgment());

        // 6. Only after admin confirms physical handover is the item marked RECOVERED
        var itemAfterHandover = itemRepository.findById(foundItem.getId()).orElseThrow();
        assertEquals(ItemStatus.RECOVERED, itemAfterHandover.getStatus(), "Item MUST be marked RECOVERED only after physical handover confirmation!");
        assertEquals("HANDED_OVER", itemAfterHandover.getCustodyStatus());
        assertNotNull(itemAfterHandover.getCustodyLog());
        assertTrue(itemAfterHandover.getCustodyLog().contains("CUSTODY TRANSFERRED"));
    }

    @Test
    void testEvidenceVerificationRequirementsAndNotesEnforcement() {
        User admin = userRepository.save(User.builder()
                .username("testadmin2_" + System.currentTimeMillis())
                .email("testadmin2_" + System.currentTimeMillis() + "@campus.edu")
                .password(passwordEncoder.encode("secret123"))
                .fullName("Security Inspector")
                .role(Role.ROLE_ADMIN)
                .active(true)
                .build());

        ItemDto.CreateRequest foundReq = new ItemDto.CreateRequest(
                "Scientific Calculator Casio fx-991EX",
                "Found in Math Hall room 101",
                ItemType.FOUND,
                "Electronics",
                "Math Hall 101",
                LocalDate.now(),
                "finder@campus.edu"
        );
        ItemDto.Response foundItem = itemService.createItem(foundReq, null, testFinder.getUsername());

        // Admin intakes the found calculator into storage
        itemService.receiveItem(
                foundItem.getId(),
                new ItemDto.ReceiveRequest(testFinder.getFullName(), "GOOD", "Math Dept Office Locker 1", "Found in room 101"),
                admin.getUsername(),
                true
        );

        // 1. Submit claim with insufficient/empty proof narrative ("mine")
        ClaimDto.CreateRequest weakClaimReq = new ClaimDto.CreateRequest(
                foundItem.getId(),
                "mine"
        );
        ClaimDto.Response weakClaim = claimService.createClaim(weakClaimReq, null, testUser.getUsername());
        assertEquals(com.campusfind.entity.ClaimStatus.PENDING, weakClaim.getStatus());

        // 2. Reject review without verification notes
        assertThrows(IllegalArgumentException.class, () -> {
            claimService.reviewClaim(weakClaim.getId(), new ClaimDto.ReviewRequest(com.campusfind.entity.ClaimStatus.APPROVED, "   "), admin.getUsername(), true);
        });

        // 3. Admin attempting to approve claim with insufficient evidence must be rejected with IllegalStateException
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> {
            claimService.reviewClaim(weakClaim.getId(), new ClaimDto.ReviewRequest(com.campusfind.entity.ClaimStatus.APPROVED, "Approving without real evidence"), admin.getUsername(), true);
        });
        assertTrue(ex.getMessage().contains("insufficient"));

        // 4. Verify claim remains PENDING in database
        var claimInDb = claimRepository.findById(weakClaim.getId()).orElseThrow();
        assertEquals(com.campusfind.entity.ClaimStatus.PENDING, claimInDb.getStatus(), "Claim MUST remain PENDING if evidence is insufficient!");

        // 5. Update claim proof description to valid substantial proof
        claimInDb.setProofDescription("Back battery lid has sticker with initials TU and equation written in silver ink");
        claimRepository.save(claimInDb);

        // 6. Now approval with notes succeeds
        ClaimDto.Response approved = claimService.reviewClaim(
                weakClaim.getId(),
                new ClaimDto.ReviewRequest(com.campusfind.entity.ClaimStatus.APPROVED, "Verified initials on battery cover with student ID card."),
                admin.getUsername(),
                true
        );
        assertEquals(com.campusfind.entity.ClaimStatus.APPROVED, approved.getStatus());
        assertEquals("Verified initials on battery cover with student ID card.", approved.getReviewNotes());
    }

    @Test
    void testCustodyAuditTrailDisputedClaimsAndCollectionEnforcement() {
        User admin = userRepository.save(User.builder()
                .username("testadmin_custody_" + System.currentTimeMillis())
                .email("admin_custody_" + System.currentTimeMillis() + "@campus.edu")
                .password(passwordEncoder.encode("secret123"))
                .fullName("Campus Security Officer Davis")
                .role(Role.ROLE_ADMIN)
                .active(true)
                .build());

        User claimantTwo = userRepository.save(User.builder()
                .username("claimant2_" + System.currentTimeMillis())
                .email("claimant2_" + System.currentTimeMillis() + "@campus.edu")
                .password(passwordEncoder.encode("secret123"))
                .fullName("Sarah Connor")
                .role(Role.ROLE_USER)
                .active(true)
                .build());

        // 1. Report found backpack
        ItemDto.CreateRequest foundReq = new ItemDto.CreateRequest(
                "North Face Borealis Backpack Black",
                "Found by library turnstile at 5:15 PM with textbooks inside.",
                ItemType.FOUND,
                "Bags",
                "Library 1st Floor Turnstiles",
                LocalDate.now(),
                "guard@campus.edu"
        );
        ItemDto.Response reportedItem = itemService.createItem(foundReq, null, testFinder.getUsername());
        assertEquals("REPORTED", reportedItem.getCustodyStatus());

        // 2. Admin physical intake via receiveItem: record condition, secure storage location, and log note
        ItemDto.ReceiveRequest receiveReq = new ItemDto.ReceiveRequest(
                "Library Desk Student Assistant",
                "GOOD",
                "Campus Security Vault - Locker 4C",
                "Received from library desk. Logged into Vault Locker 4C."
        );
        ItemDto.Response storedItem = itemService.receiveItem(reportedItem.getId(), receiveReq, admin.getUsername(), true);
        assertEquals("GOOD", storedItem.getItemCondition());
        assertEquals("Campus Security Vault - Locker 4C", storedItem.getStorageLocation());
        assertEquals("IN_STORAGE", storedItem.getCustodyStatus());
        assertNotNull(storedItem.getCustodyLog());
        assertTrue(storedItem.getCustodyLog().contains("Locker 4C"));

        // 3. First student submits claim with Student ID
        ClaimDto.CreateRequest claim1Req = new ClaimDto.CreateRequest(
                storedItem.getId(),
                "Contains my CS101 binder with name John on the front cover.",
                "STU-8871"
        );
        ClaimDto.Response claim1 = claimService.createClaim(claim1Req, null, testUser.getUsername());
        assertFalse(claim1.getIsDisputed());
        assertEquals("STU-8871", claim1.getStudentIdNumber());

        // 4. Second student submits competing claim for the same backpack -> Triggers Disputed Claim status!
        ClaimDto.CreateRequest claim2Req = new ClaimDto.CreateRequest(
                storedItem.getId(),
                "Black backpack with my water bottle and spiral notebook.",
                "STU-9922"
        );
        ClaimDto.Response claim2 = claimService.createClaim(claim2Req, null, claimantTwo.getUsername());
        assertTrue(claim2.getIsDisputed(), "Multiple competing claims MUST be flagged as disputed!");

        // Refresh claim 1 from DB - it should also now be flagged as disputed
        var claim1InDb = claimRepository.findById(claim1.getId()).orElseThrow();
        assertTrue(claim1InDb.getIsDisputed(), "Original claim must also be marked disputed when a competing claim arrives!");

        // 5. Admin verifies ownership proof for claim 1 and approves it with notes
        ClaimDto.Response approvedClaim = claimService.reviewClaim(
                claim1.getId(),
                new ClaimDto.ReviewRequest(com.campusfind.entity.ClaimStatus.APPROVED, "Inspected backpack in Vault 4C. CS101 binder confirmed with John's name matching student ID STU-8871."),
                admin.getUsername(),
                true
        );
        assertEquals(com.campusfind.entity.ClaimStatus.APPROVED, approvedClaim.getStatus());

        // Competing claim 2 should be rejected automatically
        var claim2InDb = claimRepository.findById(claim2.getId()).orElseThrow();
        assertEquals(com.campusfind.entity.ClaimStatus.REJECTED, claim2InDb.getStatus());

        // 6. Attempt handover without claimant collection acknowledgement -> MUST fail
        ClaimDto.HandoverRequest invalidHandover = new ClaimDto.HandoverRequest("STU-8871", true, "", "Notes");
        IllegalStateException ackEx = assertThrows(IllegalStateException.class, () -> {
            claimService.confirmHandover(claim1.getId(), invalidHandover, admin.getUsername(), true);
        });
        assertTrue(ackEx.getMessage().contains("acknowledgement is required"));

        // 7. Attempt handover without identity verification -> MUST fail
        ClaimDto.HandoverRequest noIdHandover = new ClaimDto.HandoverRequest("STU-8871", false, "I received my item", "Notes");
        IllegalStateException idEx = assertThrows(IllegalStateException.class, () -> {
            claimService.confirmHandover(claim1.getId(), noIdHandover, admin.getUsername(), true);
        });
        assertTrue(idEx.getMessage().contains("Student identity must be verified"));

        // 8. Legitimate handover with verified identity and student collection acknowledgement
        ClaimDto.HandoverRequest validHandover = new ClaimDto.HandoverRequest(
                "STU-8871",
                true,
                "I acknowledge receipt of my North Face backpack with all contents intact.",
                "Handover conducted at Security Central Office desk."
        );
        ClaimDto.Response completedClaim = claimService.confirmHandover(claim1.getId(), validHandover, admin.getUsername(), true);
        assertTrue(completedClaim.getVerifiedIdentity());
        assertEquals("STU-8871", completedClaim.getStudentIdNumber());
        assertEquals("I acknowledge receipt of my North Face backpack with all contents intact.", completedClaim.getCollectionAcknowledgment());

        // 9. Verify Item status is now RECOVERED and custody log has full history
        var finalItem = itemRepository.findById(storedItem.getId()).orElseThrow();
        assertEquals(ItemStatus.RECOVERED, finalItem.getStatus());
        assertEquals("HANDED_OVER", finalItem.getCustodyStatus());
        assertTrue(finalItem.getCustodyLog().contains("CUSTODY TRANSFERRED"));
        assertTrue(finalItem.getCustodyLog().contains("I acknowledge receipt of my North Face backpack"));
    }
}
