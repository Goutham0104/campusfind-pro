package com.campusfind.repository;

import com.campusfind.entity.Item;
import com.campusfind.entity.ItemStatus;
import com.campusfind.entity.ItemType;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ItemRepository extends JpaRepository<Item, Long> {

    @Query("SELECT i FROM Item i WHERE " +
           "(:type IS NULL OR i.type = :type) AND " +
           "(:category IS NULL OR LOWER(i.category) = LOWER(CAST(:category AS string))) AND " +
           "(:status IS NULL OR i.status = :status) AND " +
           "(:query IS NULL OR :query = '' OR " +
           " LOWER(i.title) LIKE LOWER(CONCAT('%', CAST(:query AS string), '%')) OR " +
           " LOWER(i.description) LIKE LOWER(CONCAT('%', CAST(:query AS string), '%')) OR " +
           " LOWER(i.location) LIKE LOWER(CONCAT('%', CAST(:query AS string), '%')))")
    Page<Item> findItemsWithFilters(
            @Param("type") ItemType type,
            @Param("category") String category,
            @Param("status") ItemStatus status,
            @Param("query") String query,
            Pageable pageable
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT i FROM Item i WHERE i.id = :id")
    Optional<Item> findByIdWithLock(@Param("id") Long id);

    List<Item> findByReporterIdOrderByCreatedAtDesc(Long reporterId);

    List<Item> findByTypeAndStatus(ItemType type, ItemStatus status);

    long countByType(ItemType type);

    long countByStatus(ItemStatus status);
}
