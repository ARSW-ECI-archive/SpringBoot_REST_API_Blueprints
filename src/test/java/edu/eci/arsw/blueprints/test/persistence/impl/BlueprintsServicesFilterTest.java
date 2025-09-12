package edu.eci.arsw.blueprints.test.services;

import edu.eci.arsw.blueprints.persistence.impl.InMemoryBlueprintPersistence;
import edu.eci.arsw.blueprints.persistence.impl.RedundancyBlueprintFilter;
import edu.eci.arsw.blueprints.persistence.impl.SubsamplingBlueprintFilter;
import edu.eci.arsw.blueprints.services.BlueprintsServices;
import edu.eci.arsw.blueprints.model.Blueprint;
import edu.eci.arsw.blueprints.model.Point;
import edu.eci.arsw.blueprints.exceptions.BlueprintNotFoundException;
import edu.eci.arsw.blueprints.exceptions.BlueprintPersistenceException;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;

import java.util.Set;

/**
 * Integration tests for BlueprintsServices with filtering functionality.
 * These tests verify that the service layer properly integrates with different
 * filtering implementations and applies them consistently.
 *
 * @author Jesús Pinzón & David Velásquez
 * @version 1.0
 * @since 2025-09-12
 */
public class BlueprintsServicesFilterTest {

    private BlueprintsServices blueprintsServices;
    private InMemoryBlueprintPersistence persistence;
    private RedundancyBlueprintFilter redundancyFilter;
    private SubsamplingBlueprintFilter subsamplingFilter;

    private Blueprint testBlueprint;

    @BeforeEach
    public void setUp() throws BlueprintPersistenceException {
        // Initialize components
        blueprintsServices = new BlueprintsServices();
        persistence = new InMemoryBlueprintPersistence();
        redundancyFilter = new RedundancyBlueprintFilter();
        subsamplingFilter = new SubsamplingBlueprintFilter();

        // Set persistence
        blueprintsServices.setBlueprintsPersistence(persistence);

        // Create test blueprint with redundant points
        Point[] points = {
            new Point(10, 10), new Point(10, 10), new Point(20, 20),
            new Point(30, 30), new Point(30, 30), new Point(40, 40)
        };
        testBlueprint = new Blueprint("john", "test_design", points);

        // Save blueprint to persistence
        blueprintsServices.addNewBlueprint(testBlueprint);
    }

    @Test
    public void testServiceWithRedundancyFilter() throws BlueprintNotFoundException {
        // Set redundancy filter
        blueprintsServices.setBlueprintFilter(redundancyFilter);

        // Test getBlueprint with filtering
        Blueprint retrieved = blueprintsServices.getBlueprint("john", "test_design");

        assertEquals("john", retrieved.getAuthor(), "Author should be preserved");
        assertEquals("test_design", retrieved.getName(), "Name should be preserved");
        assertEquals(4, retrieved.getPoints().size(), "Should apply redundancy filtering");

        // Verify no consecutive duplicates
        for (int i = 1; i < retrieved.getPoints().size(); i++) {
            assertNotEquals(retrieved.getPoints().get(i-1), retrieved.getPoints().get(i),
                          "Should not have consecutive duplicate points");
        }
    }

    @Test
    public void testServiceWithSubsamplingFilter() throws BlueprintNotFoundException {
        // Set subsampling filter
        blueprintsServices.setBlueprintFilter(subsamplingFilter);

        // Test getBlueprint with filtering
        Blueprint retrieved = blueprintsServices.getBlueprint("john", "test_design");

        assertEquals("john", retrieved.getAuthor(), "Author should be preserved");
        assertEquals("test_design", retrieved.getName(), "Name should be preserved");
        assertEquals(3, retrieved.getPoints().size(), "Should apply subsampling filtering");

        // Verify specific points (indices 0, 2, 4 from original)
        assertEquals(new Point(10, 10), retrieved.getPoints().get(0), "First point should be index 0");
        assertEquals(new Point(20, 20), retrieved.getPoints().get(1), "Second point should be index 2");
        assertEquals(new Point(30, 30), retrieved.getPoints().get(2), "Third point should be index 4");
    }

    @Test
    public void testServiceFilterSwitching() throws BlueprintNotFoundException {
        // Test with redundancy filter first
        blueprintsServices.setBlueprintFilter(redundancyFilter);
        Blueprint redundancyResult = blueprintsServices.getBlueprint("john", "test_design");

        // Switch to subsampling filter
        blueprintsServices.setBlueprintFilter(subsamplingFilter);
        Blueprint subsamplingResult = blueprintsServices.getBlueprint("john", "test_design");

        // Results should be different
        assertNotEquals(redundancyResult.getPoints().size(), subsamplingResult.getPoints().size(),
                       "Different filters should produce different results");

        assertEquals(4, redundancyResult.getPoints().size(), "Redundancy filter result");
        assertEquals(3, subsamplingResult.getPoints().size(), "Subsampling filter result");
    }

    @Test
    public void testGetBlueprintsByAuthorWithFiltering() throws BlueprintNotFoundException, BlueprintPersistenceException {
        // Add another blueprint for the same author
        Point[] points2 = {
            new Point(100, 100), new Point(200, 200), new Point(300, 300), new Point(400, 400)
        };
        Blueprint blueprint2 = new Blueprint("john", "design2", points2);
        blueprintsServices.addNewBlueprint(blueprint2);

        // Set subsampling filter
        blueprintsServices.setBlueprintFilter(subsamplingFilter);

        // Get all blueprints by author
        Set<Blueprint> johnBlueprints = blueprintsServices.getBlueprintsByAuthor("john");

        assertEquals(2, johnBlueprints.size(), "Should return both blueprints");

        // Verify filtering was applied to all blueprints
        for (Blueprint bp : johnBlueprints) {
            if (bp.getName().equals("test_design")) {
                assertEquals(3, bp.getPoints().size(), "First blueprint should be filtered");
            } else if (bp.getName().equals("design2")) {
                assertEquals(2, bp.getPoints().size(), "Second blueprint should be filtered");
            }
        }
    }

    @Test
    public void testGetAllBlueprintsWithFiltering() throws BlueprintPersistenceException {
        // Add blueprint from different author
        Point[] points = { new Point(1, 1), new Point(2, 2), new Point(3, 3) };
        Blueprint maryBlueprint = new Blueprint("mary", "mary_design", points);
        blueprintsServices.addNewBlueprint(maryBlueprint);

        // Set redundancy filter
        blueprintsServices.setBlueprintFilter(redundancyFilter);

        // Get all blueprints
        Set<Blueprint> allBlueprints = blueprintsServices.getAllBlueprints();

        assertTrue(allBlueprints.size() >= 2, "Should contain at least our test blueprints");

        // Verify filtering was applied
        for (Blueprint bp : allBlueprints) {
            if (bp.getAuthor().equals("john") && bp.getName().equals("test_design")) {
                assertEquals(4, bp.getPoints().size(), "John's blueprint should be filtered");
            }
        }
    }
}
