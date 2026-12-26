package com.giftplatform.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "rsvps")
public class Rsvp {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "event_id")
    private HousewarmingEvent event;

    @Column(nullable = false, length = 50)
    private String guestName;

    @Column(nullable = false)
    private boolean attending;

    @Column(nullable = false)
    private int headcount = 1;

    @Column(length = 200)
    private String dietary;

    @Column(length = 1000)
    private String message;

    @Column(nullable = false)
    private Instant createdAt = Instant.now();

    protected Rsvp() {}

    public Rsvp(HousewarmingEvent event, String guestName, boolean attending, int headcount,
                String dietary, String message) {
        this.event = event;
        this.guestName = guestName;
        this.attending = attending;
        this.headcount = headcount;
        this.dietary = dietary;
        this.message = message;
    }

    public Long getId() { return id; }
    public HousewarmingEvent getEvent() { return event; }
    public String getGuestName() { return guestName; }
    public boolean isAttending() { return attending; }
    public int getHeadcount() { return headcount; }
    public String getDietary() { return dietary; }
    public String getMessage() { return message; }
    public Instant getCreatedAt() { return createdAt; }
}
