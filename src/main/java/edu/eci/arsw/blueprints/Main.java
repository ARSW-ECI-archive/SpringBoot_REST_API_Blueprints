package edu.eci.arsw.blueprints;

import edu.eci.arsw.blueprints.model.Blueprint;
import edu.eci.arsw.blueprints.model.Point;
import edu.eci.arsw.blueprints.persistence.BlueprintNotFoundException;
import edu.eci.arsw.blueprints.persistence.BlueprintPersistenceException;
import edu.eci.arsw.blueprints.persistence.impl.InMemoryBlueprintPersistence;
import edu.eci.arsw.blueprints.services.BlueprintsServices;
import java.util.Set;

/**
 * Programa principal para probar la funcionalidad de BlueprintsServices
 * sin usar Spring Boot directamente.
 */
public class Main {

  public static void main(String[] args) throws BlueprintNotFoundException, BlueprintPersistenceException {

    // Crear instancias manualmente (simulando la inyección de dependencias)
    InMemoryBlueprintPersistence persistence = new InMemoryBlueprintPersistence();
    BlueprintsServices blueprintService = new BlueprintsServices();

    // Simulamos la inyección de dependencias manualmente
    // (En Spring esto se haría automáticamente)
    blueprintService.setBlueprintsPersistence(persistence);

    System.out.println("=== PRUEBA DE FUNCIONALIDAD BLUEPRINTS SERVICES ===");
    System.out.println("(Simulando inyección de dependencias de Spring)\n");

    // Crear algunos blueprints de prueba
    Point[] points1 = { new Point(10, 10), new Point(20, 20), new Point(30, 30) };
    Blueprint bp1 = new Blueprint("john", "house_design", points1);

    Point[] points2 = { new Point(5, 5), new Point(15, 15), new Point(25, 25) };
    Blueprint bp2 = new Blueprint("john", "office_design", points2);

    Point[] points3 = { new Point(100, 100), new Point(200, 200) };
    Blueprint bp3 = new Blueprint("mary", "park_design", points3);

    // Registrar planos
    System.out.println("=== Registrando planos ===");
    blueprintService.addNewBlueprint(bp1);
    System.out.println("✓ Blueprint registrado: " + bp1);

    blueprintService.addNewBlueprint(bp2);
    System.out.println("✓ Blueprint registrado: " + bp2);

    blueprintService.addNewBlueprint(bp3);
    System.out.println("✓ Blueprint registrado: " + bp3);

    // Consultar planos específicos
    System.out.println("\n=== Consultando planos específicos ===");
    Blueprint foundBp = blueprintService.getBlueprint("john", "house_design");
    System.out.println("✓ Blueprint encontrado: " + foundBp + " con " + foundBp.getPoints().size() + " puntos");

    // Consultar planos por autor
    System.out.println("\n=== Consultando planos por autor ===");
    Set<Blueprint> johnBlueprints = blueprintService.getBlueprintsByAuthor("john");
    System.out.println("✓ Planos de john (" + johnBlueprints.size() + " total):");
    for (Blueprint bp : johnBlueprints) {
      System.out.println("  - " + bp + " con " + bp.getPoints().size() + " puntos");
    }

    // Consultar todos los planos
    System.out.println("\n=== Consultando todos los planos ===");
    Set<Blueprint> allBlueprints = blueprintService.getAllBlueprints();
    System.out.println("✓ Total de planos: " + allBlueprints.size());
    for (Blueprint bp : allBlueprints) {
      System.out.println("  - " + bp + " (autor: " + bp.getAuthor() + ")");
    }

    // Prueba de excepción - blueprint no encontrado
    System.out.println("\n=== Probando manejo de excepciones ===");
    try {
      blueprintService.getBlueprint("unknown", "unknown_design");
    } catch (BlueprintNotFoundException e) {
      System.out.println("✓ Excepción capturada correctamente: " + e.getMessage());
    }

    // Prueba de duplicados
    System.out.println("\n=== Probando blueprints duplicados ===");
    try {
      blueprintService.addNewBlueprint(bp1); // Intentar agregar duplicado
    } catch (BlueprintPersistenceException e) {
      System.out.println("✓ Excepción por duplicado capturada: " + e.getMessage());
    }

    System.out.println("\n=== PRUEBAS COMPLETADAS EXITOSAMENTE ===");
    System.out.println("✓ Inyección de dependencias: SIMULADA");
    System.out.println("✓ Persistencia en memoria: FUNCIONANDO");
    System.out.println("✓ Servicios de Blueprint: FUNCIONANDO");
    System.out.println("✓ Manejo de excepciones: FUNCIONANDO");
  }
}
