package com.example.scheduler;

import java.util.Set;
import java.util.Objects;

public class Intervention implements Comparable<Intervention> {
    private final String id;
    private final String description;
    private final double duration; // en heures
    private final Location location;
    private final Set<String> requiredSkills;
    private final Urgency urgency;
    private Technician assignedTechnician;

    public enum Urgency {
        HIGH(3), MEDIUM(2), LOW(1);

        private final int priority;

        Urgency(int priority) {
            this.priority = priority;
        }

        public int getPriority() {
            return priority;
        }
    }

    public Intervention(String id, String description, double duration, 
                       Location location, Set<String> requiredSkills, Urgency urgency) {
        this.id = Objects.requireNonNull(id, "ID cannot be null");
        this.description = Objects.requireNonNull(description, "Description cannot be null");
        this.duration = duration;
        this.location = Objects.requireNonNull(location, "Location cannot be null");
        this.requiredSkills = Objects.requireNonNull(requiredSkills, "Required skills cannot be null");
        this.urgency = Objects.requireNonNull(urgency, "Urgency cannot be null");
    }

    // Getters
    public String getId() { return id; }
    public String getDescription() { return description; }
    public double getDuration() { return duration; }
    public Location getLocation() { return location; }
    public Set<String> getRequiredSkills() { return requiredSkills; }
    public Urgency getUrgency() { return urgency; }
    public Technician getAssignedTechnician() { return assignedTechnician; }

    public void assignTo(Technician technician) {
        this.assignedTechnician = technician;
    }

    public boolean isAssigned() {
        return assignedTechnician != null;
    }

    @Override
    public int compareTo(Intervention other) {
        // Tri par urgence (descendant) puis par durée (descendant)
        int urgencyCompare = Integer.compare(other.urgency.getPriority(), this.urgency.getPriority());
        if (urgencyCompare != 0) {
            return urgencyCompare;
        }
        return Double.compare(other.duration, this.duration);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Intervention that = (Intervention) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return String.format("Intervention{id='%s', urgency=%s, duration=%.2fh, assigned=%s}", 
                           id, urgency, duration, assignedTechnician != null ? assignedTechnician.getId() : "none");
    }
}