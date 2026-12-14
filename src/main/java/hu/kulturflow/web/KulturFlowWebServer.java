package hu.kulturflow.web;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import hu.kulturflow.dto.EventAdminDto;
import hu.kulturflow.dto.EventPublicDto;
import hu.kulturflow.exception.AccessDeniedException;
import hu.kulturflow.exception.BookingConflictException;
import hu.kulturflow.exception.InvalidRiderException;
import hu.kulturflow.exception.UnfulfilledConditionsException;
import hu.kulturflow.model.*;
import hu.kulturflow.repository.EventRepository;
import hu.kulturflow.service.AccessControlService;
import hu.kulturflow.service.BookingService;
import hu.kulturflow.service.ConditionAndRiderService;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicInteger;

public class KulturFlowWebServer{
    private final DemoEventRepository repository = new DemoEventRepository();
    private final AccessControlService accessControlService = new AccessControlService(repository);
    private final BookingService bookingService = new BookingService(repository);
    private final ConditionAndRiderService conditionAndRiderService = new ConditionAndRiderService(repository);
    private final List<Venue> venues = List.of(
            new Venue(1, "Művelődési Központ", "Mátészalka", "Kölcsey u. 2."),
            new Venue(2, "Lovarda", "Debrecen", "Kassai út 26."),
            new Venue(3, "Kossuth téri Szabadtéri Színpad", "Nyíregyháza", "Kossuth tér 1.")
    );
    private final AtomicInteger eventSeq = new AtomicInteger(10);
    private final AtomicInteger condSeq = new AtomicInteger(100);

    public KulturFlowWebServer(){
        seedDemoData();
    }

    public void start(int port) throws IOException{
        HttpServer server = HttpServer.create(new InetSocketAddress("0.0.0.0", port), 0);
        server.createContext("/", this::handleIndex);
        server.createContext("/api/venues", this::handleVenues);
        server.createContext("/api/events", this::handleEvents);
        server.setExecutor(null);
        server.start();
    }

    private void seedDemoData(){
        LocalDateTime d1 = LocalDateTime.of(2026, 12, 18, 19, 0);
        Event e1 = new Event(1, "Szatmári Népzenei Est", EventStatus.LEKOTOTT,
                d1.minusHours(3), d1.minusHours(2), d1, d1.plusHours(2).plusMinutes(30),
                new BigDecimal("350000"), new BigDecimal("45000"), venues.get(0), 1,
                List.of(
                        new EventCondition(1, 1, "Szerződés aláírva", true, true),
                        new EventCondition(2, 1, "PA hangtechnika visszaigazolva", true, true)
                ),
                new TechnicalRider(1, 1, "szatmar_banda_rider_2026.pdf", "application/pdf",
                        2_450_000L, "/uploads/szatmar_banda_rider_2026.pdf", LocalDateTime.now().minusDays(2)));

        LocalDateTime d2 = LocalDateTime.of(2026, 12, 20, 20, 0);
        Event e2 = new Event(2, "Téli Akusztikus Koncert", EventStatus.TERVEZETT,
                d2.minusHours(3), d2.minusHours(2), d2, d2.plusHours(2),
                new BigDecimal("280000"), new BigDecimal("35000"), venues.get(1), 1,
                List.of(
                        new EventCondition(3, 2, "Szerződés aláírva", true, true),
                        new EventCondition(4, 2, "3x16A áramellátás visszaigazolva", true, false),
                        new EventCondition(5, 2, "Meleg étkezés a zenekarnak", false, false)
                ), null);

        LocalDateTime d3 = LocalDateTime.of(2026, 12, 22, 18, 0);
        Event e3 = new Event(3, "Adventi Főtéri Koncert (Lemondva)", EventStatus.LEMONDVA,
                d3.minusHours(2), d3.minusHours(1), d3, d3.plusHours(2),
                new BigDecimal("320000"), new BigDecimal("30000"), venues.get(2), 1,
                List.of(new EventCondition(6, 3, "Szerződés aláírva", true, true)), null);

        repository.save(e1);
        repository.save(e2);
        repository.save(e3);
    }

    private void handleIndex(HttpExchange ex) throws IOException{
        if (!"GET".equalsIgnoreCase(ex.getRequestMethod())) {
            sendJson(ex, 405, "{\"message\":\"Method Not Allowed\"}");
            return;
        }
        try (InputStream is = getClass().getResourceAsStream("/static/index.html")) {
            if (is == null) {
                sendJson(ex, 500, "{\"message\":\"index.html nem talalhato\"}");
                return;
            }
            byte[] bytes = is.readAllBytes();
            ex.getResponseHeaders().set("Content-Type", "text/html; charset=utf-8");
            ex.sendResponseHeaders(200, bytes.length);
            try (OutputStream os = ex.getResponseBody()) {
                os.write(bytes);
            }
        }
    }

    private void handleVenues(HttpExchange ex) throws IOException{
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < venues.size(); i++) {
            Venue v = venues.get(i);
            if (i > 0) sb.append(",");
            sb.append(String.format("{\"id\":%d,\"name\":\"%s\",\"city\":\"%s\",\"address\":\"%s\"}",
                    v.getId(), esc(v.getName()), esc(v.getCity()), esc(v.getAddress())));
        }
        sb.append("]");
        sendJson(ex, 200, sb.toString());
    }

    private void handleEvents(HttpExchange ex) throws IOException{
        String method = ex.getRequestMethod().toUpperCase(Locale.ROOT);
        String path = ex.getRequestURI().getPath();
        User currentUser = resolveUser(ex);

        try {
            if ("GET".equals(method) && "/api/events".equals(path)) {
                List<Object> dtos = accessControlService.getEventsForUser(currentUser);
                sendJson(ex, 200, serializeEvents(dtos));
                return;
            }

            if ("POST".equals(method) && "/api/events".equals(path)) {
                accessControlService.requireAdmin(currentUser);
                Map<String, String> body = parseJson(readBody(ex));
                int venueId = Integer.parseInt(body.getOrDefault("venueId", "1"));
                Venue venue = venues.stream().filter(v -> v.getId() == venueId).findFirst().orElse(venues.get(0));

                LocalDateTime arrival = LocalDateTime.parse(body.get("arrivalTime"));
                LocalDateTime soundcheck = body.containsKey("soundcheckTime") && !body.get("soundcheckTime").isBlank()
                        ? LocalDateTime.parse(body.get("soundcheckTime")) : arrival.plusMinutes(30);
                LocalDateTime start = LocalDateTime.parse(body.get("startTime"));
                LocalDateTime end = LocalDateTime.parse(body.get("endTime"));
                BigDecimal fee = new BigDecimal(body.getOrDefault("fee", "0"));
                BigDecimal travel = new BigDecimal(body.getOrDefault("travelCost", "0"));

                int newId = eventSeq.incrementAndGet();
                List<EventCondition> conds = new ArrayList<>();
                String condText = body.getOrDefault("mandatoryCondition", "").trim();
                if (!condText.isEmpty()) {
                    conds.add(new EventCondition(condSeq.incrementAndGet(), newId, condText, true, false));
                }

                Event candidate = new Event(newId, body.getOrDefault("title", "Új fellépés"), EventStatus.TERVEZETT,
                        arrival, soundcheck, start, end, fee, travel, venue, currentUser.getId(), conds, null);
                bookingService.createEvent(candidate);
                sendJson(ex, 201, "{\"message\":\"Fellépés rögzítve TERVEZETT státusszal.\"}");
                return;
            }

            String[] parts = path.split("/");
            if (parts.length >= 4 && "events".equals(parts[2])) {
                int eventId = Integer.parseInt(parts[3]);

                if ("PATCH".equals(method) && parts.length == 5 && "status".equals(parts[4])) {
                    accessControlService.requireAdmin(currentUser);
                    Map<String, String> body = parseJson(readBody(ex));
                    EventStatus target = EventStatus.valueOf(body.get("status"));
                    if (target == EventStatus.LEKOTOTT) {
                        conditionAndRiderService.confirmEvent(eventId);
                    } else {
                        Event ev = repository.findById(eventId).orElseThrow();
                        ev.setStatus(target);
                        repository.save(ev);
                    }
                    sendJson(ex, 200, "{\"message\":\"Státusz frissítve.\"}");
                    return;
                }

                if ("PATCH".equals(method) && parts.length == 6 && "conditions".equals(parts[4])) {
                    accessControlService.requireAdmin(currentUser);
                    int condId = Integer.parseInt(parts[5]);
                    Event ev = repository.findById(eventId).orElseThrow();
                    for (EventCondition c : ev.getConditions()) {
                        if (c.getId() == condId) {
                            c.setFulfilled(!c.isFulfilled());
                        }
                    }
                    repository.save(ev);
                    sendJson(ex, 200, "{\"message\":\"Feltétel állapota módosítva.\"}");
                    return;
                }

                if ("POST".equals(method) && parts.length == 5 && "rider".equals(parts[4])) {
                    accessControlService.requireAdmin(currentUser);
                    Map<String, String> body = parseJson(readBody(ex));
                    String fileName = body.getOrDefault("fileName", "");
                    String contentType = body.getOrDefault("contentType", "application/pdf");
                    long sizeBytes = Long.parseLong(body.getOrDefault("fileSizeBytes", "0"));
                    conditionAndRiderService.attachRider(eventId, fileName, contentType, sizeBytes, "/uploads/" + fileName);
                    sendJson(ex, 201, "{\"message\":\"Technikai rider sikeresen csatolva.\"}");
                    return;
                }
            }

            sendJson(ex, 404, "{\"message\":\"Nem található végpont.\"}");
        } catch (AccessDeniedException e) {
            sendJson(ex, 403, jsonError("ACCESS_DENIED", e.getMessage()));
        } catch (BookingConflictException e) {
            sendJson(ex, 409, jsonError("BOOKING_CONFLICT", e.getMessage()));
        } catch (UnfulfilledConditionsException | InvalidRiderException | IllegalArgumentException e) {
            sendJson(ex, 400, jsonError("VALIDATION_ERROR", e.getMessage()));
        } catch (Exception e) {
            sendJson(ex, 500, jsonError("SERVER_ERROR", e.getMessage()));
        }
    }

    private String serializeEvents(List<Object> dtos){
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < dtos.size(); i++) {
            if (i > 0) sb.append(",");
            Object item = dtos.get(i);
            int id = item instanceof EventAdminDto a ? a.getId() : ((EventPublicDto) item).getId();
            Event full = repository.findById(id).orElseThrow();

            sb.append("{");
            if (item instanceof EventAdminDto a) {
                sb.append(String.format(
                        "\"id\":%d,\"title\":\"%s\",\"status\":\"%s\",\"venueName\":\"%s\",\"city\":\"%s\","
                                + "\"arrivalTime\":\"%s\",\"soundcheckTime\":\"%s\",\"startTime\":\"%s\",\"endTime\":\"%s\","
                                + "\"fee\":%s,\"travelCost\":%s,",
                        a.getId(), esc(a.getTitle()), a.getStatus(), esc(a.getVenueName()), esc(a.getCity()),
                        a.getArrivalTime(), a.getSoundcheckTime(), a.getStartTime(), a.getEndTime(),
                        a.getFee().toPlainString(), a.getTravelCost().toPlainString()));
            } else {
                EventPublicDto p = (EventPublicDto) item;
                sb.append(String.format(
                        "\"id\":%d,\"title\":\"%s\",\"status\":\"%s\",\"venueName\":\"%s\",\"city\":\"%s\","
                                + "\"arrivalTime\":\"%s\",\"soundcheckTime\":\"%s\",\"startTime\":\"%s\",\"endTime\":\"%s\",",
                        p.getId(), esc(p.getTitle()), p.getStatus(), esc(p.getVenueName()), esc(p.getCity()),
                        p.getArrivalTime(), p.getSoundcheckTime(), p.getStartTime(), p.getEndTime()));
            }

            sb.append("\"conditions\":[");
            List<EventCondition> conds = full.getConditions();
            for (int j = 0; j < conds.size(); j++) {
                EventCondition c = conds.get(j);
                if (j > 0) sb.append(",");
                sb.append(String.format("{\"id\":%d,\"description\":\"%s\",\"mandatory\":%b,\"fulfilled\":%b}",
                        c.getId(), esc(c.getDescription()), c.isMandatory(), c.isFulfilled()));
            }
            sb.append("],\"rider\":");
            if (full.getRider() != null) {
                TechnicalRider r = full.getRider();
                sb.append(String.format("{\"fileName\":\"%s\",\"fileSizeBytes\":%d}",
                        esc(r.getFileName()), r.getFileSizeBytes()));
            } else {
                sb.append("null");
            }
            sb.append("}");
        }
        sb.append("]");
        return sb.toString();
    }

    private User resolveUser(HttpExchange ex){
        String roleHeader = ex.getRequestHeaders().getFirst("X-User-Role");
        if ("USER".equalsIgnoreCase(roleHeader)) {
            return new User(2, "hangtechnikus", Role.USER);
        }
        return new User(1, "zenekarvezeto", Role.ADMIN);
    }

    private String readBody(HttpExchange ex) throws IOException{
        try (InputStream is = ex.getRequestBody()) {
            return new String(is.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    private void sendJson(HttpExchange ex, int status, String json) throws IOException{
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        ex.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = ex.getResponseBody()) {
            os.write(bytes);
        }
    }

    private String jsonError(String code, String msg){
        return String.format("{\"error\":\"%s\",\"message\":\"%s\"}", esc(code), esc(msg != null ? msg : ""));
    }

    private String esc(String s){
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n").replace("\r", "");
    }

    private Map<String, String> parseJson(String json){
        Map<String, String> map = new HashMap<>();
        if (json == null) return map;
        String trimmed = json.trim();
        if (trimmed.startsWith("{")) trimmed = trimmed.substring(1);
        if (trimmed.endsWith("}")) trimmed = trimmed.substring(0, trimmed.length() - 1);

        List<String> tokens = new ArrayList<>();
        StringBuilder cur = new StringBuilder();
        boolean inQuotes = false;
        for (int i = 0; i < trimmed.length(); i++) {
            char ch = trimmed.charAt(i);
            if (ch == '"' && (i == 0 || trimmed.charAt(i - 1) != '\\')) {
                inQuotes = !inQuotes;
                cur.append(ch);
            } else if (ch == ',' && !inQuotes) {
                tokens.add(cur.toString());
                cur.setLength(0);
            } else {
                cur.append(ch);
            }
        }
        if (!cur.isEmpty()) tokens.add(cur.toString());

        for (String pair : tokens) {
            int colon = pair.indexOf(':');
            if (colon > 0) {
                String k = unquote(pair.substring(0, colon));
                String v = unquote(pair.substring(colon + 1));
                map.put(k, v);
            }
        }
        return map;
    }

    private String unquote(String s){
        String t = s.trim();
        if (t.startsWith("\"") && t.endsWith("\"") && t.length() >= 2) {
            t = t.substring(1, t.length() - 1);
        }
        return t.replace("\\\"", "\"").replace("\\\\", "\\");
    }

    private static class DemoEventRepository implements EventRepository{
        private final List<Event> events = new CopyOnWriteArrayList<>();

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