package com.campusfind.service;

import com.campusfind.dto.ItemDto;
import com.campusfind.entity.*;
import com.campusfind.repository.ClaimRepository;
import com.campusfind.repository.ItemRepository;
import com.campusfind.repository.NotificationRepository;
import com.campusfind.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class ItemService {

    private final ItemRepository itemRepository;
    private final UserRepository userRepository;
    private final StorageProvider fileStorageService;
    private final NotificationService notificationService;
    private final MatchingService matchingService;
    private final ClaimRepository claimRepository;
    private final NotificationRepository notificationRepository;

    public ItemService(ItemRepository itemRepository,
                       UserRepository userRepository,
                       StorageProvider fileStorageService,
                       NotificationService notificationService,
                       MatchingService matchingService,
                       ClaimRepository claimRepository,
                       NotificationRepository notificationRepository) {
        this.itemRepository = itemRepository;
        this.userRepository = userRepository;
        this.fileStorageService = fileStorageService;
        this.notificationService = notificationService;
        this.matchingService = matchingService;
        this.claimRepository = claimRepository;
        this.notificationRepository = notificationRepository;
    }

    @Transactional
    public ItemDto.Response createItem(ItemDto.CreateRequest request, MultipartFile image, String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        String imageUrl = null;
        if (image != null && !image.isEmpty()) {
            imageUrl = fileStorageService.storeFile(image);
        }

        Item item = Item.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .type(request.getType())
                .category(request.getCategory())
                .location(request.getLocation())
                .incidentDate(request.getIncidentDate())
                .contactInfo(request.getContactInfo() != null && !request.getContactInfo().isBlank() ? request.getContactInfo() : user.getEmail())
                .imageUrl(imageUrl)
                .status(ItemStatus.OPEN)
                .reporter(user)
                .build();

        Item saved = itemRepository.save(item);

        checkAndNotifyMatches(saved);

        return mapToDto(saved);
    }

    public Page<ItemDto.Response> getItems(ItemType type, String category, ItemStatus status, String query, Pageable pageable) {
        return itemRepository.findItemsWithFilters(type, category, status, query, pageable)
                .map(this::mapToDto);
    }

    public ItemDto.Response getItemById(Long id) {
        Item item = itemRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Item not found with id: " + id));
        return mapToDto(item);
    }

    public Item getItemEntity(Long id) {
        return itemRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Item not found with id: " + id));
    }

    public List<ItemDto.Response> getMyItems(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        return itemRepository.findByReporterIdOrderByCreatedAtDesc(user.getId())
                .stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public ItemDto.Response updateItem(Long id, ItemDto.UpdateRequest request, MultipartFile image, String username, boolean isAdmin) {
        Item item = itemRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Item not found with id: " + id));

        if (!isAdmin && !item.getReporter().getUsername().equals(username)) {
            throw new SecurityException("You do not have permission to edit this item");
        }

        if (request.getTitle() != null && !request.getTitle().isBlank()) item.setTitle(request.getTitle());
        if (request.getDescription() != null && !request.getDescription().isBlank()) item.setDescription(request.getDescription());
        if (request.getCategory() != null && !request.getCategory().isBlank()) item.setCategory(request.getCategory());
        if (request.getLocation() != null && !request.getLocation().isBlank()) item.setLocation(request.getLocation());
        if (request.getIncidentDate() != null) item.setIncidentDate(request.getIncidentDate());
        if (isAdmin && request.getStatus() != null) item.setStatus(request.getStatus());
        if (request.getContactInfo() != null) item.setContactInfo(request.getContactInfo());

        // Custody, Condition, and Storage updates (Admin privileged)
        if (isAdmin) {
            User adminUser = userRepository.findByUsername(username).orElse(null);
            if (request.getItemCondition() != null && !request.getItemCondition().isBlank()) {
                item.setItemCondition(request.getItemCondition());
            }
            if (request.getStorageLocation() != null && !request.getStorageLocation().isBlank()) {
                item.setStorageLocation(request.getStorageLocation());
            }
            if (request.getCustodyStatus() != null && !request.getCustodyStatus().isBlank()) {
                item.setCustodyStatus(request.getCustodyStatus());
            }
            if (item.getPhysicalIntakeAt() == null && ("IN_STORAGE".equals(request.getCustodyStatus()) || "RECEIVED_BY_ADMIN".equals(request.getCustodyStatus()))) {
                item.setPhysicalIntakeAt(LocalDateTime.now());
                if (adminUser != null) {
                    item.setIntakeAdmin(adminUser);
                }
            }
            if (request.getCustodyLogNote() != null && !request.getCustodyLogNote().isBlank()) {
                String timestamp = LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
                String adminName = adminUser != null ? adminUser.getFullName() : username;
                String logEntry = "[" + timestamp + " - " + adminName + "] " + request.getCustodyLogNote().trim();
                item.setCustodyLog(item.getCustodyLog() != null ? item.getCustodyLog() + "\n" + logEntry : logEntry);
            }
        }

        if (image != null && !image.isEmpty()) {
            String imageUrl = fileStorageService.storeFile(image);
            item.setImageUrl(imageUrl);
        }

        return mapToDto(itemRepository.save(item));
    }

    @Transactional
    public ItemDto.Response receiveItem(Long id, ItemDto.ReceiveRequest request, String adminUsername, boolean isAdmin) {
        if (!isAdmin) {
            throw new SecurityException("Only campus administrators can perform physical intake of reported items.");
        }

        Item item = itemRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Item not found with id: " + id));

        if (item.getType() != ItemType.FOUND) {
            throw new IllegalStateException("Only FOUND items can undergo physical receipt intake.");
        }

        if (item.getStatus() == ItemStatus.RECOVERED || item.getStatus() == ItemStatus.CLOSED) {
            throw new IllegalStateException("Cannot receive an item that is already recovered or closed.");
        }

        User adminUser = userRepository.findByUsername(adminUsername)
                .orElseThrow(() -> new IllegalArgumentException("Admin user not found"));

        String condition = (request != null && request.getItemCondition() != null && !request.getItemCondition().isBlank())
                ? request.getItemCondition().trim()
                : "GOOD";

        String storage = (request != null && request.getStorageLocation() != null && !request.getStorageLocation().isBlank())
                ? request.getStorageLocation().trim()
                : "Campus Security Office";

        String receivedFrom = (request != null && request.getReceivedFrom() != null && !request.getReceivedFrom().isBlank())
                ? request.getReceivedFrom().trim()
                : item.getReporter().getFullName();

        String notes = (request != null && request.getIntakeNotes() != null && !request.getIntakeNotes().isBlank())
                ? request.getIntakeNotes().trim()
                : "Physical custody received and logged into storage.";

        LocalDateTime now = LocalDateTime.now();
        item.setPhysicalIntakeAt(now);
        item.setIntakeAdmin(adminUser);
        item.setItemCondition(condition);
        item.setStorageLocation(storage);
        item.setCustodyStatus("IN_STORAGE");

        String timestamp = now.format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
        String entry = "[" + timestamp + " - " + adminUser.getFullName() + "] ADMIN PHYSICAL RECEIPT: Received from "
                + receivedFrom + " | Condition: " + condition + " | Storage: " + storage + " | Notes: " + notes;

        item.setCustodyLog(item.getCustodyLog() != null ? item.getCustodyLog() + "\n" + entry : entry);

        return mapToDto(itemRepository.save(item));
    }

    @Transactional
    public void deleteItem(Long id, String username, boolean isAdmin) {
        Item item = itemRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Item not found with id: " + id));

        // 1. Role and ownership check: Only report owner or administrator can delete
        if (!isAdmin && !item.getReporter().getUsername().equals(username)) {
            throw new SecurityException("You do not have permission to delete this report");
        }

        // 2. Prevent deletion when recovery records or resolved items could be affected
        if (item.getStatus() == ItemStatus.RECOVERED || item.getStatus() == ItemStatus.CLOSED) {
            throw new IllegalStateException("Cannot delete an item that has already been recovered or closed");
        }

        // 3. Prevent deletion when pending claims or approved claims could be affected
        if (item.getStatus() == ItemStatus.CLAIM_PENDING || claimRepository.existsByItemIdAndStatus(id, ClaimStatus.PENDING)) {
            throw new IllegalStateException("Cannot delete a report with pending claims under review");
        }

        if (claimRepository.existsByItemIdAndStatus(id, ClaimStatus.APPROVED)) {
            throw new IllegalStateException("Cannot delete a report with approved ownership claims or recovery records");
        }

        // 4. Safely handle linked notifications
        notificationRepository.deleteByRelatedItemId(id);

        // 5. Safely handle linked inactive claims (e.g. rejected claims)
        claimRepository.deleteByItemId(id);

        // 6. Clean up stored image file if exists
        if (item.getImageUrl() != null) {
            fileStorageService.deleteFile(item.getImageUrl());
        }

        // 7. Delete report entity
        itemRepository.delete(item);
    }

    public List<ItemDto.MatchResult> getMatchesForItem(Long id) {
        Item sourceItem = itemRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Item not found with id: " + id));

        ItemType candidateType = (sourceItem.getType() == ItemType.LOST) ? ItemType.FOUND : ItemType.LOST;
        List<Item> candidates = itemRepository.findByTypeAndStatus(candidateType, ItemStatus.OPEN);

        return matchingService.findMatches(sourceItem, candidates, this);
    }

    private void checkAndNotifyMatches(Item newItem) {
        try {
            ItemType candidateType = (newItem.getType() == ItemType.LOST) ? ItemType.FOUND : ItemType.LOST;
            List<Item> candidates = itemRepository.findByTypeAndStatus(candidateType, ItemStatus.OPEN);
            List<ItemDto.MatchResult> matches = matchingService.findMatches(newItem, candidates, this);

            for (ItemDto.MatchResult match : matches) {
                if (match.getMatchScore() >= 50.0) {
                    Long otherReporterId = match.getItem().getReporterId();
                    boolean isDifferentReporter = !Objects.equals(otherReporterId, newItem.getReporter().getId());

                    if (isDifferentReporter) {
                        User otherReporter = userRepository.findById(otherReporterId).orElse(null);
                        if (otherReporter != null) {
                            notificationService.createNotification(
                                    otherReporter,
                                    "Potential Match Detected (" + Math.round(match.getMatchScore()) + "%)",
                                    "A new " + newItem.getType() + " report '" + newItem.getTitle() + "' matches your item '" + match.getItem().getTitle() + "'. Reason: " + match.getMatchReason(),
                                    "MATCH_ALERT",
                                    newItem.getId(),
                                    null
                            );
                        }
                    }

                    notificationService.createNotification(
                            newItem.getReporter(),
                            "Potential Match Found (" + Math.round(match.getMatchScore()) + "%)",
                            "An existing " + match.getItem().getType() + " item '" + match.getItem().getTitle() + "' matches your report! Reason: " + match.getMatchReason(),
                            "MATCH_ALERT",
                            match.getItem().getId(),
                            null
                    );
                }
            }
        } catch (Exception e) {
            // Non-blocking notification error
        }
    }

    public ItemDto.Response mapToDto(Item item) {
        return ItemDto.Response.builder()
                .id(item.getId())
                .title(item.getTitle())
                .description(item.getDescription())
                .type(item.getType())
                .category(item.getCategory())
                .location(item.getLocation())
                .incidentDate(item.getIncidentDate())
                .status(item.getStatus())
                .imageUrl(item.getImageUrl())
                .contactInfo(item.getContactInfo())
                .itemCondition(item.getItemCondition())
                .storageLocation(item.getStorageLocation())
                .custodyStatus(item.getCustodyStatus())
                .custodyLog(item.getCustodyLog())
                .intakeAdminName(item.getIntakeAdmin() != null ? item.getIntakeAdmin().getFullName() : null)
                .physicalIntakeAt(item.getPhysicalIntakeAt())
                .reporterId(item.getReporter().getId())
                .reporterName(item.getReporter().getFullName())
                .reporterEmail(item.getReporter().getEmail())
                .createdAt(item.getCreatedAt())
                .updatedAt(item.getUpdatedAt())
                .build();
    }
}
