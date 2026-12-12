package hu.kulturflow.service;

import hu.kulturflow.dto.EventAdminDto;
import hu.kulturflow.dto.EventPublicDto;
import hu.kulturflow.exception.AccessDeniedException;
import hu.kulturflow.model.Event;
import hu.kulturflow.model.Role;
import hu.kulturflow.model.User;
import hu.kulturflow.repository.EventRepository;

import java.util.List;

public class AccessControlService {
    private final EventRepository eventRepository;

    public AccessControlService(EventRepository eventRepository) {
        this.eventRepository = eventRepository;
    }

    public void requireAdmin(User user) {
        if (user == null || user.getRole() != Role.ADMIN) {
            throw new AccessDeniedException("Muvelet megtagadva: csak ADMIN szerepkorrel engedelyezett.");
        }
    }

    public List<Object> getEventsForUser(User user) {
        if (user == null) {
            throw new AccessDeniedException("Azonositott felhasznalo szukseges.");
        }
        List<Event> events = eventRepository.findAll();

        if (user.getRole() == Role.ADMIN) {
            return events.stream()
                    .<Object>map(EventAdminDto::fromEntity)
                    .toList();
        }
        return events.stream()
                .<Object>map(EventPublicDto::fromEntity)
                .toList();
    }
}