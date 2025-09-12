package edu.eci.arsw.blueprints.test.services;

import edu.eci.arsw.blueprints.persistence.impl.RedundancyBlueprintFilter;
import edu.eci.arsw.blueprints.persistence.impl.SubsamplingBlueprintFilter;
import edu.eci.arsw.blueprints.model.Blueprint;
import edu.eci.arsw.blueprints.model.Point;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;

import java.util.Arrays;
import java.util.List;

/**
 * Unit tests for Blueprint filtering implementations.
 * These tests verify the functionality of different filtering strategies
 * for blueprint optimization.
 *
 * @author Jesús Pinzón & David Velásquez
 * @version 1.0
 * @since 2025-09-12
 */
public class BlueprintsServicesTest {

    private RedundancyBlueprintFilter redundancyFilter;
    private SubsamplingBlueprintFilter subsamplingFilter;
    private Blueprint testBlueprint;
    private Blueprint redundantBlueprint;
    private Blueprint emptyBlueprint;

    @BeforeEach
    public void setUp() {
        redundancyFilter = new RedundancyBlueprintFilter();
        subsamplingFilter = new SubsamplingBlueprintFilter();

        // Standard test blueprint
        Point[] points = {
            new Point(10, 10), new Point(20, 20), new Point(30, 30),
            new Point(40, 40), new Point(50, 50), new Point(60, 60)
        };
        testBlueprint = new Blueprint("john", "test_design", points);

        // Blueprint with consecutive duplicates
        Point[] redundantPoints = {
            new Point(10, 10), new Point(10, 10), new Point(20, 20),
            new Point(20, 20), new Point(30, 30), new Point(40, 40),
            new Point(40, 40), new Point(50, 50)
        };
        redundantBlueprint = new Blueprint("mary", "redundant_design", redundantPoints);

        // Empty blueprint
        emptyBlueprint = new Blueprint("empty", "empty_design", new Point[0]);
    }

    // ========== REDUNDANCY FILTER TESTS ==========

    @Test
    public void testRedundancyFilterWithConsecutiveDuplicates() {
        Blueprint filtered = redundancyFilter.filter(redundantBlueprint);

        assertEquals("mary", filtered.getAuthor(), "Author should be preserved");
        assertEquals("redundant_design", filtered.getName(), "Name should be preserved");
        assertEquals(5, filtered.getPoints().size(), "Should remove consecutive duplicates");

        List<Point> expectedPoints = Arrays.asList(
            new Point(10, 10), new Point(20, 20), new Point(30, 30),
            new Point(40, 40), new Point(50, 50)
        );

        assertEquals(expectedPoints, filtered.getPoints(),
                    "Should keep only first occurrence of consecutive duplicates");
    }

    @Test
    public void testRedundancyFilterWithNoDuplicates() {
        Blueprint filtered = redundancyFilter.filter(testBlueprint);

        assertEquals(6, filtered.getPoints().size(), "Should preserve all points when no duplicates");
        assertEquals(testBlueprint.getPoints(), filtered.getPoints(),
                    "Points should remain unchanged when no consecutive duplicates");
    }

    @Test
    public void testRedundancyFilterWithAllDuplicates() {
        Point[] allSamePoints = {
            new Point(10, 10), new Point(10, 10), new Point(10, 10), new Point(10, 10)
        };
        Blueprint allDuplicatesBlueprint = new Blueprint("test", "all_same", allSamePoints);

        Blueprint filtered = redundancyFilter.filter(allDuplicatesBlueprint);

        assertEquals(1, filtered.getPoints().size(), "Should reduce to single point");
        assertEquals(new Point(10, 10), filtered.getPoints().get(0),
                    "Should keep the first occurrence");
    }

    // ========== SUBSAMPLING FILTER TESTS ==========

    @Test
    public void testSubsamplingFilterWithEvenNumberOfPoints() {
        Blueprint filtered = subsamplingFilter.filter(testBlueprint);

        assertEquals("john", filtered.getAuthor(), "Author should be preserved");
        assertEquals("test_design", filtered.getName(), "Name should be preserved");
        assertEquals(3, filtered.getPoints().size(), "Should keep half of the points (rounded up)");

        List<Point> expectedPoints = Arrays.asList(
            new Point(10, 10), new Point(30, 30), new Point(50, 50)
        );

        assertEquals(expectedPoints, filtered.getPoints(),
                    "Should keep points at even indices (0, 2, 4, ...)");
    }

    @Test
    public void testSubsamplingFilterWithOddNumberOfPoints() {
        Point[] oddPoints = {
            new Point(10, 10), new Point(20, 20), new Point(30, 30),
            new Point(40, 40), new Point(50, 50)
        };
        Blueprint oddBlueprint = new Blueprint("test", "odd_design", oddPoints);

        Blueprint filtered = subsamplingFilter.filter(oddBlueprint);

        assertEquals(3, filtered.getPoints().size(), "Should keep 3 points from 5");

        List<Point> expectedPoints = Arrays.asList(
            new Point(10, 10), new Point(30, 30), new Point(50, 50)
        );

        assertEquals(expectedPoints, filtered.getPoints(),
                    "Should keep points at indices 0, 2, 4");
    }

    @Test
    public void testSubsamplingFilterWithSinglePoint() {
        Point[] singlePoint = { new Point(10, 10) };
        Blueprint singlePointBlueprint = new Blueprint("test", "single", singlePoint);

        Blueprint filtered = subsamplingFilter.filter(singlePointBlueprint);

        assertEquals(1, filtered.getPoints().size(), "Should preserve the single point");
        assertEquals(new Point(10, 10), filtered.getPoints().get(0),
                    "Single point should remain unchanged");
    }

    // ========== EDGE CASES TESTS ==========

    @Test
    public void testFiltersWithEmptyBlueprint() {
        Blueprint redundancyFiltered = redundancyFilter.filter(emptyBlueprint);
        Blueprint subsamplingFiltered = subsamplingFilter.filter(emptyBlueprint);

        assertEquals(0, redundancyFiltered.getPoints().size(),
                    "Redundancy filter should handle empty blueprint");
        assertEquals(0, subsamplingFiltered.getPoints().size(),
                    "Subsampling filter should handle empty blueprint");
    }

    @Test
    public void testFiltersWithNullBlueprint() {
        Blueprint redundancyFiltered = redundancyFilter.filter(null);
        Blueprint subsamplingFiltered = subsamplingFilter.filter(null);

        assertNull(redundancyFiltered, "Should return null when input is null");
        assertNull(subsamplingFiltered, "Should return null when input is null");
    }

    @Test
    public void testFiltersWithTwoPoints() {
        Point[] twoPoints = { new Point(10, 10), new Point(20, 20) };
        Blueprint twoPointBlueprint = new Blueprint("test", "two_points", twoPoints);

        Blueprint redundancyFiltered = redundancyFilter.filter(twoPointBlueprint);
        Blueprint subsamplingFiltered = subsamplingFilter.filter(twoPointBlueprint);

        assertEquals(2, redundancyFiltered.getPoints().size(),
                    "Redundancy filter should keep both different points");
        assertEquals(1, subsamplingFiltered.getPoints().size(),
                    "Subsampling filter should keep first point only");
        assertEquals(new Point(10, 10), subsamplingFiltered.getPoints().get(0),
                    "Should keep point at index 0");
    }

    // ========== COMPARATIVE TESTS ==========

    @Test
    public void testFilterComparison() {
        // Test with a blueprint that has both redundancy and can be subsampled
        Point[] mixedPoints = {
            new Point(10, 10), new Point(10, 10), new Point(20, 20),  // indices 0,1,2
            new Point(30, 30), new Point(30, 30), new Point(40, 40)   // indices 3,4,5
        };
        Blueprint mixedBlueprint = new Blueprint("test", "mixed", mixedPoints);

        Blueprint redundancyFiltered = redundancyFilter.filter(mixedBlueprint);
        Blueprint subsamplingFiltered = subsamplingFilter.filter(mixedBlueprint);

        // Redundancy filter should remove consecutive duplicates: 6 → 4 points
        assertEquals(4, redundancyFiltered.getPoints().size(),
                    "Redundancy filter should remove 2 consecutive duplicates");

        // Subsampling filter should keep indices 0, 2, 4: 6 → 3 points
        assertEquals(3, subsamplingFiltered.getPoints().size(),
                    "Subsampling filter should keep every other point");

        // Verify specific points
        List<Point> expectedRedundancy = Arrays.asList(
            new Point(10, 10), new Point(20, 20), new Point(30, 30), new Point(40, 40)
        );
        List<Point> expectedSubsampling = Arrays.asList(
            new Point(10, 10), new Point(20, 20), new Point(30, 30)
        );

        assertEquals(expectedRedundancy, redundancyFiltered.getPoints(),
                    "Redundancy filter results don't match expected");
        assertEquals(expectedSubsampling, subsamplingFiltered.getPoints(),
                    "Subsampling filter results don't match expected");
    }
}
