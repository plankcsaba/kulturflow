package hu.kulturflow.model;

public class Venue {
    private final int id;
    private final String name;
    private final String city;
    private final String address;

    public Venue(int id, String name, String city, String address) {
        this.id = id;
        this.name = name;
        this.city = city;
        this.address = address;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getCity() {
        return city;
    }

    public String getAddress() {
        return address;
    }
}