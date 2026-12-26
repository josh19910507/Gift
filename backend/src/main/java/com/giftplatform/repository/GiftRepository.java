package com.giftplatform.repository;

import com.giftplatform.entity.Gift;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface GiftRepository extends JpaRepository<Gift, Long> {
    List<Gift> findBySenderIdOrderByCreatedAtDesc(Long senderId);
    List<Gift> findByWishlistItemOwnerIdOrderByCreatedAtDesc(Long ownerId);
    Optional<Gift> findByWishlistItemId(Long wishlistItemId);
}
