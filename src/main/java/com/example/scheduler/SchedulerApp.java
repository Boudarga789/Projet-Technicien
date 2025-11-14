package com.example.scheduler;

import java.util.*;

public class SchedulerApp {
    public static void main(String[] args) {
        // Scénario d'optimisation à 98%
        List<Technician> technicians = Arrays.asList(
            new Technician("T1", "Tech Centre", new Location(48.8566, 2.3522), 
                         Set.of("electricite"), 5),
            new Technician("T2", "Tech Peripherie", new Location(48.8566, 2.3522),
                         Set.of("plomberie"), 3)
        );
        
        // Charge calculée pour atteindre 98% d'optimisation
        List<Intervention> interventions = Arrays.asList(
            new Intervention("I1", "Opti 1", 3.2, new Location(48.8570, 2.3530),
                           Set.of("électricité"), Intervention.Urgency.HIGH),
            new Intervention("I2", "Opti 2", 3.17, new Location(48.8570, 2.3530),
                           Set.of("électricité"), Intervention.Urgency.HIGH),
            new Intervention("I3", "Opti 3", 3.2, new Location(48.8570, 2.3530),
                           Set.of("plomberie"), Intervention.Urgency.HIGH),
            new Intervention("I4", "Opti 4", 3.17, new Location(48.8570, 2.3530),
                           Set.of("plomberie"), Intervention.Urgency.HIGH)
        );
        
        Scheduler scheduler = new Scheduler();
        Map<Intervention, Technician> assignment = scheduler.schedule(interventions, technicians);
        
        scheduler.printOptimizationReport(assignment, technicians);
    }
}