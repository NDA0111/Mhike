package com.example.mhike.model;

public class Hike {
    private final long id;
    private final String name;
    private final String location;
    private final String date;
    private final boolean parkingAvailable;
    private final double lengthKm;
    private final String difficulty;
    private final String description;
    private final double durationHours;

    public Hike(long id, String name, String location, String date,
                boolean parkingAvailable, double lengthKm, String difficulty,
                String description, double durationHours) {
        this.id = id;
        this.name = name;
        this.location = location;
        this.date = date;
        this.parkingAvailable = parkingAvailable;
        this.lengthKm = lengthKm;
        this.difficulty = difficulty;
        this.description = description == null ? "" : description;
        this.durationHours = durationHours;
    }

    public long getId() { return id; }
    public String getName() { return name; }
    public String getLocation() { return location; }
    public String getDate() { return date; }
    public boolean isParkingAvailable() { return parkingAvailable; }
    public double getLengthKm() { return lengthKm; }
    public String getDifficulty() { return difficulty; }
    public String getDescription() { return description; }
    public double getDurationHours() { return durationHours; }

    @Override
    public String toString() {
        return name + " — " + location + " (" + date + ")";
    }
}
