# Spring Boot Demo Application

## Database Configuration

This application uses SQLite as the database, configured to store the database file at `${project.basedir}/data/quickbite.db`.

### Creating the Data Folder at Runtime

The SQLite database will be created automatically when the application starts. However, you may want to ensure the `data` directory exists:

#### Option 1: Manual Creation

Create the `data` folder manually in your project root directory:

```bash
mkdir data
```

#### Option 2: Automatic Creation (Recommended)

The application will automatically create the necessary directories when the database connection is established. No manual intervention is required.

#### Option 3: Using Application Code

If you want to ensure the directory exists programmatically, you can add this to your main application class:

```java
@PostConstruct
public void createDataDirectory() {
    Path dataPath = Paths.get("data");
    if (!Files.exists(dataPath)) {
        try {
            Files.createDirectories(dataPath);
            System.out.println("Created data directory: " + dataPath.toAbsolutePath());
        } catch (IOException e) {
            System.err.println("Failed to create data directory: " + e.getMessage());
        }
    }
}
```

## Running the Application

1. Navigate to the project directory
2. Run: `mvn spring-boot:run`
3. Access the application at: `http://localhost:8080`
4. View Swagger documentation at: `http://localhost:8080/swagger-ui.html`

The SQLite database file `quickbite.db` will be created automatically in the `data` folder when the application first runs.
