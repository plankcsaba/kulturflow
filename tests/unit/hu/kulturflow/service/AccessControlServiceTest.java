package hu.kulturflow.service;

import hu.kulturflow.dto.EventAdminDto;
import hu.kulturflow.dto.EventPublicDto;
import hu.kulturflow.exception.AccessDeniedException;
import hu.kulturflow.model.Event;
import hu.kulturflow.model.EventStatus;
import hu.kulturflow.model.Role;
import hu.kulturflow.model.User;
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

class AccessControlServiceTest{

    private InMemoryEventRepository repository;
    private AccessControlService accessControlService;
    private User adminUser;
    private User regularUser;

    @BeforeEach
    void setUp(){
        repository = new InMemoryEventRepository();
        accessControlService = new AccessControlService(repository);
        adminUser = new User(1, "zenekarvezeto", Role.ADMIN);
        regularUser = new User(2, "hangtechnikus", Role.USER);

        Venue venue = new Venue(1, "Mateszalkai Muvelodesi Kozpont", "Mateszalka", "Kolcsey u. 2.");
        LocalDateTime start = LocalDateTime.of(2026, 12, 18, 20, 0);
        repository.save(new Event(1, "Karacsonyi Koncert", EventStatus.LEKOTOTT,
                start.minusHours(3), start.minusHours(2), start, start.plusHours(2),
                new BigDecimal("400000"), new BigDecimal("50000"), venue, 1, List.of(), null));
    }

    @Test
    void requireAdmin_whenUserIsAdmin_doesNotThrow(){
        assertDoesNotThrow(() -> accessControlService.requireAdmin(adminUser));
    }

    @Test
    void requireAdmin_whenUserIsRegularUser_throwsAccessDeniedException(){
        assertThrows(AccessDeniedException.class, () -> accessControlService.requireAdmin(regularUser));
    }

    @Test
    void requireAdmin_whenUserIsNull_throwsAccessDeniedException(){
        assertThrows(AccessDeniedException.class, () -> accessControlService.requireAdmin(null));
    }

    @Test
    void getEventsForUser_whenAdmin_returnsEventAdminDtoWithFinancialData(){
        List<Object> result = accessControlService.getEventsForUser(adminUser);

        assertEquals(1, result.size());
        assertInstanceOf(EventAdminDto.class, result.get(0));
        EventAdminDto dto = (EventAdminDto) result.get(0);
        assertEquals(new BigDecimal("400000"), dto.getFee());
        assertEquals(new BigDecimal("50000"), dto.getTravelCost());
    }

    @Test
    void getEventsForUser_whenRegularUser_returnsEventPublicDtoWithoutFinancialData(){
        List<Object> result = accessControlService.getEventsForUser(regularUser);

        assertEquals(1, result.size());
        assertInstanceOf(EventPublicDto.class, result.get(0));
        EventPublicDto dto = (EventPublicDto) result.get(0);
        assertEquals("Karacsonyi Koncert", dto.getTitle());
        assertEquals("Mateszalka", dto.getCity());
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