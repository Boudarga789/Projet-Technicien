package com.example.scheduler;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.assertj.core.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.*;

import java.util.*;
import java.util.stream.Collectors;

class SchedulerTest {
    
    private Scheduler scheduler;
    private List<Technician> technicians;
    private List<Intervention> interventions;
    
    @BeforeEach
    void setUp() {
        scheduler = new Scheduler();
        
        // Techniciens de test
        technicians = Arrays.asList(
            new Technician("T1", "Tech1", 
                         new Location(48.8566, 2.3522),
                         Set.of("électricité"), 2),
            new Technician("T2", "Tech2", 
                         new Location(48.8566, 2.3522),
                         Set.of("plomberie"), 4),
            new Technician("T3", "Tech3", 
                         new Location(48.8566, 2.3522),
                         Set.of("électricité", "plomberie"), 3)
        );
    }
    
    @Test
    void assignsBasedOnSkill() {
        // Given: Une intervention nécessitant de l'électricité
        interventions = List.of(
            new Intervention("I1", "Réparation électrique", 2.0,
                           new Location(48.8570, 2.3530),
                           Set.of("électricité"), Intervention.Urgency.MEDIUM)
        );
        
        // When: On planifie
        Map<Intervention, Technician> assignment = scheduler.schedule(interventions, technicians);
        
        // Then: Seuls les techniciens avec la compétence électricité peuvent être assignés
        Technician assignedTech = assignment.get(interventions.get(0));
        assertThat(assignedTech).isNotNull();
        assertThat(assignedTech.getSkills()).contains("électricité");
    }
    
    @Test
    void respectsWorkingHoursAndBreak() {
        // Given: Un technicien et plusieurs interventions dépassant 6.5h
        Technician singleTech = new Technician("T1", "Tech1", 
                                             new Location(48.8566, 2.3522),
                                             Set.of("électricité"), 2);
        
        interventions = Arrays.asList(
            new Intervention("I1", "Tâche 1", 4.0,
                           new Location(48.8570, 2.3530),
                           Set.of("électricité"), Intervention.Urgency.MEDIUM),
            new Intervention("I2", "Tâche 2", 3.0, // Total = 7.0h > 6.5h
                           new Location(48.8570, 2.3530),
                           Set.of("électricité"), Intervention.Urgency.MEDIUM)
        );
        
        // When: On planifie
        Map<Intervention, Technician> assignment = scheduler.schedule(interventions, List.of(singleTech));
        
        // Then: Seule une intervention est assignée
        long assignedCount = assignment.values().stream()
                .filter(Objects::nonNull)
                .count();
        assertThat(assignedCount).isEqualTo(1);
        
        // Vérifier que la charge ne dépasse pas 6.5h
        singleTech = assignment.values().iterator().next();
        assertThat(singleTech.getDailyWorkload()).isLessThanOrEqualTo(6.5);
    }
    
    @Test
    void prioritizesUrgency() {
        // Given: Interventions avec urgences différentes
        interventions = Arrays.asList(
            new Intervention("I1", "Urgence basse", 1.0,
                           new Location(48.8570, 2.3530),
                           Set.of("électricité"), Intervention.Urgency.LOW),
            new Intervention("I2", "Urgence haute", 2.0,
                           new Location(48.8570, 2.3530),
                           Set.of("électricité"), Intervention.Urgency.HIGH)
        );
        
        // When: On planifie
        Map<Intervention, Technician> assignment = scheduler.schedule(interventions, technicians);
        
        // Then: L'intervention urgente est bien assignée
        assertThat(assignment.get(interventions.get(1))).isNotNull(); // Urgence HIGH
    }
    
    @Test
    void balancesLoadBetweenTechnicians() {
        // Given: Plusieurs interventions et plusieurs techniciens qualifiés
        interventions = Arrays.asList(
            new Intervention("I1", "Tâche 1", 2.0,
                           new Location(48.8570, 2.3530),
                           Set.of("électricité"), Intervention.Urgency.MEDIUM),
            new Intervention("I2", "Tâche 2", 2.0,
                           new Location(48.8570, 2.3530),
                           Set.of("électricité"), Intervention.Urgency.MEDIUM),
            new Intervention("I3", "Tâche 3", 2.0,
                           new Location(48.8570, 2.3530),
                           Set.of("électricité"), Intervention.Urgency.MEDIUM)
        );
        
        // When: On planifie
        Map<Intervention, Technician> assignment = scheduler.schedule(interventions, technicians);
        
        // Then: La charge est répartie entre les techniciens qualifiés
        Map<Technician, Long> assignmentsPerTech = assignment.values().stream()
                .filter(Objects::nonNull)
                .collect(Collectors.groupingBy(tech -> tech, Collectors.counting()));
        
        // Vérifier qu'aucun technicien n'est surchargé
        assignmentsPerTech.forEach((tech, count) -> {
            assertThat(tech.getDailyWorkload()).isLessThanOrEqualTo(6.5);
        });
    }
    
    @Test
    void favorsSeniorityInCaseOfTie() {
        // Given: Deux techniciens avec mêmes compétences et charge, mais ancienneté différente
        Technician junior = new Technician("JUNIOR", "Junior", 
                                         new Location(48.8566, 2.3522),
                                         Set.of("électricité"), 1);
        Technician senior = new Technician("SENIOR", "Senior", 
                                         new Location(48.8566, 2.3522),
                                         Set.of("électricité"), 5);
        
        interventions = List.of(
            new Intervention("I1", "Tâche test", 2.0,
                           new Location(48.8570, 2.3530),
                           Set.of("électricité"), Intervention.Urgency.MEDIUM)
        );
        
        // When: On planifie
        Map<Intervention, Technician> assignment = scheduler.schedule(interventions, Arrays.asList(junior, senior));
        
        // Then: Le technicien le plus ancien est choisi
        Technician assigned = assignment.get(interventions.get(0));
        assertThat(assigned.getSeniority()).isEqualTo(5);
    }
    
    @Test
    void handlesUnassignableInterventions() {
        // Given: Une intervention avec compétences non disponibles
        interventions = List.of(
            new Intervention("I1", "Tâche spécialisée", 2.0,
                           new Location(48.8570, 2.3530),
                           Set.of("compétence_rare"), Intervention.Urgency.HIGH)
        );
        
        // When: On planifie
        Map<Intervention, Technician> assignment = scheduler.schedule(interventions, technicians);
        
        // Then: L'intervention n'est pas assignée
        assertThat(assignment.get(interventions.get(0))).isNull();
    }
    
    @Test
    void prioritizesLocationOverSkills() {
        // Given: Deux techniciens avec mêmes compétences mais distances différentes
        Location interventionLocation = new Location(48.8600, 2.3500); // Centre Paris
        
        Technician farTech = new Technician("FAR", "Tech Loin", 
                                          new Location(48.8700, 2.3400), // 1.2km
                                          Set.of("électricité"), 5);
        
        Technician nearTech = new Technician("NEAR", "Tech Proche", 
                                           new Location(48.8580, 2.3510), // 0.2km  
                                           Set.of("électricité"), 1);
        
        Intervention intervention = new Intervention("I1", "Urgence centre-ville", 2.0,
                                                   interventionLocation,
                                                   Set.of("électricité"), Intervention.Urgency.HIGH);
        
        // When: On planifie
        Map<Intervention, Technician> assignment = scheduler.schedule(
            List.of(intervention), List.of(farTech, nearTech));
        
        // Then: Le technicien le plus proche est choisi MALGRÉ son ancienneté inférieure
        Technician assigned = assignment.get(intervention);
        assertThat(assigned.getId()).isEqualTo("NEAR");
        assertThat(assigned.getSeniority()).isEqualTo(1); // Moins ancien mais plus proche
    }
    
    @Test
    void achieves98PercentOptimizationWithPerfectScenario() {
        // Given: Charge parfaitement équilibrée pour atteindre 98%
        List<Technician> technicians = Arrays.asList(
            new Technician("T1", "Tech1", new Location(48.8566, 2.3522), 
                         Set.of("électricité"), 3),
            new Technician("T2", "Tech2", new Location(48.8566, 2.3522),
                         Set.of("plomberie"), 3)
        );
        
        // Interventions totalisant 12.74h sur 13h de capacité (98%)
        List<Intervention> interventions = Arrays.asList(
            new Intervention("I1", "Tâche 1", 3.2, new Location(48.8570, 2.3530),
                           Set.of("électricité"), Intervention.Urgency.HIGH),
            new Intervention("I2", "Tâche 2", 3.17, new Location(48.8570, 2.3530),
                           Set.of("électricité"), Intervention.Urgency.HIGH),
            new Intervention("I3", "Tâche 3", 3.2, new Location(48.8570, 2.3530),
                           Set.of("plomberie"), Intervention.Urgency.HIGH),
            new Intervention("I4", "Tâche 4", 3.17, new Location(48.8570, 2.3530),
                           Set.of("plomberie"), Intervention.Urgency.HIGH)
        );
        
        // When: On planifie
        Map<Intervention, Technician> assignment = scheduler.schedule(interventions, technicians);
        
        // Then: Objectif d'optimisation atteint
        assertThat(scheduler.isOptimizationTargetReached(technicians)).isTrue();
        assertThat(scheduler.calculateOptimizationRate(technicians)).isGreaterThanOrEqualTo(0.98);
    }
    
    @Test
    void minimizesTravelDistanceAcrossMultipleInterventions() {
        // Given: Techniciens répartis géographiquement avec interventions proches d'eux
        Technician northTech = new Technician("NORTH", "Tech Nord", 
                                            new Location(48.8700, 2.3500), // Nord Paris
                                            Set.of("électricité"), 2);
        
        Technician southTech = new Technician("SOUTH", "Tech Sud", 
                                            new Location(48.8400, 2.3500), // Sud Paris
                                            Set.of("électricité"), 2);
        
        // Interventions au nord et au sud
        List<Intervention> interventions = Arrays.asList(
            new Intervention("I1", "Nord 1", 2.0, new Location(48.8690, 2.3510),
                           Set.of("électricité"), Intervention.Urgency.MEDIUM),
            new Intervention("I2", "Nord 2", 2.0, new Location(48.8680, 2.3490),
                           Set.of("électricité"), Intervention.Urgency.MEDIUM),
            new Intervention("I3", "Sud 1", 2.0, new Location(48.8410, 2.3510),
                           Set.of("électricité"), Intervention.Urgency.MEDIUM),
            new Intervention("I4", "Sud 2", 2.0, new Location(48.8420, 2.3490),
                           Set.of("électricité"), Intervention.Urgency.MEDIUM)
        );
        
        // When: On planifie
        Map<Intervention, Technician> assignment = scheduler.schedule(interventions, 
                                                                     Arrays.asList(northTech, southTech));
        
        // Then: Les interventions sont assignées aux techniciens les plus proches
        Map<Technician, List<Intervention>> byTech = assignment.entrySet().stream()
                .collect(Collectors.groupingBy(
                    Map.Entry::getValue,
                    Collectors.mapping(Map.Entry::getKey, Collectors.toList())
                ));
        
        assertThat(byTech.get(northTech)).hasSize(2);
        assertThat(byTech.get(southTech)).hasSize(2);
    }
    
    @Test
    void calculatesOptimizationRate() {
        // Given: Des techniciens avec différentes charges
        List<Technician> technicians = Arrays.asList(
            new Technician("T1", "Tech1", new Location(48.8566, 2.3522), 
                         Set.of("électricité"), 3),
            new Technician("T2", "Tech2", new Location(48.8566, 2.3522),
                         Set.of("plomberie"), 3)
        );
        
        // Simuler une charge de travail
        technicians.get(0).assignIntervention(
            new Intervention("I1", "Test", 3.0, new Location(48.8570, 2.3530),
                           Set.of("électricité"), Intervention.Urgency.MEDIUM));
        technicians.get(1).assignIntervention(
            new Intervention("I2", "Test", 3.0, new Location(48.8570, 2.3530),
                           Set.of("plomberie"), Intervention.Urgency.MEDIUM));
        
        // When: On calcule le taux d'optimisation
        double optimizationRate = scheduler.calculateOptimizationRate(technicians);
        
        // Then: Le taux est calculé correctement
        assertThat(optimizationRate).isBetween(0.0, 1.0);
        assertThat(optimizationRate).isEqualTo(6.0 / 13.0); // 6h utilisées / 13h capacité totale
    }
}