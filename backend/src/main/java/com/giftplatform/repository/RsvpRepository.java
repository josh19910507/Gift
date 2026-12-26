package com.giftplatform.repository;

import com.giftplatform.entity.Rsvp;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface RsvpRepository extends JpaRepository<Rsvp, Long> {
    List<Rsvp> findByEventIdOrderByCreatedAtAsc(Long eventId);
    void deleteByEventId(Long eventId);
}
