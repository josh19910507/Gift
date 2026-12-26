package com.giftplatform.controller;

import com.giftplatform.config.AuthInterceptor;
import com.giftplatform.dto.Dtos.*;
import com.giftplatform.entity.Gift;
import com.giftplatform.entity.User;
import com.giftplatform.entity.WishlistItem;
import com.giftplatform.repository.GiftRepository;
import com.giftplatform.repository.UserRepository;
import com.giftplatform.repository.WishlistItemRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@Transactional
@RequestMapping("/api/gifts")
public class GiftController {
    private final GiftRepository gifts;
    private final WishlistItemRepository items;
    private final UserRepository users;

    public GiftController(GiftRepository gifts, WishlistItemRepository items, UserRepository users) {
        this.gifts = gifts;
        this.items = items;
        this.users = users;
    }

    /** 認領並送禮（可匿名） */
    @PostMapping("/send/{itemId}")
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    public SentGiftView send(@PathVariable Long itemId, @Valid @RequestBody SendGiftRequest req,
                             HttpServletRequest request) {
        Long senderId = currentUserId(request);
        WishlistItem item = items.findById(itemId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "找不到這個心願"));
        if (item.getOwner().getId().equals(senderId)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "不能送禮給自己");
        }
        if (item.getStatus() != WishlistItem.Status.OPEN) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "這個心願已經被認領了");
        }
        User sender = users.findById(senderId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "請先登入"));
        item.setStatus(WishlistItem.Status.CLAIMED);
        items.save(item);
        Gift gift = gifts.save(new Gift(item, sender, req.anonymous(), req.message()));
        return SentGiftView.of(gift);
    }

    @GetMapping("/sent")
    public List<SentGiftView> sent(HttpServletRequest request) {
        return gifts.findBySenderIdOrderByCreatedAtDesc(currentUserId(request))
                .stream().map(SentGiftView::of).toList();
    }

    @GetMapping("/received")
    public List<ReceivedGiftView> received(HttpServletRequest request) {
        return gifts.findByWishlistItemOwnerIdOrderByCreatedAtDesc(currentUserId(request))
                .stream().map(ReceivedGiftView::of).toList();
    }

    /** 收禮者確認收到 */
    @PostMapping("/{giftId}/received")
    @Transactional
    public ReceivedGiftView markReceived(@PathVariable Long giftId, HttpServletRequest request) {
        Gift gift = gifts.findById(giftId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "找不到這份禮物"));
        if (!gift.getWishlistItem().getOwner().getId().equals(currentUserId(request))) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "只有收禮者可以確認收到");
        }
        gift.setStatus(Gift.Status.RECEIVED);
        gift.getWishlistItem().setStatus(WishlistItem.Status.FULFILLED);
        items.save(gift.getWishlistItem());
        return ReceivedGiftView.of(gifts.save(gift));
    }

    private Long currentUserId(HttpServletRequest request) {
        return (Long) request.getAttribute(AuthInterceptor.USER_ID_ATTRIBUTE);
    }
}
