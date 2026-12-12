package hu.kulturflow.model;

public class EventCondition {
    private final int id;
    private final int eventId;
    private final String description;
    private final boolean mandatory;
    private boolean fulfilled;

    public EventCondition(int id, int eventId, String description, boolean mandatory, boolean fulfilled) {
        this.id = id;
        this.eventId = eventId;
        this.description = description;
        this.mandatory = mandatory;
        this.fulfilled = fulfilled;
    }

    public int getId() {
        return id;
    }

    public int getEventId() {
        return eventId;
    }

    public String getDescription() {
        return description;
    }

    public boolean isMandatory() {
        return mandatory;
    }

    public boolean isFulfilled() {
        return fulfilled;
    }

    public void setFulfilled(boolean fulfilled) {
        this.fulfilled = fulfilled;
    }
}