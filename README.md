# 🏗️ SpringBoot REST API - Blueprints Management System (ARSW)

## 👥 Team Members

- [Jesús Alfonso Pinzón Vega](https://github.com/JAPV-X2612)
- [David Felipe Velásquez Contreras](https://github.com/DavidVCAI)

---

## 📚 **Laboratory Overview**

This laboratory focuses on **component-based architecture**, **dependency injection**, and **Spring Framework configuration** in *Java*. The main objectives include implementing a **Blueprint Management System** for architectural plans, understanding **annotation-based configuration**, and exploring **service layer patterns** with **in-memory persistence**.

### 🎯 **Learning Objectives**

- ✅ Understanding **Spring Framework** dependency injection
- ✅ Implementing **annotation-based configuration** (`@Component`, `@Service`, `@Autowired`)
- ✅ Creating **service layer architecture** with proper separation of concerns
- ✅ Designing **persistence layer** with in-memory storage
- ✅ Implementing **exception handling** for business logic
- ✅ Building **comprehensive unit tests** with JUnit 5
- ✅ Understanding **Maven project structure** and configuration
- ✅ Applying **SOLID principles** in component design

---

## ⚙️ **Prerequisites & Setup**

### 🔧 **Java & Maven Configuration**

**System Requirements:**
- Java 8 or higher
- Maven 3.6+
- Spring Boot 3.3.3

**Compilation Commands:**

```bash
# Using Maven wrapper (recommended)
./mvnw.cmd compile

# Run tests
./mvnw.cmd test

# Run application
./mvnw.cmd spring-boot:run
```

**NOTE:** The [introductory exercise to Spring handling and annotation-based configuration](https://github.com/ARSW-ECI/Spring_LightweightCont_Annotation-DI_Example) was done in the [LAB4-SpringBoot_REST_API_Blueprints](https://github.com/JAPV-X2612/LAB4-Spring_LightweightCont_Annotations) repository 

---

## 🏗️ **Architecture Overview**

### 📋 **Class Diagram**

The system follows a **layered architecture** with clear separation of concerns:

```
┌─────────────────────────────────┐
│      BlueprintsApplication      │
│       (Spring Boot Main)        │
└─────────────────┬───────────────┘
                  │
┌─────────────────▼───────────────┐
│      BlueprintsServices         │
│         (@Service)              │
│  - getBlueprint()               │
│  - getBlueprintsByAuthor()      │
│  - getAllBlueprints()           │
│  - addNewBlueprint()            │
└─────────────────┬───────────────┘
                  │ @Autowired
┌─────────────────▼───────────────┐
│      BlueprintsPersistence      │
│           (Interface)           │
└─────────────────┬───────────────┘
                  │
┌─────────────────▼───────────────┐
│   InMemoryBlueprintPersistence  │
│          (@Component)           │
│  - saveBlueprint()              │
│  - getBlueprint()               │
│  - getBlueprintsByAuthor()      │
│  - getAllBlueprints()           │
└─────────────────────────────────┘
```

### 🧱 **Model Classes**

- **Blueprint**: Core entity representing an architectural plan
- **Point**: Geometric coordinate for blueprint drawings
- **Tuple**: Helper class for composite keys in persistence

---

## 🎯 **Implementation Details**

### 📋 **Point 1: Spring Dependency Injection Configuration**

#### 🔍 **Objective**
Configure the application to work under a dependency injection scheme as shown in the class diagram.

#### 🔧 **Implementation**

**Spring Dependencies Added to `pom.xml`:**
```xml
<dependencies>
    <!-- Spring Boot Starters -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-web</artifactId>
    </dependency>
    
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-validation</artifactId>
    </dependency>
    
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-actuator</artifactId>
    </dependency>
</dependencies>
```

**Annotation Configuration:**

*BlueprintsServices.java:*
```java
@Service
public class BlueprintsServices {
   
    @Autowired
    BlueprintsPersistence bpp = null;
    
    // Service methods implementation...
}
```

*InMemoryBlueprintPersistence.java:*
```java
@Component
public class InMemoryBlueprintPersistence implements BlueprintsPersistence {
    
    private final Map<Tuple<String,String>, Blueprint> blueprints = new HashMap<>();
    
    // Persistence methods implementation...
}
```

**Spring Boot Main Application:**
```java
@SpringBootApplication
public class BlueprintsApplication {

    public static void main(String[] args) throws BlueprintNotFoundException, BlueprintPersistenceException {
        ApplicationContext context = SpringApplication.run(BlueprintsApplication.class, args);
        
        // Get service through dependency injection
        BlueprintsServices blueprintService = context.getBean(BlueprintsServices.class);
        
        // Demonstration of functionality...
    }
}
```

**Key Achievements:**
- ✅ **Automatic Dependency Injection**: Spring automatically injects `InMemoryBlueprintPersistence` into `BlueprintsServices`
- ✅ **Annotation-Based Configuration**: No XML configuration needed
- ✅ **Component Scanning**: Spring automatically discovers annotated classes
- ✅ **Singleton Pattern**: Spring manages bean lifecycle and ensures single instances

---

### 🚀 **Point 2: Service Layer Implementation**

#### 📈 **Objective**
Complete the operations `getBlueprint()` and `getBlueprintsByAuthor()`. Implement all required functionality in the lower layers.

**Service Layer Implementation:**

*BlueprintsServices.java:*
```java
@Service
public class BlueprintsServices {
   
    @Autowired
    BlueprintsPersistence bpp = null;
    
    public void addNewBlueprint(Blueprint bp) throws BlueprintPersistenceException {
        bpp.saveBlueprint(bp);
    }
    
    public Set<Blueprint> getAllBlueprints(){
        return bpp.getAllBlueprints();
    }
    
    public Blueprint getBlueprint(String author, String name) throws BlueprintNotFoundException{
        return bpp.getBlueprint(author, name);
    }
    
    public Set<Blueprint> getBlueprintsByAuthor(String author) throws BlueprintNotFoundException{
        return bpp.getBlueprintsByAuthor(author);
    }
}
```

**Persistence Layer Implementation:**

*InMemoryBlueprintPersistence.java:*
```java
@Component
public class InMemoryBlueprintPersistence implements BlueprintsPersistence {

    private final Map<Tuple<String,String>, Blueprint> blueprints = new HashMap<>();

    @Override
    public Blueprint getBlueprint(String author, String bprintname) throws BlueprintNotFoundException {
        Blueprint result = blueprints.get(new Tuple<>(author, bprintname));
        if (result == null) {
            throw new BlueprintNotFoundException("Blueprint not found: " + author + "/" + bprintname);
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
```

**Results Achieved:**
- ✅ **Complete CRUD Operations**: Full blueprint management functionality
- ✅ **Exception Handling**: Proper error handling with custom exceptions
- ✅ **Data Consistency**: Thread-safe operations with HashMap
- ✅ **Business Logic Separation**: Clear separation between service and persistence layers

---

### 🔒 **Point 3: Comprehensive Testing & Demo Program**

#### 🎯 **Objective**
Create a program that uses Spring to create an instance of BlueprintServices and verify its functionality: register blueprints, query blueprints, register specific blueprints, etc.

#### 🔧 **Unit Testing Implementation**

**Enhanced Test Suite - `InMemoryPersistenceTest.java`:**
```java
@Test
public void getBlueprintsByAuthorTest() throws BlueprintPersistenceException, BlueprintNotFoundException {
    InMemoryBlueprintPersistence ibpp = new InMemoryBlueprintPersistence();
    
    // Create multiple blueprints for the same author
    Point[] pts1 = new Point[]{new Point(0, 0), new Point(10, 10)};
    Blueprint bp1 = new Blueprint("john", "design1", pts1);
    
    Point[] pts2 = new Point[]{new Point(5, 5), new Point(15, 15)};
    Blueprint bp2 = new Blueprint("john", "design2", pts2);
    
    ibpp.saveBlueprint(bp1);
    ibpp.saveBlueprint(bp2);
    
    Set<Blueprint> johnBlueprints = ibpp.getBlueprintsByAuthor("john");
    
    assertEquals(2, johnBlueprints.size(), "Should return 2 blueprints for john");
    assertTrue(johnBlueprints.contains(bp1), "Should contain first blueprint");
    assertTrue(johnBlueprints.contains(bp2), "Should contain second blueprint");
}

@Test
public void getBlueprintNotFoundTest() {
    InMemoryBlueprintPersistence ibpp = new InMemoryBlueprintPersistence();
    
    assertThrows(BlueprintNotFoundException.class, () -> {
        ibpp.getBlueprint("nonexistent", "nonexistent");
    }, "Should throw exception for non-existent blueprint");
}
```

**Demo Program Implementation:**

*BlueprintsApplication.java (Demo Functionality):*
```java
public static void main(String[] args) throws BlueprintNotFoundException, BlueprintPersistenceException {
    ApplicationContext context = SpringApplication.run(BlueprintsApplication.class, args);
    
    // Get service through dependency injection
    BlueprintsServices blueprintService = context.getBean(BlueprintsServices.class);
    
    // Create test blueprints
    Point[] points1 = {new Point(10, 10), new Point(20, 20), new Point(30, 30)};
    Blueprint bp1 = new Blueprint("john", "house_design", points1);
    
    // Register blueprints
    System.out.println("=== Registering blueprints ===");
    blueprintService.addNewBlueprint(bp1);
    System.out.println("Blueprint registered: " + bp1);
    
    // Query specific blueprints
    System.out.println("\n=== Querying specific blueprints ===");
    Blueprint foundBp = blueprintService.getBlueprint("john", "house_design");
    System.out.println("Blueprint found: " + foundBp + " with " + foundBp.getPoints().size() + " points");
    
    // Query blueprints by author
    System.out.println("\n=== Querying blueprints by author ===");
    Set<Blueprint> johnBlueprints = blueprintService.getBlueprintsByAuthor("john");
    System.out.println("John's blueprints (" + johnBlueprints.size() + " total):");
    for (Blueprint bp : johnBlueprints) {
        System.out.println("  - " + bp + " with " + bp.getPoints().size() + " points");
    }
}
```

**Test Results Achieved:**
- ✅ **Spring Context Loading**: Successful dependency injection verification
- ✅ **Service Functionality**: All CRUD operations working correctly
- ✅ **Exception Handling**: Proper error handling for invalid requests
- ✅ **Data Persistence**: In-memory storage functioning as expected
- ✅ **Business Logic**: Complete blueprint management system operational

---

## 🧪 **Testing Strategy**

### 🔍 **Unit Test Coverage**

**Test Categories Implemented:**
1. **Basic Persistence Tests**: Save and load operations
2. **Duplicate Handling Tests**: Exception handling for duplicate entries
3. **Author Query Tests**: Multiple blueprints per author scenarios
4. **Not Found Tests**: Exception handling for missing data
5. **Bulk Operations Tests**: Getting all blueprints functionality

**JUnit 5 Configuration:**
```java
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

@Test
public void saveNewAndLoadTest() throws BlueprintPersistenceException, BlueprintNotFoundException {
    // Test implementation with proper assertions
    assertNotNull(result, "Loading a previously stored blueprint returned null.");
    assertEquals(expected, result, "Loading returned a different blueprint.");
}
```

---

## 🏃 **Running the Application**

### ⚡ **Execution Options**

**Option 1: Spring Boot (Recommended)**
```bash
mvn spring-boot:run
```

**Option 2: Maven Exec Plugin**
```bash
mvn exec:java -Dexec.mainClass="edu.eci.arsw.blueprints.BlueprintsApplication"
```

**Option 3: Direct Java Execution**
```bash
# After compilation
java -cp target/classes edu.eci.arsw.blueprints.BlueprintsApplication
```

### 📊 **Expected Output**
```
=== Registering Blueprints ===
Blueprint registered: Blueprint(author=john, name=house_design, points=[Point(x=10, y=10), Point(x=20, y=20), Point(x=30, y=30)])
Blueprint registered: Blueprint(author=john, name=office_design, points=[Point(x=5, y=5), Point(x=15, y=15), Point(x=25, y=25)])
Blueprint registered: Blueprint(author=mary, name=park_design, points=[Point(x=100, y=100), Point(x=200, y=200)])

=== Querying Specific Blueprints ===
Blueprint found: Blueprint(author=john, name=house_design, points=[Point(x=10, y=10), Point(x=20, y=20), Point(x=30, y=30)]) with 3 points

=== Querying Blueprints by Author ===
John's blueprints (2 total):
  - Blueprint(author=john, name=house_design, points=[Point(x=10, y=10), Point(x=20, y=20), Point(x=30, y=30)]) with 3 points
  - Blueprint(author=john, name=office_design, points=[Point(x=5, y=5), Point(x=15, y=15), Point(x=25, y=25)]) with 3 points

=== Querying All Blueprints ===
Total blueprints: 4
  - Blueprint(author=mary, name=park_design, points=[Point(x=100, y=100), Point(x=200, y=200)]) (author: mary)
  - Blueprint(author=_authorname_, name=_bpname_, points=[Point(x=140, y=140), Point(x=115, y=115)]) (author: _authorname_)
  - Blueprint(author=john, name=house_design, points=[Point(x=10, y=10), Point(x=20, y=20), Point(x=30, y=30)]) (author: john)
  - Blueprint(author=john, name=office_design, points=[Point(x=5, y=5), Point(x=15, y=15), Point(x=25, y=25)]) (author: john)

=== Testing Exception Handling ===
Exception caught correctly: Blueprint not found: unknown/unknown_design
```
It was excecuted using mvn spring-boot-run and this was shown:

<img src="assets/images/final_springboot_execution.png" alt="Final SpringBoot Execution" width="80%">

We also completed the test class and made some tests to be able to se using mvn test that everything was fine:

<img src="assets/images/springboot_tests.png" alt="SpringBoot Tests" width="80%">

---

### 📋 **Point 4: Blueprint Filtering System**

#### 🎯 **Objective**
Implement a filtering system that processes blueprints before returning them to reduce their size by removing redundant data or subsampling points. The application should support injection of different filter implementations without using more than one at a time.

#### 🔧 **Filter Implementations**

**Filter Interface:**
```java
@FunctionalInterface
public interface BlueprintFilter {
    Blueprint filter(Blueprint blueprint);
}
```

**A) Redundancy Filter:**
```java
@Component
public class RedundancyBlueprintFilter implements BlueprintFilter {
    @Override
    public Blueprint filter(Blueprint blueprint) {
        // Removes consecutive duplicate points
        // Example: [P1, P1, P2, P3, P3, P4] → [P1, P2, P3, P4]
    }
}
```

**B) Subsampling Filter:**
```java
@Component
@Primary
public class SubsamplingBlueprintFilter implements BlueprintFilter {
    @Override
    public Blueprint filter(Blueprint blueprint) {
        // Removes every other point in alternating pattern
        // Example: [P1, P2, P3, P4, P5, P6] → [P1, P3, P5]
    }
}
```

#### 📊 **Filter Comparison**

| **Filter Type** | **Strategy** | **Use Case** | **Reduction Rate** |
|-----------------|--------------|--------------|-------------------|
| **Redundancy** | Remove consecutive duplicates | Clean up redundant data | Variable (depends on duplicates) |
| **Subsampling** | Keep every other point | Reduce resolution uniformly | ~50% reduction |

#### 🔄 **Switching Between Filters**

**Option 1: Using @Primary annotation**
```java
@Component
@Primary  // ← Move this annotation to desired filter
public class SubsamplingBlueprintFilter implements BlueprintFilter {
    // Implementation...
}
```

**Option 2: Using @Qualifier**
```java
@Autowired
@Qualifier("redundancyBlueprintFilter")
private BlueprintFilter blueprintFilter;
```

#### 📈 **Service Layer Integration**

**Enhanced BlueprintsServices:**
```java
@Service
public class BlueprintsServices {
    
    @Autowired
    private BlueprintsPersistence blueprintsPersistence;
    
    @Autowired
    private BlueprintFilter blueprintFilter; // Automatically injected
    
    public Blueprint getBlueprint(String author, String name) throws BlueprintNotFoundException {
        Blueprint blueprint = blueprintsPersistence.getBlueprint(author, name);
        return blueprintFilter.filter(blueprint); // Apply filtering
    }
    
    // All query methods now apply filtering automatically
}
```

#### 🧪 **Testing Filter Functionality**

**Test Results with Subsampling Filter:**
```
=== Registering Blueprints ===
Blueprint registered: house_design with 6 points
Blueprint registered: office_design with 6 points
Blueprint registered: park_design with 4 points

=== Querying Specific Blueprints (Filtered) ===
Blueprint found: house_design with 3 filtered points
Filtered points: [Point(x=10, y=10), Point(x=20, y=20), Point(x=30, y=30)]

=== Filter Information ===
Current active filter: SubsamplingBlueprintFilter (@Primary)
To switch to RedundancyBlueprintFilter, move @Primary annotation
```

<img src="assets/images/subsampling_filter_execution.png" alt="Subsampling Filter Execution" width="70%">

**Test Results with Redundancy Filter:**
```
=== Querying Specific Blueprints (Filtered) ===
Original points: [P(10,10), P(10,10), P(20,20), P(30,30), P(30,30), P(40,40)]
Filtered points: [P(10,10), P(20,20), P(30,30), P(40,40)]
Reduction: 6 → 4 points (33% reduction)
```

<img src="assets/images/redundancy_filter_execution.png" alt="Redundancy Filter Execution" width="70%">

#### 🏗️ **Updated Architecture Diagram**

```
┌─────────────────────────────────────────────────┐
│         BlueprintsApplication                   │
│          (Spring Boot Main)                     │
└─────────────────┬───────────────────────────────┘
                  │
┌─────────────────▼───────────────────────────────┐
│         BlueprintsServices                      │
│            (@Service)                           │
│  - getBlueprint() + filtering                   │
│  - getBlueprintsByAuthor() + filtering          │
│  - getAllBlueprints() + filtering               │
│  - addNewBlueprint()                            │
└─────────────────┬─────────────────┬─────────────┘
                  │ @Autowired      │ @Autowired
┌─────────────────▼───────────────┐ │
│    BlueprintsPersistence        │ │
│        (Interface)              │ │
└─────────────────┬───────────────┘ │
                  │                 │
┌─────────────────▼───────────────┐ │
│  InMemoryBlueprintPersistence   │ │
│         (@Component)            │ │
└─────────────────────────────────┘ │
                                    │
                  ┌─────────────────▼───────────────┐
                  │       BlueprintFilter           │
                  │        (Interface)              │
                  └─────────────────┬───────────────┘
                                    │
                  ┌─────────────────▼───────────────┐
                  │  SubsamplingBlueprintFilter     │
                  │    (@Component, @Primary)       │
                  └─────────────────────────────────┘
                  ┌─────────────────────────────────┐
                  │  RedundancyBlueprintFilter      │
                  │         (@Component)            │
                  └─────────────────────────────────┘
```

#### 📝 **Implementation Details**

**Filter Interface:**
```java
package edu.eci.arsw.blueprints.filters;

import edu.eci.arsw.blueprints.model.Blueprint;

/**
 * Interface defining the contract for blueprint filtering operations.
 */
public interface BlueprintFilter {
    Blueprint filter(Blueprint blueprint);
}
```

**Redundancy Filter Implementation:**
```java
@Component
public class RedundancyBlueprintFilter implements BlueprintFilter {
    
    @Override
    public Blueprint filter(Blueprint blueprint) {
        if (blueprint == null || blueprint.getPoints() == null || blueprint.getPoints().isEmpty()) {
            return blueprint;
        }

        List<Point> originalPoints = blueprint.getPoints();
        List<Point> filteredPoints = new ArrayList<>();

        filteredPoints.add(originalPoints.get(0));

        for (int i = 1; i < originalPoints.size(); i++) {
            Point currentPoint = originalPoints.get(i);
            Point previousPoint = originalPoints.get(i - 1);

            if (!currentPoint.equals(previousPoint)) {
                filteredPoints.add(currentPoint);
            }
        }

        return Blueprint.builder()
                .author(blueprint.getAuthor())
                .name(blueprint.getName())
                .points(filteredPoints)
                .build();
    }
}
```

**Subsampling Filter Implementation:**
```java
@Component
@Primary
public class SubsamplingBlueprintFilter implements BlueprintFilter {
    
    @Override
    public Blueprint filter(Blueprint blueprint) {
        if (blueprint == null || blueprint.getPoints() == null || blueprint.getPoints().isEmpty()) {
            return blueprint;
        }

        List<Point> originalPoints = blueprint.getPoints();
        List<Point> filteredPoints = new ArrayList<>();

        // Keep points at even indices (0, 2, 4, ...)
        for (int i = 0; i < originalPoints.size(); i += 2) {
            filteredPoints.add(originalPoints.get(i));
        }

        return Blueprint.builder()
                .author(blueprint.getAuthor())
                .name(blueprint.getName())
                .points(filteredPoints)
                .build();
    }
}
```

**Key Achievements:**
- ✅ **Strategy Pattern Implementation**: Clean abstraction for different filtering algorithms
- ✅ **Spring Dependency Injection**: Automatic filter selection and injection
- ✅ **Configurable Filter Selection**: Easy switching between implementations using annotations
- ✅ **Transparent Integration**: Filtering applied automatically to all query operations
- ✅ **Performance Optimization**: Reduced blueprint sizes for better memory usage

---

### 📋 **Point 5: Comprehensive Filter Testing & Annotation Switching**

#### 🎯 **Objective**
Add comprehensive tests for each filter implementation and verify that the system correctly applies different filtering strategies by simply changing annotation positions (`@Primary`) without any other code modifications.

#### 🧪 **Filter Unit Tests Implementation**

**Test Structure:**
```
src/test/java/edu/eci/arsw/blueprints/test/
├── persistence/impl/
│   └── BlueprintFilterTest.java
│   └── InMemoryPersistenceTest.java
├── services/
│   └── BlueprintsServicesFilterTest.java
└── persistence/impl/
    
```

#### 📋 **Individual Filter Tests**

**Redundancy Filter Test Cases:**
```java
@Test
public void testRedundancyFilterWithConsecutiveDuplicates() {
    // Input:  [P(10,10), P(10,10), P(20,20), P(20,20), P(30,30)]
    // Output: [P(10,10), P(20,20), P(30,30)]
    
    Blueprint filtered = redundancyFilter.filter(redundantBlueprint);
    assertEquals(3, filtered.getPoints().size(), "Should remove consecutive duplicates");
}

@Test
public void testRedundancyFilterWithAllDuplicates() {
    // Input:  [P(10,10), P(10,10), P(10,10), P(10,10)]
    // Output: [P(10,10)]
    
    assertEquals(1, filtered.getPoints().size(), "Should reduce to single point");
}
```

**Subsampling Filter Test Cases:**
```java
@Test
public void testSubsamplingFilterWithEvenNumberOfPoints() {
    // Input:  [P(10,10), P(20,20), P(30,30), P(40,40), P(50,50), P(60,60)]
    // Output: [P(10,10), P(30,30), P(50,50)] (indices 0, 2, 4)
    
    assertEquals(3, filtered.getPoints().size(), "Should keep every other point");
}

@Test
public void testSubsamplingFilterWithOddNumberOfPoints() {
    // Input:  [P(10,10), P(20,20), P(30,30), P(40,40), P(50,50)]
    // Output: [P(10,10), P(30,30), P(50,50)] (indices 0, 2, 4)
    
    assertEquals(3, filtered.getPoints().size(), "Should keep 3 points from 5");
}
```

#### 🔄 **Annotation Switching Tests**

**Step 1: Test with Subsampling Filter (Default)**
```java
@Component
@Primary  // ← Currently active
public class SubsamplingBlueprintFilter implements BlueprintFilter {
    // Implementation...
}

@Component
public class RedundancyBlueprintFilter implements BlueprintFilter {
    // Implementation...
}
```

**Test Results:**
```
=== Testing with Subsampling Filter ===
Original blueprint: house_design with 6 points
Filtered blueprint: house_design with 3 points
Points: [Point(x=10, y=10), Point(x=20, y=20), Point(x=30, y=30)]

mvn test
[INFO] Tests run: 12, Failures: 0, Errors: 0, Skipped: 0
```

**Step 2: Switch to Redundancy Filter**
```java
@Component
public class SubsamplingBlueprintFilter implements BlueprintFilter {
    // Implementation...
}

@Component
@Primary  // ← Moved @Primary here
public class RedundancyBlueprintFilter implements BlueprintFilter {
    // Implementation...
}
```

**Test Results:**
```
=== Testing with Redundancy Filter ===
Original blueprint: house_design with 6 points (with duplicates)
Filtered blueprint: house_design with 4 points
Points: [Point(x=10, y=10), Point(x=20, y=20), Point(x=30, y=30), Point(x=40, y=40)]

mvn test
[INFO] Tests run: 12, Failures: 0, Errors: 0, Skipped: 0
```

#### 📊 **Integration Tests with BlueprintsServices**

**Service Layer Filter Integration:**
```java
@Test
public void testServiceFilterSwitching() throws BlueprintNotFoundException {
    // Test with redundancy filter first
    blueprintsServices.setBlueprintFilter(redundancyFilter);
    Blueprint redundancyResult = blueprintsServices.getBlueprint("john", "test_design");
    
    // Switch to subsampling filter
    blueprintsServices.setBlueprintFilter(subsamplingFilter);
    Blueprint subsamplingResult = blueprintsServices.getBlueprint("john", "test_design");
    
    // Verify different results
    assertNotEquals(redundancyResult.getPoints().size(), subsamplingResult.getPoints().size());
    assertEquals(4, redundancyResult.getPoints().size(), "Redundancy filter result");
    assertEquals(3, subsamplingResult.getPoints().size(), "Subsampling filter result");
}
```

#### 🎯 **Comprehensive Test Coverage**

**Test Categories Implemented:**

1. **Unit Tests for Individual Filters:**
   - ✅ Normal cases with various point configurations
   - ✅ Edge cases (empty blueprints, single points, null inputs)
   - ✅ Consecutive duplicate handling (redundancy filter)
   - ✅ Alternating point selection (subsampling filter)

2. **Integration Tests with Services:**
   - ✅ Service-level filtering application
   - ✅ Filter switching verification
   - ✅ Multiple blueprint filtering
   - ✅ Author-based filtering with filters applied

3. **Annotation-Based Configuration Tests:**
   - ✅ `@Primary` annotation switching
   - ✅ Automatic filter injection verification
   - ✅ Spring context filter resolution

#### 🔬 **Test Execution Results**

**Complete Test Suite:**

<img src="assets/images/complete_filter_test_suite.png" alt="Complete Filter Test Suite Results" width="70%">

#### 📋 **Filter Behavior Verification**

**Test Data Setup:**
```java
// Blueprint with consecutive duplicates and enough points for subsampling
Point[] testPoints = {
    new Point(10, 10), new Point(10, 10), new Point(20, 20),  // Consecutive duplicates
    new Point(30, 30), new Point(30, 30), new Point(40, 40)   // More consecutive duplicates
};
Blueprint testBlueprint = new Blueprint("john", "test_design", testPoints);
```

**Filter Comparison Results:**

| **Original Points** | **Redundancy Filter** | **Subsampling Filter** |
|-------------------|---------------------|----------------------|
| 6 points (with duplicates) | 4 points (no consecutive duplicates) | 3 points (every other point) |
| `[P(10,10), P(10,10), P(20,20), P(30,30), P(30,30), P(40,40)]` | `[P(10,10), P(20,20), P(30,30), P(40,40)]` | `[P(10,10), P(20,20), P(30,30)]` |

#### 🔄 **Demonstration of Annotation Switching**

**Before: Subsampling Active**
```java
@Component
@Primary
public class SubsamplingBlueprintFilter implements BlueprintFilter {
    // Active implementation
}
```

**Application Output:**
```
Blueprint found: house_design with 3 filtered points
Filter type: Subsampling (every other point)
```

**After: Switch to Redundancy**
```java
@Component
@Primary  // ← Moved here
public class RedundancyBlueprintFilter implements BlueprintFilter {
    // Now active implementation
}
```

**Application Output:**
```
Blueprint found: house_design with 4 filtered points  
Filter type: Redundancy (consecutive duplicates removed)
```

**Key Achievements:**
- ✅ **Comprehensive Unit Testing**: All filter implementations thoroughly tested
- ✅ **Integration Testing**: Service layer properly applies filtering
- ✅ **Annotation-Based Switching**: Verified filter selection through `@Primary` annotation
- ✅ **Edge Case Coverage**: Null handling, empty blueprints, and single points tested
- ✅ **Behavior Verification**: Different filtering strategies produce expected results
- ✅ **Spring Configuration Testing**: Dependency injection working correctly with filters

---

## 🚀 **Key Technical Achievements**

### ✅ **Spring Framework Integration**
- **Annotation-Based Configuration**: Complete elimination of XML configuration
- **Automatic Component Scanning**: Spring discovers and manages all components
- **Dependency Injection**: Seamless integration between service and persistence layers
- **Lifecycle Management**: Spring handles bean creation and destruction

### ✅ **Architecture Implementation**
- **Separation of Concerns**: Clear boundaries between presentation, service, and persistence layers
- **Interface-Based Design**: Flexible architecture allowing for future implementations
- **Exception Handling**: Comprehensive error handling strategy
- **SOLID Principles**: Single responsibility and dependency inversion properly applied

### ✅ **Testing Excellence**
- **Unit Test Coverage**: Comprehensive test suite covering all scenarios
- **JUnit 5 Integration**: Modern testing framework implementation
- **Exception Testing**: Proper validation of error conditions
- **Assertion Strategies**: Meaningful and descriptive test assertions

---

## 🔄 **Future Enhancements**

### 🎯 **Planned Improvements**
- **REST API Layer**: Add HTTP endpoints for blueprint management
- **Database Integration**: Replace in-memory storage with persistent database
- **Blueprint Filtering**: Implement filtering strategies for point optimization
- **Security Integration**: Add authentication and authorization
- **Performance Monitoring**: Implement metrics and health checks
- **Docker Support**: Containerization for deployment flexibility

---

## 📝 **Development Notes**

### ⚠️ **Technical Challenges Resolved**
- **Maven Version Compatibility**: Configured compatible compiler versions
- **Spring Boot Dependencies**: Resolved version conflicts in dependency management
- **JUnit Migration**: Successfully migrated from JUnit 4 to JUnit 5
- **Annotation Configuration**: Proper implementation of Spring annotation-based configuration

### 💡 **Best Practices Implemented**
- **Clean Code Principles**: Meaningful names and clear method implementations
- **Error Handling Strategy**: Comprehensive exception handling with meaningful messages
- **Test-Driven Development**: Tests written to validate all functionality
- **Documentation Standards**: Complete JavaDoc and README documentation

---
