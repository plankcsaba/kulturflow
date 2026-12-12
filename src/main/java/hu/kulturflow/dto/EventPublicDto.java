package hu.kulturflow.dto;

import hu.kulturflow.model.Event;
import hu.kulturflow.model.EventStatus;
import java.time.LocalDateTime;

public class EventPublicDto {
    private final int id;
    private final String title;
    private final EventStatus status;
    private final String venueName;
    private final String city;
    private final LocalDateTime arrivalTime;
    private final LocalDateTime soundcheckTime;
    private final LocalDateTime startTime;
    private final LocalDateTime endTime;

    public EventPublicDto(int id, String title, EventStatus status, String venueName, String city,
                          LocalDateTime arrivalTime, LocalDateTime soundcheckTime,
                          LocalDateTime startTime, LocalDateTime endTime) {
        this.id = id;
        this.title = title;
        this.status = status;
        this.venueName = venueName;
        this.city = city;
        this.arrivalTime = arrivalTime;
        this.soundcheckTime = soundcheckTime;
        this.startTime = startTime;
        this.endTime = endTime;
    }

    public static EventPublicDto fromEntity(Event event) {
        String venueName = event.getVenue() != null ? event.getVenue().getName() : null;
        String city = event.getVenue() != null ? event.getVenue().getCity() : null;
        return new EventPublicDto(
                event.getId(),
                event.getTitle(),
                event.getStatus(),
                venueName,
                city,
                event.getArrivalTime(),
                event.getSoundcheckTime(),
                event.getStartTime(),
                event.getEndTime()
        );
    }

    public int getId() { return id; }
    public String getTitle() { return title; }
    public EventStatus getStatus() { return status; }
    public String getVenueName() { return venueName; }
    public String getCity() { return city; }
    public LocalDateTime getArrivalTime() { return arrivalTime; }
    public LocalDateTime getSoundcheckTime() { return soundcheckTime; }
    public LocalDateTime getStartTime() { return startTime; }
    public LocalDateTime getEndTime() { return endTime; }
}