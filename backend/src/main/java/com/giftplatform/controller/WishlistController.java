package com.giftplatform.controller;

import com.giftplatform.config.AuthInterceptor;
import com.giftplatform.dto.Dtos.*;
import com.giftplatform.entity.User;
import com.giftplatform.entity.WishlistItem;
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
@RequestMapping("/api/items")
public class WishlistController {
    private final WishlistItemRepository items;
    private final UserRepository users;

    public WishlistController(WishlistItemRepository items, UserRepository users) {
        this.items = items;
        this.users = users;
    }

    /** 公開瀏覽：所有開放中的心願 */
    @GetMapping("/browse")
    public List<ItemView> browse() {
        return items.findByStatusOrderByCreatedAtDesc(WishlistItem.Status.OPEN)
                .stream().map(ItemView::of).toList();
    }

    @GetMapping("/mine")
    public List<ItemView> mine(HttpServletRequest request) {
        return items.findByOwnerIdOrderByCreatedAtDesc(currentUserId(request))
                .stream().map(ItemView::of).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ItemView create(@Valid @RequestBody ItemRequest req, HttpServletRequest request) {
        User owner = users.findById(currentUserId(request))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "請先登入"));
        WishlistItem item = items.save(new WishlistItem(owner, req.title().trim(), req.description(),
                req.priceRange(), req.productUrl(), req.occasion()));
        return ItemView.of(item);
    }

    @PutMapping("/{id}")
    public ItemView update(@PathVariable Long id, @Valid @RequestBody ItemRequest req, HttpServletRequest request) {
        WishlistItem item = ownedItem(id, request);
        if (item.getStatus() != WishlistItem.Status.OPEN) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "已被認領的心願不能修改");
        }
        item.update(req.title().trim(), req.description(), req.priceRange(), req.productUrl(), req.occasion());
        return ItemView.of(items.save(item));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id, HttpServletRequest request) {
        WishlistItem item = ownedItem(id, request);
        if (item.getStatus() != WishlistItem.Status.OPEN) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "已被認領的心願不能刪除");
        }
        items.delete(item);
    }

    private WishlistItem ownedItem(Long id, HttpServletRequest request) {
        WishlistItem item = items.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "找不到這個心願"));
        if (!item.getOwner().getId().equals(currentUserId(request))) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "只能管理自己的心願");
        }
        return item;
    }

    private Long currentUserId(HttpServletRequest request) {
        return (Long) request.getAttribute(AuthInterceptor.USER_ID_ATTRIBUTE);
    }
}
