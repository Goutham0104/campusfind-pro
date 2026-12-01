package com.campusfind.controller;

import com.campusfind.dto.ItemDto;
import com.campusfind.entity.ItemStatus;
import com.campusfind.entity.ItemType;
import com.campusfind.service.ItemService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/items")
public class ItemController {

    private final ItemService itemService;

    public ItemController(ItemService itemService) {
        this.itemService = itemService;
    }

    @GetMapping
    public ResponseEntity<Page<ItemDto.Response>> getItems(
            @RequestParam(required = false) ItemType type,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) ItemStatus status,
            @RequestParam(required = false) String query,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String direction
    ) {
        Sort sort = direction.equalsIgnoreCase("asc") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);
        return ResponseEntity.ok(itemService.getItems(type, category, status, query, pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ItemDto.Response> getItemById(@PathVariable Long id) {
        return ResponseEntity.ok(itemService.getItemById(id));
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ItemDto.Response> createItem(
            @RequestParam("title") String title,
            @RequestParam("description") String description,
            @RequestParam("type") ItemType type,
            @RequestParam("category") String category,
            @RequestParam("location") String location,
            @RequestParam("incidentDate") String incidentDate,
            @RequestParam(value = "contactInfo", required = false) String contactInfo,
            @RequestPart(value = "image", required = false) MultipartFile image,
            Authentication authentication
    ) {
        ItemDto.CreateRequest request = new ItemDto.CreateRequest(
                title,
                description,
                type,
                category,
                location,
                LocalDate.parse(incidentDate),
                contactInfo
        );

        ItemDto.Response created = itemService.createItem(request, image, authentication.getName());
        return ResponseEntity.ok(created);
    }

    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ItemDto.Response> updateItem(
            @PathVariable Long id,
            @RequestParam(value = "title", required = false) String title,
            @RequestParam(value = "description", required = false) String description,
            @RequestParam(value = "category", required = false) String category,
            @RequestParam(value = "location", required = false) String location,
            @RequestParam(value = "incidentDate", required = false) String incidentDate,
            @RequestParam(value = "status", required = false) ItemStatus status,
            @RequestParam(value = "contactInfo", required = false) String contactInfo,
            @RequestParam(value = "itemCondition", required = false) String itemCondition,
            @RequestParam(value = "storageLocation", required = false) String storageLocation,
            @RequestParam(value = "custodyStatus", required = false) String custodyStatus,
            @RequestParam(value = "custodyLogNote", required = false) String custodyLogNote,
            @RequestPart(value = "image", required = false) MultipartFile image,
            Authentication authentication
    ) {
        ItemDto.UpdateRequest request = new ItemDto.UpdateRequest();
        if (title != null) request.setTitle(title);
        if (description != null) request.setDescription(description);
        if (category != null) request.setCategory(category);
        if (location != null) request.setLocation(location);
        if (incidentDate != null) request.setIncidentDate(LocalDate.parse(incidentDate));
        if (status != null) request.setStatus(status);
        if (contactInfo != null) request.setContactInfo(contactInfo);
        if (itemCondition != null) request.setItemCondition(itemCondition);
        if (storageLocation != null) request.setStorageLocation(storageLocation);
        if (custodyStatus != null) request.setCustodyStatus(custodyStatus);
        if (custodyLogNote != null) request.setCustodyLogNote(custodyLogNote);

        boolean isAdmin = authentication.getAuthorities().contains(new SimpleGrantedAuthority("ROLE_ADMIN"));
        ItemDto.Response updated = itemService.updateItem(id, request, image, authentication.getName(), isAdmin);
        return ResponseEntity.ok(updated);
    }

    @PutMapping("/{id}/receive")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ItemDto.Response> receiveItem(
            @PathVariable Long id,
            @RequestBody(required = false) ItemDto.ReceiveRequest request,
            Authentication authentication
    ) {
        boolean isAdmin = authentication.getAuthorities().contains(new SimpleGrantedAuthority("ROLE_ADMIN"));
        ItemDto.Response received = itemService.receiveItem(id, request, authentication.getName(), isAdmin);
        return ResponseEntity.ok(received);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<?> deleteItem(@PathVariable Long id, Authentication authentication) {
        boolean isAdmin = authentication.getAuthorities().contains(new SimpleGrantedAuthority("ROLE_ADMIN"));
        itemService.deleteItem(id, authentication.getName(), isAdmin);
        return ResponseEntity.ok(Map.of("message", "Item deleted successfully"));
    }

    @GetMapping("/my-items")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<ItemDto.Response>> getMyItems(Authentication authentication) {
        return ResponseEntity.ok(itemService.getMyItems(authentication.getName()));
    }

    @GetMapping("/{id}/matches")
    public ResponseEntity<List<ItemDto.MatchResult>> getItemMatches(@PathVariable Long id) {
        return ResponseEntity.ok(itemService.getMatchesForItem(id));
    }
}
