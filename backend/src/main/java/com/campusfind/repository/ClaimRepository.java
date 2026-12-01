package com.campusfind.repository;

import com.campusfind.entity.Claim;
import com.campusfind.entity.ClaimStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ClaimRepository extends JpaRepository<Claim, Long> {

    List<Claim> findByClaimantIdOrderByCreatedAtDesc(Long claimantId);

    List<Claim> findByItemIdOrderByCreatedAtDesc(Long itemId);

    List<Claim> findByStatusOrderByCreatedAtDesc(ClaimStatus status);

    boolean existsByItemIdAndClaimantIdAndStatus(Long itemId, Long claimantId, ClaimStatus status);

    boolean existsByItemIdAndStatus(Long itemId, ClaimStatus status);

    void deleteByItemId(Long itemId);

    long countByStatus(ClaimStatus status);
}
