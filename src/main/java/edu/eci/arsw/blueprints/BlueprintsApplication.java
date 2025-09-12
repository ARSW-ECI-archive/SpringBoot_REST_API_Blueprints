package edu.eci.arsw.blueprints;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ApplicationContext;
import edu.eci.arsw.blueprints.services.BlueprintsServices;
import edu.eci.arsw.blueprints.model.Blueprint;
import edu.eci.arsw.blueprints.model.Point;
import edu.eci.arsw.blueprints.persistence.BlueprintNotFoundException;
import edu.eci.arsw.blueprints.persistence.BlueprintPersistenceException;
import java.util.Set;

/**
 * Main Spring Boot application class for the Blueprint Management System.
 * This class serves as the entry point for the application and demonstrates
 * the functionality of the blueprint management system using Spring's dependency injection.
 *
 * @author Jesús Pinzón & David Velásquez
 * @version 1.0
 * @since 2025-09-12
 */
@SpringBootApplication
public class BlueprintsApplication {

    /**
     * Main method that starts the Spring Boot application and demonstrates blueprint operations.
     *
     * @param args command line arguments
     * @throws BlueprintNotFoundException if a requested blueprint is not found
     * @throws BlueprintPersistenceException if a persistence operation fails
     */
    public static void main(String[] args) throws BlueprintNotFoundException, BlueprintPersistenceException {
        ApplicationContext context = SpringApplication.run(BlueprintsApplication.class, args);

        // Get the blueprint service through dependency injection
        BlueprintsServices blueprintService = context.getBean(BlueprintsServices.class);

        // Create sample blueprints for testing
        Point[] points1 = { new Point(10, 10), new Point(20, 20), new Point(30, 30) };
        Blueprint blueprint1 = new Blueprint("john", "house_design", points1);

        Point[] points2 = { new Point(5, 5), new Point(15, 15), new Point(25, 25) };
        Blueprint blueprint2 = new Blueprint("john", "office_design", points2);

        Point[] points3 = { new Point(100, 100), new Point(200, 200) };
        Blueprint blueprint3 = new Blueprint("mary", "park_design", points3);

        // Register blueprints
        System.out.println("\n\n\n===== Registering Blueprints =====");

        blueprintService.addNewBlueprint(blueprint1);
        System.out.println("Blueprint registered: " + blueprint1);

        blueprintService.addNewBlueprint(blueprint2);
        System.out.println("Blueprint registered: " + blueprint2);

        blueprintService.addNewBlueprint(blueprint3);
        System.out.println("Blueprint registered: " + blueprint3);

        // Query specific blueprints
        System.out.println("\n===== Querying Specific Blueprints =====");
        Blueprint foundBlueprint = blueprintService.getBlueprint("john", "house_design");
        System.out.println("Blueprint found: " + foundBlueprint + " with " + foundBlueprint.getPoints().size() + " points");

        // Query blueprints by author
        System.out.println("\n===== Querying Blueprints by Author =====");
        Set<Blueprint> johnBlueprints = blueprintService.getBlueprintsByAuthor("john");
        System.out.println("John's blueprints (" + johnBlueprints.size() + " total):");
        for (Blueprint blueprint : johnBlueprints) {
            System.out.println("  - " + blueprint + " with " + blueprint.getPoints().size() + " points");
        }

        // Query all blueprints
        System.out.println("\n===== Querying All Blueprints =====");
        Set<Blueprint> allBlueprints = blueprintService.getAllBlueprints();
        System.out.println("Total blueprints: " + allBlueprints.size());
        for (Blueprint blueprint : allBlueprints) {
            System.out.println("  - " + blueprint + " (author: " + blueprint.getAuthor() + ")");
        }

        // Test exception handling - blueprint not found
        System.out.println("\n===== Testing Exception Handling =====");
        try {
            blueprintService.getBlueprint("unknown", "unknown_design");
        } catch (BlueprintNotFoundException e) {
            System.out.println("Exception caught correctly: " + e.getMessage());
        }
    }
}
