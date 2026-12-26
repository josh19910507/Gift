package com.giftplatform.controller;

import com.giftplatform.config.AuthInterceptor;
import com.giftplatform.dto.Dtos.*;
import com.giftplatform.entity.HousewarmingEvent;
import com.giftplatform.entity.Rsvp;
import com.giftplatform.entity.User;
import com.giftplatform.entity.WishlistItem;
import com.giftplatform.repository.HousewarmingEventRepository;
import com.giftplatform.repository.RsvpRepository;
import com.giftplatform.repository.UserRepository;
import com.giftplatform.repository.WishlistItemRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.security.SecureRandom;
import java.time.LocalDate;
import java.util.List;

@RestController
@Transactional
@RequestMapping("/api/events")
public class EventController {
    private static final String CODE_CHARS = "abcdefghjkmnpqrstuvwxyz23456789";
    private final HousewarmingEventRepository events;
    private final RsvpRepository rsvps;
    private final UserRepository users;
    private final WishlistItemRepository items;
    private final SecureRandom random = new SecureRandom();

    public EventController(HousewarmingEventRepository events, RsvpRepository rsvps,
                           UserRepository users, WishlistItemRepository items) {
        this.events = events;
        this.rsvps = rsvps;
        this.users = users;
        this.items = items;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EventView create(@Valid @RequestBody EventRequest req, HttpServletRequest request) {
        User host = users.findById(currentUserId(request))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "請先登入"));
        HousewarmingEvent event = events.save(new HousewarmingEvent(host, newCode(), req.title().trim(),
                req.eventDate(), blankToNull(req.eventTime()), blankToNull(req.location()),
                blankToNull(req.description()), blankToNull(req.rsvpDeadline())));
        return EventView.of(event, List.of());
    }

    @GetMapping("/mine")
    public List<EventView> mine(HttpServletRequest request) {
        return events.findByHostIdOrderByCreatedAtDesc(currentUserId(request)).stream()
                .map(e -> EventView.of(e, rsvps.findByEventIdOrderByCreatedAtAsc(e.getId())))
                .toList();
    }

    @GetMapping("/{id}/rsvps")
    public List<RsvpView> rsvpList(@PathVariable Long id, HttpServletRequest request) {
        ownedEvent(id, request);
        return rsvps.findByEventIdOrderByCreatedAtAsc(id).stream().map(RsvpView::of).toList();
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id, HttpServletRequest request) {
        HousewarmingEvent event = ownedEvent(id, request);
        rsvps.deleteByEventId(id);
        events.delete(event);
    }

    /** 公開邀請頁：免登入，含主辦人開放中的心願清單 */
    @GetMapping("/public/{code}")
    public EventPublicView publicView(@PathVariable String code) {
        HousewarmingEvent event = byCode(code);
        List<ItemView> wishlist = items.findByOwnerIdOrderByCreatedAtDesc(event.getHost().getId()).stream()
                .filter(i -> i.getStatus() == WishlistItem.Status.OPEN)
                .map(ItemView::of).toList();
        return EventPublicView.of(event, wishlist);
    }

    /** 公開 RSVP：免登入 */
    @PostMapping("/public/{code}/rsvp")
    @ResponseStatus(HttpStatus.CREATED)
    public RsvpView rsvp(@PathVariable String code, @Valid @RequestBody RsvpRequest req) {
        HousewarmingEvent event = byCode(code);
        if (event.getRsvpDeadline() != null
                && LocalDate.now().isAfter(LocalDate.parse(event.getRsvpDeadline()))) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "回覆期限已過，請直接聯絡主辦人");
        }
        int headcount = req.attending() ? req.headcount() : 0;
        Rsvp saved = rsvps.save(new Rsvp(event, req.guestName().trim(), req.attending(), headcount,
                blankToNull(req.dietary()), blankToNull(req.message())));
        return RsvpView.of(saved);
    }

    private HousewarmingEvent byCode(String code) {
        return events.findByCode(code)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "找不到這個邀請，連結可能有誤"));
    }

    private HousewarmingEvent ownedEvent(Long id, HttpServletRequest request) {
        HousewarmingEvent event = events.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "找不到這個活動"));
        if (!event.getHost().getId().equals(currentUserId(request))) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "只能管理自己的活動");
        }
        return event;
    }

    private String newCode() {
        String code;
        do {
            StringBuilder sb = new StringBuilder(8);
            for (int i = 0; i < 8; i++) sb.append(CODE_CHARS.charAt(random.nextInt(CODE_CHARS.length())));
            code = sb.toString();
        } while (events.existsByCode(code));
        return code;
    }

    private String blankToNull(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }

    private Long currentUserId(HttpServletRequest request) {
        return (Long) request.getAttribute(AuthInterceptor.USER_ID_ATTRIBUTE);
    }
}
