package com.giftplatform.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "housewarming_events")
public class HousewarmingEvent {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "host_id")
    private User host;

    /** 分享連結用的公開代碼 */
    @Column(nullable = false, unique = true, length = 16)
    private String code;

    @Column(nullable = false)
    private String title;

    /** 活動日期 yyyy-MM-dd（以文字保存，避免時區問題） */
    @Column(nullable = false, length = 10)
    private String eventDate;

    /** 活動時間，例如 18:30 */
    @Column(length = 20)
    private String eventTime;

    @Column(length = 300)
    private String location;

    @Column(length = 1000)
    private String description;

    /** RSVP 截止日期 yyyy-MM-dd，可空 */
    @Column(length = 10)
    private String rsvpDeadline;

    @Column(nullable = false)
    private Instant createdAt = Instant.now();

    protected HousewarmingEvent() {}

    public HousewarmingEvent(User host, String code, String title, String eventDate, String eventTime,
                             String location, String description, String rsvpDeadline) {
        this.host = host;
        this.code = code;
        this.title = title;
        this.eventDate = eventDate;
        this.eventTime = eventTime;
        this.location = location;
        this.description = description;
        this.rsvpDeadline = rsvpDeadline;
    }

    public Long getId() { return id; }
    public User getHost() { return host; }
    public String getCode() { return code; }
    public String getTitle() { return title; }
    public String getEventDate() { return eventDate; }
    public String getEventTime() { return eventTime; }
    public String getLocation() { return location; }
    public String getDescription() { return description; }
    public String getRsvpDeadline() { return rsvpDeadline; }
    public Instant getCreatedAt() { return createdAt; }
}
