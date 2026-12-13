package hu.kulturflow.service;

import hu.kulturflow.exception.InvalidRiderException;
import hu.kulturflow.exception.UnfulfilledConditionsException;
import hu.kulturflow.model.Event;
import hu.kulturflow.model.EventCondition;
import hu.kulturflow.model.EventStatus;
import hu.kulturflow.model.TechnicalRider;
import hu.kulturflow.repository.EventRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

public class ConditionAndRiderService{
    public static final long MAX_RIDER_SIZE_BYTES = 20L * 1024 * 1024;
    private static final Set<String> ALLOWED_EXTENSIONS = Set.of(".pdf", ".docx", ".png", ".jpg", ".jpeg");

    private final EventRepository eventRepository;

    public ConditionAndRiderService(EventRepository eventRepository){
        this.eventRepository = eventRepository;
    }

    public Event confirmEvent(int eventId){
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new IllegalArgumentException("Nem talalhato fellepes: " + eventId));

        List<String> missingMandatory = event.getConditions().stream()
                .filter(c -> c.isMandatory() && !c.isFulfilled())
                .map(EventCondition::getDescription)
                .toList();

        if (!missingMandatory.isEmpty()) {
            throw new UnfulfilledConditionsException(
                    "Teljesitetlen kotelezo feltetelek: " + String.join(", ", missingMandatory));
        }

        event.setStatus(EventStatus.LEKOTOTT);
        return eventRepository.save(event);
    }

    public TechnicalRider attachRider(int eventId, String fileName, String contentType, long fileSizeBytes, String storagePath){
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new IllegalArgumentException("Nem talalhato fellepes: " + eventId));

        if (fileSizeBytes <= 0 || fileSizeBytes > MAX_RIDER_SIZE_BYTES) {
            throw new InvalidRiderException("A technikai rider merete maximum 20 MB lehet.");
        }
        if (fileName == null || !hasAllowedExtension(fileName)) {
            throw new InvalidRiderException("Nem tamogatott fajlformatum (engedelyezett: PDF, DOCX, PNG, JPG).");
        }

        TechnicalRider rider = new TechnicalRider(
                1, eventId, fileName, contentType, fileSizeBytes, storagePath, LocalDateTime.now());
        event.setRider(rider);
        eventRepository.save(event);
        return rider;
    }

    private boolean hasAllowedExtension(String fileName){
        String lower = fileName.toLowerCase();
        return ALLOWED_EXTENSIONS.stream().anyMatch(lower::endsWith);
    }
}
