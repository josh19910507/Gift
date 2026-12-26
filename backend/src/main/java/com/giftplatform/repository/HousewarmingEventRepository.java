package com.giftplatform.repository;

import com.giftplatform.entity.HousewarmingEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface HousewarmingEventRepository extends JpaRepository<HousewarmingEvent, Long> {
    Optional<HousewarmingEvent> findByCode(String code);
    boolean existsByCode(String code);
    List<HousewarmingEvent> findByHostIdOrderByCreatedAtDesc(Long hostId);
}
