package com.giftplatform.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "wishlist_items")
public class WishlistItem {
    public enum Status { OPEN, CLAIMED, FULFILLED }

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "owner_id")
    private User owner;

    @Column(nullable = false)
    private String title;

    @Column(length = 1000)
    private String description;

    private String priceRange;
    private String productUrl;
    private String occasion;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Status status = Status.OPEN;

    @Column(nullable = false)
    private Instant createdAt = Instant.now();

    protected WishlistItem() {}

    public WishlistItem(User owner, String title, String description, String priceRange, String productUrl, String occasion) {
        this.owner = owner;
        this.title = title;
        this.description = description;
        this.priceRange = priceRange;
        this.productUrl = productUrl;
        this.occasion = occasion;
    }

    public void update(String title, String description, String priceRange, String productUrl, String occasion) {
        this.title = title;
        this.description = description;
        this.priceRange = priceRange;
        this.productUrl = productUrl;
        this.occasion = occasion;
    }

    public Long getId() { return id; }
    public User getOwner() { return owner; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getPriceRange() { return priceRange; }
    public String getProductUrl() { return productUrl; }
    public String getOccasion() { return occasion; }
    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }
    public Instant getCreatedAt() { return createdAt; }
}
