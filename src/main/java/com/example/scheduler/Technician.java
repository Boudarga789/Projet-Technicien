package com.example.scheduler;

import java.util.Set;
import java.util.Objects;

public class Technician {
    private final String id;
    private final String name;
    private final Location location;
    private final Set<String> skills;
    private final int seniority; // années d'ancienneté
    private double dailyWorkload; // heures travaillées aujourd'hui
    
    private static final double MAX_DAILY_HOURS = 6.5; // 8h - 1h30 pause

    public Technician(String id, String name, Location location, Set<String> skills, int seniority) {
        this.id = Objects.requireNonNull(id, "ID cannot be null");
        this.name = Objects.requireNonNull(name, "Name cannot be null");
        this.location = Objects.requireNonNull(location, "Location cannot be null");
        this.skills = Objects.requireNonNull(skills, "Skills cannot be null");
        this.seniority = seniority;
        this.dailyWorkload = 0.0;
    }

    // Getters
    public String getId() { return id; }
    public String getName() { return name; }
    public Location getLocation() { return location; }
    public Set<String> getSkills() { return skills; }
    public int getSeniority() { return seniority; }
    public double getDailyWorkload() { return dailyWorkload; }
    public double getRemainingCapacity() { return MAX_DAILY_HOURS - dailyWorkload; }

    public boolean canHandleIntervention(Intervention intervention) {
        return hasRequiredSkills(intervention) && 
               hasTimeAvailable(intervention);
    }

    public boolean hasRequiredSkills(Intervention intervention) {
        return skills.containsAll(intervention.getRequiredSkills());
    }

    public boolean hasTimeAvailable(Intervention intervention) {
        return (dailyWorkload + intervention.getDuration()) <= MAX_DAILY_HOURS;
    }

    public void assignIntervention(Intervention intervention) {
        if (!canHandleIntervention(intervention)) {
            throw new IllegalStateException("Technician cannot handle this intervention");
        }
        this.dailyWorkload += intervention.getDuration();
    }

    public void resetDailyWorkload() {
        this.dailyWorkload = 0.0;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Technician that = (Technician) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return String.format("Technician{id='%s', name='%s', workload=%.2fh}", 
                           id, name, dailyWorkload);
    }
}