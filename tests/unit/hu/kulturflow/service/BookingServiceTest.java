package hu.kulturflow.service;

import hu.kulturflow.exception.BookingConflictException;
import hu.kulturflow.model.Event;
import hu.kulturflow.model.EventStatus;
import hu.kulturflow.model.Venue;
import hu.kulturflow.repository.EventRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class BookingServiceTest{

    private InMemoryEventRepository repository;
    private BookingService bookingService;
    private Venue mateszalkaVenue;
    private Venue debrecenVenue;

    @BeforeEach
    void setUp(){
        repository = new InMemoryEventRepository();
        bookingService = new BookingService(repository);
        mateszalkaVenue = new Venue(1, "Mateszalkai Muvelodesi Kozpont", "Mateszalka", "Kolcsey u. 2.");
        debrecenVenue = new Venue(2, "Lovarda", "Debrecen", "Kassai ut 26.");
    }

    @Test
    void createEvent_whenNoConflict_savesAsTervezett(){
        Event event = buildEvent(1, "Tavaszi Koncert", EventStatus.LEKOTOTT,
                LocalDateTime.of(2026, 12, 18, 16, 0),
                LocalDateTime.of(2026, 12, 18, 19, 0),
                LocalDateTime.of(2026, 12, 18, 22, 0),
                mateszalkaVenue);

        Event saved = bookingService.createEvent(event);

        assertEquals(EventStatus.TERVEZETT, saved.getStatus());
        assertEquals(1, repository.findAll().size());
    }

    @Test
    void createEvent_whenSameVenueAndOverlappingTime_throwsBookingConflictException(){
        Event existing = buildEvent(1, "Esti Fellepes", EventStatus.LEKOTOTT,
                LocalDateTime.of(2026, 12, 18, 18, 0),
                LocalDateTime.of(2026, 12, 18, 19, 0),
                LocalDateTime.of(2026, 12, 18, 22, 0),
                mateszalkaVenue);
        repository.save(existing);

        Event overlapping = buildEvent(2, "Masik Koncert", EventStatus.TERVEZETT,
                LocalDateTime.of(2026, 12, 18, 20, 0),
                LocalDateTime.of(2026, 12, 18, 21, 0),
                LocalDateTime.of(2026, 12, 18, 23, 0),
                mateszalkaVenue);

        BookingConflictException ex = assertThrows(
                BookingConflictException.class,
                () -> bookingService.createEvent(overlapping)
        );
        assertTrue(ex.getMessage().contains("Helyszin- es idosav-utkozes"));
    }

    @Test
    void createEvent_whenDifferentVenueButOverlappingBandTime_throwsBookingConflictException(){
        Event existing = buildEvent(1, "Mateszalka Koncert", EventStatus.LEKOTOTT,
                LocalDateTime.of(2026, 12, 18, 18, 0),
                LocalDateTime.of(2026, 12, 18, 19, 0),
                LocalDateTime.of(2026, 12, 18, 22, 0),
                mateszalkaVenue);
        repository.save(existing);

        Event overlappingBandTime = buildEvent(2, "Debrecen Koncert", EventStatus.TERVEZETT,
                LocalDateTime.of(2026, 12, 18, 21, 0),
                LocalDateTime.of(2026, 12, 18, 22, 0),
                LocalDateTime.of(2026, 12, 19, 0, 0),
                debrecenVenue);

        BookingConflictException ex = assertThrows(
                BookingConflictException.class,
                () -> bookingService.createEvent(overlappingBandTime)
        );
        assertTrue(ex.getMessage().contains("Zenekari idosav-utkozes"));
    }

    @Test
    void createEvent_whenExistingEventIsLemondva_allowsBooking(){
        Event cancelled = buildEvent(1, "Lemondott Bulik", EventStatus.LEMONDVA,
                LocalDateTime.of(2026, 12, 18, 18, 0),
                LocalDateTime.of(2026, 12, 18, 19, 0),
                LocalDateTime.of(2026, 12, 18, 22, 0),
                mateszalkaVenue);
        repository.save(cancelled);

        Event replacement = buildEvent(2, "Uj Fellepes", EventStatus.TERVEZETT,
                LocalDateTime.of(2026, 12, 18, 18, 0),
                LocalDateTime.of(2026, 12, 18, 19, 0),
                LocalDateTime.of(2026, 12, 18, 22, 0),
                mateszalkaVenue);

        assertDoesNotThrow(() -> bookingService.createEvent(replacement));
        assertEquals(2, repository.findAll().size());
    }

    @Test
    void createEvent_whenStartAfterEnd_throwsIllegalArgumentException(){
        Event invalidTime = buildEvent(1, "Hibas Idopont", EventStatus.TERVEZETT,
                LocalDateTime.of(2026, 12, 18, 18, 0),
                LocalDateTime.of(2026, 12, 18, 22, 0),
                LocalDateTime.of(2026, 12, 18, 20, 0),
                mateszalkaVenue);

        assertThrows(IllegalArgumentException.class, () -> bookingService.createEvent(invalidTime));
    }

    private Event buildEvent(int id, String title, EventStatus status,
                             LocalDateTime arrival, LocalDateTime start, LocalDateTime end, Venue venue){
        return new Event(id, title, status, arrival, arrival.plusMinutes(30), start, end,
                new BigDecimal("350000"), new BigDecimal("40000"), venue, 1, List.of(), null);
    }

    private static class InMemoryEventRepository implements EventRepository{
        private final List<Event> events = new ArrayList<>();

        @Override
        public List<Event> findAll(){
            return new ArrayList<>(events);
        }

        @Override
        public Optional<Event> findById(int id){
            return events.stream().filter(e -> e.getId() == id).findFirst();
        }

        @Override
        public Event save(Event event){
            events.removeIf(e -> e.getId() == event.getId());
            events.add(event);
            return event;
        }
    }
}