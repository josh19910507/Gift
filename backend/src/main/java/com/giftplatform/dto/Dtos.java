package com.giftplatform.dto;

import com.giftplatform.entity.Gift;
import com.giftplatform.entity.User;
import com.giftplatform.entity.WishlistItem;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.Instant;

public final class Dtos {
    private Dtos() {}

    public record RegisterRequest(
            @Email @NotBlank String email,
            @NotBlank @Size(max = 50) String displayName,
            @NotBlank @Size(min = 8, max = 72) String password) {}

    public record LoginRequest(@Email @NotBlank String email, @NotBlank String password) {}

    public record AuthResponse(String token, UserView user) {}

    public record UserView(Long id, String email, String displayName) {
        public static UserView of(User u) {
            return new UserView(u.getId(), u.getEmail(), u.getDisplayName());
        }
    }

    public record ItemRequest(
            @NotBlank @Size(max = 120) String title,
            @Size(max = 1000) String description,
            @Size(max = 50) String priceRange,
            @Size(max = 500) String productUrl,
            @Size(max = 50) String occasion) {}

    public record ItemView(Long id, Long ownerId, String ownerName, String title, String description,
                           String priceRange, String productUrl, String occasion,
                           String status, Instant createdAt) {
        public static ItemView of(WishlistItem i) {
            return new ItemView(i.getId(), i.getOwner().getId(), i.getOwner().getDisplayName(),
                    i.getTitle(), i.getDescription(), i.getPriceRange(), i.getProductUrl(),
                    i.getOccasion(), i.getStatus().name(), i.getCreatedAt());
        }
    }

    public record SendGiftRequest(boolean anonymous, @Size(max = 1000) String message) {}

    /** 收禮者視角：匿名時不揭露送禮者身分 */
    public record ReceivedGiftView(Long id, Long itemId, String itemTitle, String senderName,
                                   boolean anonymous, String message, String status, Instant createdAt) {
        public static ReceivedGiftView of(Gift g) {
            return new ReceivedGiftView(g.getId(), g.getWishlistItem().getId(), g.getWishlistItem().getTitle(),
                    g.isAnonymous() ? "匿名送禮者" : g.getSender().getDisplayName(),
                    g.isAnonymous(), g.getMessage(), g.getStatus().name(), g.getCreatedAt());
        }
    }

    /** 送禮者視角 */
    public record SentGiftView(Long id, Long itemId, String itemTitle, String receiverName,
                               boolean anonymous, String message, String status, Instant createdAt) {
        public static SentGiftView of(Gift g) {
            return new SentGiftView(g.getId(), g.getWishlistItem().getId(), g.getWishlistItem().getTitle(),
                    g.getWishlistItem().getOwner().getDisplayName(),
                    g.isAnonymous(), g.getMessage(), g.getStatus().name(), g.getCreatedAt());
        }
    }
}
