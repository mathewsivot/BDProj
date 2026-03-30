package util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConnectionFactory {
    private static final String SERVER_URL = System.getenv().getOrDefault(
        "BDPROJ_DB_SERVER_URL",
        "jdbc:mysql://localhost:3306/?serverTimezone=UTC&useSSL=false&allowPublicKeyRetrieval=true"
    );
    private static final String URL = System.getenv().getOrDefault(
        "BDPROJ_DB_URL",
        "jdbc:mysql://localhost:3306/bd_eventos?serverTimezone=UTC&useSSL=false&allowPublicKeyRetrieval=true"
    );
    private static final String USER = System.getenv().getOrDefault("BDPROJ_DB_USER", "root");
    private static final String PASS = System.getenv().getOrDefault("BDPROJ_DB_PASS", "root");

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }

    public static Connection getServerConnection() throws SQLException {
        return DriverManager.getConnection(SERVER_URL, USER, PASS);
    }
}
