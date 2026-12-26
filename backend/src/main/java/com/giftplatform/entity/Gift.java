package com.giftplatform.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "gifts")
public class Gift {
    public enum Status { SENT, RECEIVED }

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "wishlist_item_id", unique = true)
    private WishlistItem wishlistItem;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "sender_id")
    private User sender;

    @Column(nullable = false)
    private boolean anonymous;

    @Column(length = 1000)
    private String message;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Status status = Status.SENT;

    @Column(nullable = false)
    private Instant createdAt = Instant.now();

    protected Gift() {}

    public Gift(WishlistItem wishlistItem, User sender, boolean anonymous, String message) {
        this.wishlistItem = wishlistItem;
        this.sender = sender;
        this.anonymous = anonymous;
        this.message = message;
    }

    public Long getId() { return id; }
    public WishlistItem getWishlistItem() { return wishlistItem; }
    public User getSender() { return sender; }
    public boolean isAnonymous() { return anonymous; }
    public String getMessage() { return message; }
    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }
    public Instant getCreatedAt() { return createdAt; }
}
