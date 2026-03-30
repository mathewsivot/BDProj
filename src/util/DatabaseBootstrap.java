package util;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public final class DatabaseBootstrap {
    private DatabaseBootstrap() {
    }

    public static void ensureSchema() throws SQLException, IOException {
        Path scriptPath = Path.of("sql", "schema_bd_eventos.sql");
        String script = Files.readString(scriptPath, StandardCharsets.UTF_8);
        String[] statements = script.split(";");

        try (Connection connection = ConnectionFactory.getServerConnection();
             Statement statement = connection.createStatement()) {
            for (String rawStatement : statements) {
                String sql = cleanStatement(rawStatement);
                if (!sql.isBlank()) {
                    statement.execute(sql);
                }
            }
        }
    }

    private static String cleanStatement(String rawStatement) {
        StringBuilder builder = new StringBuilder();
        for (String line : rawStatement.lines().toList()) {
            String trimmed = line.trim();
            if (!trimmed.startsWith("--")) {
                builder.append(line).append('\n');
            }
        }
        return builder.toString().trim();
    }
}
