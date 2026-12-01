package com.campusfind.service;

import com.campusfind.dto.DashboardStatsDto;
import com.campusfind.entity.Item;
import com.campusfind.entity.ItemStatus;
import com.campusfind.entity.ItemType;
import com.campusfind.repository.ClaimRepository;
import com.campusfind.repository.ItemRepository;
import com.campusfind.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.stream.Collectors;

@Service
public class DashboardService {

    private final ItemRepository itemRepository;
    private final ClaimRepository claimRepository;
    private final UserRepository userRepository;

    public DashboardService(ItemRepository itemRepository, ClaimRepository claimRepository, UserRepository userRepository) {
        this.itemRepository = itemRepository;
        this.claimRepository = claimRepository;
        this.userRepository = userRepository;
    }

    public DashboardStatsDto getStats() {
        long totalItems = itemRepository.count();
        long totalLost = itemRepository.countByType(ItemType.LOST);
        long totalFound = itemRepository.countByType(ItemType.FOUND);
        long totalRecovered = itemRepository.countByStatus(ItemStatus.RECOVERED);
        long pendingClaims = claimRepository.countByStatus(com.campusfind.entity.ClaimStatus.PENDING);
        long totalUsers = userRepository.count();

        Map<String, Long> categoryDistribution = itemRepository.findAll().stream()
                .collect(Collectors.groupingBy(Item::getCategory, Collectors.counting()));

        return DashboardStatsDto.builder()
                .totalItems(totalItems)
                .totalLost(totalLost)
                .totalFound(totalFound)
                .totalRecovered(totalRecovered)
                .pendingClaims(pendingClaims)
                .totalUsers(totalUsers)
                .categoryDistribution(categoryDistribution)
                .build();
    }
}
