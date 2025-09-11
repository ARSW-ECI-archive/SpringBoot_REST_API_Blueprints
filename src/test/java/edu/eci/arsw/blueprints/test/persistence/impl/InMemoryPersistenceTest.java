/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package edu.eci.arsw.blueprints.test.persistence.impl;

import edu.eci.arsw.blueprints.model.Blueprint;
import edu.eci.arsw.blueprints.model.Point;
import edu.eci.arsw.blueprints.persistence.BlueprintNotFoundException;
import edu.eci.arsw.blueprints.persistence.BlueprintPersistenceException;
import edu.eci.arsw.blueprints.persistence.impl.InMemoryBlueprintPersistence;
import java.util.Set;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 *
 * @author hcadavid
 */
public class InMemoryPersistenceTest {

    @Test
    public void saveNewAndLoadTest() throws BlueprintPersistenceException, BlueprintNotFoundException {
        InMemoryBlueprintPersistence ibpp = new InMemoryBlueprintPersistence();

        Point[] pts0 = new Point[] { new Point(40, 40), new Point(15, 15) };
        Blueprint bp0 = new Blueprint("mack", "mypaint", pts0);

        ibpp.saveBlueprint(bp0);

        Point[] pts = new Point[] { new Point(0, 0), new Point(10, 10) };
        Blueprint bp = new Blueprint("john", "thepaint", pts);

        ibpp.saveBlueprint(bp);

        assertNotNull(ibpp.getBlueprint(bp.getAuthor(), bp.getName()),
                "Loading a previously stored blueprint returned null.");

        assertEquals(ibpp.getBlueprint(bp.getAuthor(), bp.getName()), bp,
                "Loading a previously stored blueprint returned a different blueprint.");

    }

    @Test
    public void saveExistingBpTest() {
        InMemoryBlueprintPersistence ibpp = new InMemoryBlueprintPersistence();

        Point[] pts = new Point[] { new Point(0, 0), new Point(10, 10) };
        Blueprint bp = new Blueprint("john", "thepaint", pts);

        try {
            ibpp.saveBlueprint(bp);
        } catch (BlueprintPersistenceException ex) {
            fail("Blueprint persistence failed inserting the first blueprint.");
        }

        Point[] pts2 = new Point[] { new Point(10, 10), new Point(20, 20) };
        Blueprint bp2 = new Blueprint("john", "thepaint", pts2);

        try {
            ibpp.saveBlueprint(bp2);
            fail("An exception was expected after saving a second blueprint with the same name and autor");
        } catch (BlueprintPersistenceException ex) {

        }

    }

    @Test
    public void getBlueprintsByAuthorTest() throws BlueprintPersistenceException, BlueprintNotFoundException {
        InMemoryBlueprintPersistence ibpp = new InMemoryBlueprintPersistence();

        // Crear múltiples blueprints para el mismo autor
        Point[] pts1 = new Point[] { new Point(0, 0), new Point(10, 10) };
        Blueprint bp1 = new Blueprint("john", "design1", pts1);

        Point[] pts2 = new Point[] { new Point(5, 5), new Point(15, 15) };
        Blueprint bp2 = new Blueprint("john", "design2", pts2);

        Point[] pts3 = new Point[] { new Point(20, 20), new Point(30, 30) };
        Blueprint bp3 = new Blueprint("mary", "design3", pts3);

        ibpp.saveBlueprint(bp1);
        ibpp.saveBlueprint(bp2);
        ibpp.saveBlueprint(bp3);

        // Obtener blueprints por autor
        Set<Blueprint> johnBlueprints = ibpp.getBlueprintsByAuthor("john");

        assertEquals(2, johnBlueprints.size(), "Should return 2 blueprints for john");
        assertTrue(johnBlueprints.contains(bp1), "Should contain first blueprint");
        assertTrue(johnBlueprints.contains(bp2), "Should contain second blueprint");
    }

    @Test
    public void getBlueprintsByAuthorNotFoundTest() {
        InMemoryBlueprintPersistence ibpp = new InMemoryBlueprintPersistence();

        assertThrows(BlueprintNotFoundException.class, () -> {
            ibpp.getBlueprintsByAuthor("nonexistent");
        }, "Should throw exception for non-existent author");
    }

    @Test
    public void getBlueprintNotFoundTest() {
        InMemoryBlueprintPersistence ibpp = new InMemoryBlueprintPersistence();

        assertThrows(BlueprintNotFoundException.class, () -> {
            ibpp.getBlueprint("nonexistent", "nonexistent");
        }, "Should throw exception for non-existent blueprint");
    }

    @Test
    public void getAllBlueprintsTest() throws BlueprintPersistenceException {
        InMemoryBlueprintPersistence ibpp = new InMemoryBlueprintPersistence();

        // El constructor ya agrega un blueprint de prueba
        Set<Blueprint> allBlueprints = ibpp.getAllBlueprints();

        // Debería tener al menos el blueprint inicial
        assertTrue(allBlueprints.size() >= 1, "Should have at least the initial blueprint");

        // Agregar más blueprints y verificar
        Point[] pts = new Point[] { new Point(0, 0), new Point(10, 10) };
        Blueprint bp = new Blueprint("test", "testprint", pts);
        ibpp.saveBlueprint(bp);

        allBlueprints = ibpp.getAllBlueprints();
        assertTrue(allBlueprints.contains(bp), "Should contain the newly added blueprint");
    }

}
