package edu.eci.arsw.blueprints.persistence.impl;

import edu.eci.arsw.blueprints.model.Blueprint;
import edu.eci.arsw.blueprints.model.Point;
import edu.eci.arsw.blueprints.persistence.BlueprintNotFoundException;
import edu.eci.arsw.blueprints.persistence.BlueprintPersistenceException;
import edu.eci.arsw.blueprints.persistence.BlueprintsPersistence;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.HashSet;
import org.springframework.stereotype.Component;

/**
 * In-memory implementation of the BlueprintsPersistence interface.
 * This class provides a simple storage mechanism using HashMap for development and testing purposes.
 * Blueprints are stored in memory and will be lost when the application stops.
 *
 * @author Jesús Pinzón & David Velásquez
 * @version 1.0
 * @since 2025-09-12
 */
@Component
public class InMemoryBlueprintPersistence implements BlueprintsPersistence {

    private final Map<Tuple<String, String>, Blueprint> blueprints = new HashMap<>();

    /**
     * Constructs an InMemoryBlueprintPersistence with initial stub data.
     * Loads sample blueprint data for testing and demonstration purposes.
     */
    public InMemoryBlueprintPersistence() {
        // Load stub data for testing purposes
        Point[] points = new Point[] { new Point(140, 140), new Point(115, 115) };
        Blueprint blueprint = new Blueprint("_authorname_", "_bpname_ ", points);
        blueprints.put(new Tuple<>(blueprint.getAuthor(), blueprint.getName()), blueprint);
    }

    @Override
    public void saveBlueprint(Blueprint blueprint) throws BlueprintPersistenceException {
        if (blueprints.containsKey(new Tuple<>(blueprint.getAuthor(), blueprint.getName()))) {
            throw new BlueprintPersistenceException("The given blueprint already exists: " + blueprint);
        } else {
            blueprints.put(new Tuple<>(blueprint.getAuthor(), blueprint.getName()), blueprint);
        }
    }

    @Override
    public Blueprint getBlueprint(String author, String blueprintName) throws BlueprintNotFoundException {
        Blueprint result = blueprints.get(new Tuple<>(author, blueprintName));
        if (result == null) {
            throw new BlueprintNotFoundException("Blueprint not found: " + author + "/" + blueprintName);
        }
        return result;
    }

    @Override
    public Set<Blueprint> getAllBlueprints() {
        return new HashSet<>(blueprints.values());
    }

    @Override
    public Set<Blueprint> getBlueprintsByAuthor(String author) throws BlueprintNotFoundException {
        Set<Blueprint> authorBlueprints = new HashSet<>();
        for (Blueprint blueprint : blueprints.values()) {
            if (blueprint.getAuthor().equals(author)) {
                authorBlueprints.add(blueprint);
            }
        }
        if (authorBlueprints.isEmpty()) {
            throw new BlueprintNotFoundException("No blueprints found for author: " + author);
        }
        return authorBlueprints;
    }
}
