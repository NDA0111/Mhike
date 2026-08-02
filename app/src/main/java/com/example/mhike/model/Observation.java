package com.example.mhike.model;

public class Observation {
    private final long id;
    private final long hikeId;
    private final String observation;
    private final String observedAt;
    private final String comments;

    public Observation(long id, long hikeId, String observation,
                       String observedAt, String comments) {
        this.id = id;
        this.hikeId = hikeId;
        this.observation = observation;
        this.observedAt = observedAt;
        this.comments = comments == null ? "" : comments;
    }

    public long getId() { return id; }
    public long getHikeId() { return hikeId; }
    public String getObservation() { return observation; }
    public String getObservedAt() { return observedAt; }
    public String getComments() { return comments; }

    @Override
    public String toString() {
        return observedAt + " — " + observation;
    }
}
