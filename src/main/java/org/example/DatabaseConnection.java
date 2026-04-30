package org.example;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * DatabaseConnection — Singleton JDBC connection manager for pharmacyDB.
 *
 * Design decisions:
 *  - Thread-safe Singleton via synchronized getInstance() prevents duplicate
 *    connections in multi-threaded Swing/JavaFX UI environments.
 *  - Connection validation before reuse: if a cached connection has been
 *    dropped (network blip, server restart), it is transparently re-established.
 *  - All credentials are constants here for clarity; in production move them
 *    to an external .properties file or environment variables.
 */
public class DatabaseConnection {

    // ------------------------------------------------------------------
    // Connection parameters — adjust if your SQL Server instance differs
    // ------------------------------------------------------------------
    private static final String SERVER   = "localhost";
    private static final int    PORT     = 1433;
    private static final String DATABASE = "pharmacyDB";
    private static final String USERNAME = "sa";               // ← change as needed
    private static final String PASSWORD = "123456"; // ← change as needed

    /**
     * Full JDBC URL.
     *
     * encrypt=true              — enables TLS encryption for the connection.
     * trustServerCertificate=true — accepts self-signed certificates without
     *                               requiring them to be in the Java trust store.
     */
    private static final String JDBC_URL = String.format(
            "jdbc:sqlserver://%s:%d;"
                    + "databaseName=%s;"
                    + "encrypt=true;"
                    + "trustServerCertificate=true;",
            SERVER, PORT, DATABASE
    );

    // ------------------------------------------------------------------
    // Singleton state
    // ------------------------------------------------------------------
    private static DatabaseConnection instance;   // the one and only instance
    private        Connection          connection; // the managed JDBC connection

    // ------------------------------------------------------------------
    // Private constructor — called only once
    // ------------------------------------------------------------------
    /**
     * Private constructor. Opens the physical JDBC connection to SQL Server.
     * Never call this directly — use {@link #getInstance()} instead.
     *
     * @throws SQLException if the driver cannot establish the connection.
     */
    private DatabaseConnection() throws SQLException {
        this.connection = DriverManager.getConnection(JDBC_URL, USERNAME, PASSWORD);
    }

    // ------------------------------------------------------------------
    // Singleton accessor
    // ------------------------------------------------------------------
    /**
     * Returns the single shared {@link DatabaseConnection}.
     *
     * Thread-safety: synchronized so that two threads starting up at the same
     * moment cannot each create their own instance.
     *
     * Connection resilience: if the cached connection is closed or invalid
     * (e.g. after a SQL Server restart) a new one is created transparently.
     *
     * @return the singleton DatabaseConnection instance.
     * @throws SQLException if a new connection cannot be opened.
     */
    public static synchronized DatabaseConnection getInstance() throws SQLException {
        if (instance == null || instance.getConnection().isClosed()) {
            instance = new DatabaseConnection();
            System.out.println("[DatabaseConnection] New connection established.");
        }
        return instance;
    }

    // ------------------------------------------------------------------
    // Public API
    // ------------------------------------------------------------------
    /**
     * Returns the underlying {@link Connection} object.
     * Pass this to your DAO / repository classes.
     *
     * @return active JDBC Connection.
     */
    public Connection getConnection() {
        return connection;
    }

    /**
     * Closes the underlying JDBC connection and clears the singleton,
     * allowing a fresh connection to be created on the next call to
     * {@link #getInstance()}.
     *
     * Call this when the application is shutting down.
     */
    public static synchronized void closeConnection() {
        if (instance != null) {
            try {
                if (instance.getConnection() != null && !instance.getConnection().isClosed()) {
                    instance.getConnection().close();
                    System.out.println("[DatabaseConnection] Connection closed.");
                }
            } catch (SQLException e) {
                System.err.println("[DatabaseConnection] Error while closing connection: " + e.getMessage());
            } finally {
                instance = null; // allow re-creation on next getInstance() call
            }
        }
    }

    // ------------------------------------------------------------------
    // Quick-test entry point
    // ------------------------------------------------------------------
    /**
     * Standalone test — run this class directly to verify JDBC connectivity.
     *
     * Expected output on success:
     *   [DatabaseConnection] New connection established.
     *   Connection Successful!
     *   Product Name    : Microsoft SQL Server
     *   Product Version : 16.00.xxxx
     *   Driver Name     : Microsoft JDBC Driver x.x for SQL Server
     *   [DatabaseConnection] Connection closed.
     */
    public static void main(String[] args) {
        System.out.println("Attempting to connect to pharmacyDB ...");

        DatabaseConnection dbConn = null;

        try {
            // Obtain the singleton instance (opens the connection on first call)
            dbConn = DatabaseConnection.getInstance();

            Connection conn = dbConn.getConnection();

            if (conn != null && !conn.isClosed()) {
                System.out.println("Connection Successful!");

                // Print useful server/driver metadata for diagnostics
                java.sql.DatabaseMetaData meta = conn.getMetaData();
                System.out.println("Product Name    : " + meta.getDatabaseProductName());
                System.out.println("Product Version : " + meta.getDatabaseProductVersion());
                System.out.println("Driver Name     : " + meta.getDriverName());
            } else {
                System.err.println("Connection object is null or already closed.");
            }

        } catch (SQLException e) {
            // Print a developer-friendly error breakdown
            System.err.println("Connection FAILED!");
            System.err.println("Message    : " + e.getMessage());
            System.err.println("SQL State  : " + e.getSQLState());
            System.err.println("Error Code : " + e.getErrorCode());

        } finally {
            // Always release the connection when done
            DatabaseConnection.closeConnection();
        }
    }
}


