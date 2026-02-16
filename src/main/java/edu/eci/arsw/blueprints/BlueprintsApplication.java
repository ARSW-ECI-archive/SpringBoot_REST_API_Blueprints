package edu.eci.arsw.blueprints;

import edu.eci.arsw.blueprints.services.BlueprintsServices;
import edu.eci.arsw.blueprints.model.Blueprint;
import edu.eci.arsw.blueprints.model.Point;
import edu.eci.arsw.blueprints.exceptions.BlueprintNotFoundException;
import edu.eci.arsw.blueprints.exceptions.BlueprintPersistenceException;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ApplicationContext;
import java.util.Set;

/**
 * Main Spring Boot application class for the Blueprint Management System.
 * This class serves as the entry point for the application and demonstrates
 * the functionality of the blueprint management system using Spring's dependency injection
 * with filtering capabilities.
 *
 * @author Jesús Pinzón & David Velásquez
 * @version 1.0
 * @since 2025-09-12
 */
@SpringBootApplication
public class BlueprintsApplication {

    public static void main(String[] args) throws BlueprintNotFoundException, BlueprintPersistenceException {
        ApplicationContext context = SpringApplication.run(BlueprintsApplication.class, args);

        // Get the blueprint service through dependency injection
        BlueprintsServices blueprintService = context.getBean(BlueprintsServices.class);

        // Create sample blueprints with redundant and extra points for testing filters
        Point[] points1 = {
            new Point(10, 10), new Point(10, 10), new Point(20, 20),
            new Point(30, 30), new Point(30, 30), new Point(40, 40)
        };
        Blueprint blueprint1 = new Blueprint("john", "house_design", points1);

        Point[] points2 = {
            new Point(5, 5), new Point(15, 15), new Point(25, 25),
            new Point(35, 35), new Point(45, 45), new Point(55, 55)
        };
        Blueprint blueprint2 = new Blueprint("john", "office_design", points2);

        Point[] points3 = {
            new Point(100, 100), new Point(100, 100), new Point(200, 200),
            new Point(300, 300)
        };
        Blueprint blueprint3 = new Blueprint("mary", "park_design", points3);

        // Register blueprints
        System.out.println("=== Registering Blueprints ===");
        blueprintService.addNewBlueprint(blueprint1);
        System.out.println("Blueprint registered: " + blueprint1.getName() + " with " + blueprint1.getPoints().size() + " points");

        blueprintService.addNewBlueprint(blueprint2);
        System.out.println("Blueprint registered: " + blueprint2.getName() + " with " + blueprint2.getPoints().size() + " points");

        blueprintService.addNewBlueprint(blueprint3);
        System.out.println("Blueprint registered: " + blueprint3.getName() + " with " + blueprint3.getPoints().size() + " points");

        // Query specific blueprints (with filtering applied)
        System.out.println("\n=== Querying Specific Blueprints (Filtered) ===");
        Blueprint foundBlueprint = blueprintService.getBlueprint("john", "house_design");
        System.out.println("Blueprint found: " + foundBlueprint.getName() + " with " + foundBlueprint.getPoints().size() + " filtered points");
        System.out.println("Filtered points: " + foundBlueprint.getPoints());

        // Query blueprints by author (with filtering applied)
        System.out.println("\n=== Querying Blueprints by Author (Filtered) ===");
        Set<Blueprint> johnBlueprints = blueprintService.getBlueprintsByAuthor("john");
        System.out.println("John's blueprints (" + johnBlueprints.size() + " total):");
        for (Blueprint blueprint : johnBlueprints) {
            System.out.println("  - " + blueprint.getName() + " with " + blueprint.getPoints().size() + " filtered points");
        }

        // Query all blueprints (with filtering applied)
        System.out.println("\n=== Querying All Blueprints (Filtered) ===");
        Set<Blueprint> allBlueprints = blueprintService.getAllBlueprints();
        System.out.println("Total blueprints: " + allBlueprints.size());
        for (Blueprint blueprint : allBlueprints) {
            System.out.println("  - " + blueprint.getName() + " with " + blueprint.getPoints().size() + " filtered points (author: " + blueprint.getAuthor() + ")");
        }

        System.out.println("\n=== Filter Information ===");
        System.out.println("Current active filter: SubsamplingBlueprintFilter (@Primary)");
        System.out.println("To switch to RedundancyBlueprintFilter, move @Primary annotation");
    }
}
