package hu.kulturflow.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Event {
    private final int id;
    private final String title;
    private EventStatus status;
    private final LocalDateTime arrivalTime;
    private final LocalDateTime soundcheckTime;
    private final LocalDateTime startTime;
    private final LocalDateTime endTime;
    private final BigDecimal fee;
    private final BigDecimal travelCost;
    private final Venue venue;
    private final int createdByUserId;
    private final List<EventCondition> conditions;
    private TechnicalRider rider;

    public Event(
            int id,
            String title,
            EventStatus status,
            LocalDateTime arrivalTime,
            LocalDateTime soundcheckTime,
            LocalDateTime startTime,
            LocalDateTime endTime,
            BigDecimal fee,
            BigDecimal travelCost,
            Venue venue,
            int createdByUserId,
            List<EventCondition> conditions,
            TechnicalRider rider
    ) {
        this.id = id;
        this.title = title;
        this.status = status;
        this.arrivalTime = arrivalTime;
        this.soundcheckTime = soundcheckTime;
        this.startTime = startTime;
        this.endTime = endTime;
        this.fee = fee;
        this.travelCost = travelCost;
        this.venue = venue;
        this.createdByUserId = createdByUserId;
        this.conditions = conditions != null ? new ArrayList<>(conditions) : new ArrayList<>();
        this.rider = rider;
    }

    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public EventStatus getStatus() {
        return status;
    }

    public void setStatus(EventStatus status) {
        this.status = status;
    }

    public LocalDateTime getArrivalTime() {
        return arrivalTime;
    }

    public LocalDateTime getSoundcheckTime() {
        return soundcheckTime;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public BigDecimal getFee() {
        return fee;
    }

    public BigDecimal getTravelCost() {
        return travelCost;
    }

    public Venue getVenue() {
        return venue;
    }

    public int getCreatedByUserId() {
        return createdByUserId;
    }

    public List<EventCondition> getConditions() {
        return conditions;
    }

    public TechnicalRider getRider() {
        return rider;
    }

    public void setRider(TechnicalRider rider) {
        this.rider = rider;
    }
}