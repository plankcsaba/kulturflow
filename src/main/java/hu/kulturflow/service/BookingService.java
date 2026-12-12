package hu.kulturflow.service;

import hu.kulturflow.exception.BookingConflictException;
import hu.kulturflow.model.Event;
import hu.kulturflow.model.EventStatus;
import hu.kulturflow.repository.EventRepository;
import java.util.List;

public class BookingService{
    private final EventRepository eventRepository;

    public BookingService(EventRepository eventRepository){
        this.eventRepository = eventRepository;
    }

    public Event createEvent(Event newEvent){
        validateTimeOrder(newEvent);
        checkCollisions(newEvent, eventRepository.findAll());
        newEvent.setStatus(EventStatus.TERVEZETT);
        return eventRepository.save(newEvent);
    }

    private void validateTimeOrder(Event event){
        if (event.getArrivalTime() == null || event.getStartTime() == null || event.getEndTime() == null) {
            throw new IllegalArgumentException("Az erkezes, kezdes es befejezes idopontja kotelezo.");
        }
        if (event.getArrivalTime().isAfter(event.getStartTime()) || !event.getStartTime().isBefore(event.getEndTime())) {
            throw new IllegalArgumentException("Ervenytelen idosav: erkezes <= kezdes < befejezes szukseges.");
        }
    }

    private void checkCollisions(Event candidate, List<Event> existingEvents){
        for (Event existing : existingEvents) {
            if (existing.getStatus() == EventStatus.LEMONDVA) {
                continue;
            }
            boolean overlaps = existing.getArrivalTime().isBefore(candidate.getEndTime())
                    && existing.getEndTime().isAfter(candidate.getArrivalTime());

            if (overlaps) {
                boolean sameVenue = existing.getVenue() != null && candidate.getVenue() != null
                        && existing.getVenue().getId() == candidate.getVenue().getId();
                String reason = sameVenue ? "Helyszin- es idosav-utkozes" : "Zenekari idosav-utkozes";
                throw new BookingConflictException(reason + " a kovetkezo fellepessel: " + existing.getTitle());
            }
        }
    }
}