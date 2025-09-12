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