package com.giftplatform.repository;

import com.giftplatform.entity.WishlistItem;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface WishlistItemRepository extends JpaRepository<WishlistItem, Long> {
    List<WishlistItem> findByStatusOrderByCreatedAtDesc(WishlistItem.Status status);
    List<WishlistItem> findByOwnerIdOrderByCreatedAtDesc(Long ownerId);
}
