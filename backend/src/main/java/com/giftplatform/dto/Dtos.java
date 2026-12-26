package com.giftplatform.dto;

import com.giftplatform.entity.Gift;
import com.giftplatform.entity.HousewarmingEvent;
import com.giftplatform.entity.Rsvp;
import com.giftplatform.entity.User;
import com.giftplatform.entity.WishlistItem;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.util.List;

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

    public record EventRequest(
            @NotBlank @Size(max = 120) String title,
            @NotBlank @Pattern(regexp = "\\d{4}-\\d{2}-\\d{2}", message = "日期格式需為 yyyy-MM-dd") String eventDate,
            @Size(max = 20) String eventTime,
            @Size(max = 300) String location,
            @Size(max = 1000) String description,
            @Pattern(regexp = "(\\d{4}-\\d{2}-\\d{2})?", message = "日期格式需為 yyyy-MM-dd") String rsvpDeadline) {}

    /** 主辦人視角：含回覆統計 */
    public record EventView(Long id, String code, String title, String eventDate, String eventTime,
                            String location, String description, String rsvpDeadline,
                            long attendingCount, long attendingHeadcount, long declinedCount,
                            Instant createdAt) {
        public static EventView of(HousewarmingEvent e, List<Rsvp> rsvps) {
            long attending = rsvps.stream().filter(Rsvp::isAttending).count();
            long headcount = rsvps.stream().filter(Rsvp::isAttending).mapToLong(Rsvp::getHeadcount).sum();
            long declined = rsvps.stream().filter(r -> !r.isAttending()).count();
            return new EventView(e.getId(), e.getCode(), e.getTitle(), e.getEventDate(), e.getEventTime(),
                    e.getLocation(), e.getDescription(), e.getRsvpDeadline(),
                    attending, headcount, declined, e.getCreatedAt());
        }
    }

    /** 客人視角：邀請內容＋主辦人的開放心願 */
    public record EventPublicView(String code, String title, String hostName, String eventDate, String eventTime,
                                  String location, String description, String rsvpDeadline,
                                  List<ItemView> wishlist) {
        public static EventPublicView of(HousewarmingEvent e, List<ItemView> wishlist) {
            return new EventPublicView(e.getCode(), e.getTitle(), e.getHost().getDisplayName(),
                    e.getEventDate(), e.getEventTime(), e.getLocation(), e.getDescription(),
                    e.getRsvpDeadline(), wishlist);
        }
    }

    public record RsvpRequest(
            @NotBlank @Size(max = 50) String guestName,
            boolean attending,
            @Min(1) @Max(20) int headcount,
            @Size(max = 200) String dietary,
            @Size(max = 1000) String message) {}

    public record RsvpView(Long id, String guestName, boolean attending, int headcount,
                           String dietary, String message, Instant createdAt) {
        public static RsvpView of(Rsvp r) {
            return new RsvpView(r.getId(), r.getGuestName(), r.isAttending(), r.getHeadcount(),
                    r.getDietary(), r.getMessage(), r.getCreatedAt());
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
