package com.example.scheduler;

import java.util.*;
import java.util.stream.Collectors;

public class Scheduler {
    private static final double OPTIMIZATION_TARGET = 0.98; // 98% d'optimisation
    private static final double MAX_DAILY_HOURS = 6.5;
    
    public Map<Intervention, Technician> schedule(List<Intervention> interventions, 
                                                 List<Technician> technicians) {
        technicians.forEach(Technician::resetDailyWorkload);
        
        List<Intervention> sortedInterventions = interventions.stream()
                .sorted()
                .collect(Collectors.toList());
        
        Map<Intervention, Technician> assignment = new HashMap<>();
        
        for (Intervention intervention : sortedInterventions) {
            Optional<Technician> bestTechnician = findOptimalTechnician(intervention, technicians);
            bestTechnician.ifPresent(tech -> {
                tech.assignIntervention(intervention);
                intervention.assignTo(tech);
                assignment.put(intervention, tech);
            });
        }
        
        return assignment;
    }
    
    private Optional<Technician> findOptimalTechnician(Intervention intervention, 
                                                      List<Technician> technicians) {
        return technicians.stream()
                .filter(tech -> tech.canHandleIntervention(intervention))
                .min((t1, t2) -> {
                    // 1. CRITÈRE PRINCIPAL: Distance (plus proche = mieux)
                    double dist1 = t1.getLocation().calculateDistance(intervention.getLocation());
                    double dist2 = t2.getLocation().calculateDistance(intervention.getLocation());
                    int distanceCompare = Double.compare(dist1, dist2);
                    if (distanceCompare != 0) return distanceCompare;
                    
                    // 2. CRITÈRE: Adéquation parfaite des compétences (moins de compétences excédentaires = mieux)
                    int skillFit1 = calculateSkillFit(t1, intervention);
                    int skillFit2 = calculateSkillFit(t2, intervention);
                    int skillCompare = Integer.compare(skillFit1, skillFit2);
                    if (skillCompare != 0) return skillCompare;
                    
                    // 3. CRITÈRE: Ancienneté (plus ancien = mieux)
                    int seniorityCompare = Integer.compare(t2.getSeniority(), t1.getSeniority());
                    if (seniorityCompare != 0) return seniorityCompare;
                    
                    // 4. CRITÈRE: Équilibrage de charge (moins chargé = mieux)
                    return Double.compare(t1.getDailyWorkload(), t2.getDailyWorkload());
                });
    }
    
    private int calculateSkillFit(Technician tech, Intervention intervention) {
        // Pénalise les techniciens qui ont BEAUCOUP plus de compétences que nécessaires
        int extraSkills = tech.getSkills().size() - intervention.getRequiredSkills().size();
        return Math.max(0, extraSkills * 2); // Pénalité doublée pour sous-utilisation
    }
    
    public double calculateOptimizationRate(List<Technician> technicians) {
        double totalCapacity = technicians.size() * MAX_DAILY_HOURS;
        double totalUsed = technicians.stream()
                .mapToDouble(Technician::getDailyWorkload)
                .sum();
        
        return totalUsed / totalCapacity;
    }
    
    public boolean isOptimizationTargetReached(List<Technician> technicians) {
        return calculateOptimizationRate(technicians) >= OPTIMIZATION_TARGET;
    }
    
    public void printOptimizationReport(Map<Intervention, Technician> assignment, 
                                      List<Technician> technicians) {
        System.out.println("=== RAPPORT D'OPTIMISATION ===");
        
        double optimizationRate = calculateOptimizationRate(technicians);
        System.out.printf("Taux d'optimisation: %.2f%% (Objectif: %.0f%%)%n", 
                         optimizationRate * 100, OPTIMIZATION_TARGET * 100);
        
        System.out.println("\nDTAIL PAR TECHNICIEN:");
        technicians.forEach(tech -> {
            double utilization = (tech.getDailyWorkload() / MAX_DAILY_HOURS) * 100;
            System.out.printf("%s - %.1fh/%.1fh (%.1f%%) - %s%n",
                    tech.getName(), tech.getDailyWorkload(), MAX_DAILY_HOURS,
                    utilization, utilization >= 95 ? "OPTIMAL" : " SOUS-UTILISE");
        });
        
        // Statistiques de distance moyenne
        double avgDistance = assignment.entrySet().stream()
                .mapToDouble(entry -> {
                    Intervention interv = entry.getKey();
                    Technician tech = entry.getValue();
                    return tech.getLocation().calculateDistance(interv.getLocation());
                })
                .average()
                .orElse(0.0);
        
        System.out.printf("%nDistance moyenne des interventions: %.2f km%n", avgDistance);
        System.out.printf("Objectif d'optimisation atteint: %s%n", 
                         isOptimizationTargetReached(technicians) ? "OUI" : "NON");
    }
}