package hu.kulturflow.service;

import hu.kulturflow.exception.InvalidRiderException;
import hu.kulturflow.exception.UnfulfilledConditionsException;
import hu.kulturflow.model.Event;
import hu.kulturflow.model.EventCondition;
import hu.kulturflow.model.EventStatus;
import hu.kulturflow.model.TechnicalRider;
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

class ConditionAndRiderServiceTest{

    private InMemoryEventRepository repository;
    private ConditionAndRiderService service;

    @BeforeEach
    void setUp(){
        repository = new InMemoryEventRepository();
        service = new ConditionAndRiderService(repository);
    }

    @Test
    void confirmEvent_whenAllMandatoryConditionsFulfilled_setsStatusToLekotott(){
        List<EventCondition> conditions = List.of(
                new EventCondition(1, 10, "PA hangtechnika", true, true),
                new EventCondition(2, 10, "Meleg etkezes", false, false)
        );
        repository.save(buildEvent(10, conditions));

        Event confirmed = service.confirmEvent(10);

        assertEquals(EventStatus.LEKOTOTT, confirmed.getStatus());
    }

    @Test
    void confirmEvent_whenMandatoryConditionMissing_throwsUnfulfilledConditionsException(){
        List<EventCondition> conditions = List.of(
                new EventCondition(1, 10, "PA hangtechnika", true, true),
                new EventCondition(2, 10, "3x16A aramellatas", true, false)
        );
        repository.save(buildEvent(10, conditions));

        UnfulfilledConditionsException ex = assertThrows(
                UnfulfilledConditionsException.class,
                () -> service.confirmEvent(10)
        );
        assertTrue(ex.getMessage().contains("3x16A aramellatas"));
        assertEquals(EventStatus.TERVEZETT, repository.findById(10).orElseThrow().getStatus());
    }

    @Test
    void attachRider_whenValidPdfUnder20Mb_attachesRiderToEvent(){
        repository.save(buildEvent(10, List.of()));
        long validSize = 5L * 1024 * 1024; // 5 MB

        TechnicalRider rider = service.attachRider(
                10, "szatmar_banda_rider.pdf", "application/pdf", validSize, "/uploads/rider.pdf");

        assertNotNull(rider);
        assertEquals("szatmar_banda_rider.pdf", repository.findById(10).orElseThrow().getRider().getFileName());
    }

    @Test
    void attachRider_whenFileExceeds20Mb_throwsInvalidRiderException(){
        repository.save(buildEvent(10, List.of()));
        long oversized = ConditionAndRiderService.MAX_RIDER_SIZE_BYTES + 1;

        assertThrows(
                InvalidRiderException.class,
                () -> service.attachRider(10, "tul_nagy_rider.pdf", "application/pdf", oversized, "/uploads/big.pdf")
        );
    }

    @Test
    void attachRider_whenUnsupportedExtension_throwsInvalidRiderException(){
        repository.save(buildEvent(10, List.of()));

        assertThrows(
                InvalidRiderException.class,
                () -> service.attachRider(10, "stageplot.exe", "application/octet-stream", 1024, "/uploads/bad.exe")
        );
    }

    private Event buildEvent(int id, List<EventCondition> conditions){
        Venue venue = new Venue(1, "Kulturhaz", "Nyiregyhaza", "Fo ter 1.");
        LocalDateTime start = LocalDateTime.of(2026, 12, 20, 20, 0);
        return new Event(id, "Unnepi Koncert", EventStatus.TERVEZETT,
                start.minusHours(2), start.minusHours(1), start, start.plusHours(2),
                new BigDecimal("300000"), new BigDecimal("25000"), venue, 1, conditions, null);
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