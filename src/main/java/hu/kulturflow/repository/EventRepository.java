package hu.kulturflow.repository;

import hu.kulturflow.model.Event;
import java.util.List;
import java.util.Optional;

public interface EventRepository{
    List<Event> findAll();
    Optional<Event> findById(int id);
    Event save(Event event);
}