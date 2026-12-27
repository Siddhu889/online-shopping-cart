import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.DriverManager;
import java.sql.SQLException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

// Local setup only. Run via tools/create-demo-admin.sh from the backend directory.
public class CreateDemoAdmin {
    public static void main(String[] args) throws Exception {
        var input = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8));
        String user = input.readLine();
        String dbPassword = input.readLine();
        String password = input.readLine();
        if (user == null || user.isBlank() || dbPassword == null || dbPassword.isEmpty()
                || password == null || password.isBlank() || password.length() < 12
                || password.getBytes(StandardCharsets.UTF_8).length > 72
                || password.equals(dbPassword)) {
            throw new IllegalArgumentException("Use a separate demo password, 12 characters minimum and 72 bytes maximum.");
        }
        String url = System.getenv("DB_URL");
        if (url == null || url.isBlank()) {
            throw new IllegalArgumentException("DB_URL is required.");
        }
        var encoder = new BCryptPasswordEncoder(12);
        try (var connection = DriverManager.getConnection(url, user, dbPassword)) {
            if (!"cart_portfolio_demo".equals(connection.getCatalog())) {
                throw new IllegalStateException("Unexpected database. Stopping.");
            }
            connection.setAutoCommit(false);
            try (var check = connection.prepareStatement("SELECT COUNT(*) FROM admin");
                 var result = check.executeQuery()) {
                if (!result.next() || result.getLong(1) != 0) {
                    connection.rollback();
                    System.out.println("STOP - Admin table already contains data. No changes.");
                    return;
                }
            }
            String hash = encoder.encode(password);
            try (var insert = connection.prepareStatement(
                    "INSERT INTO admin (admin_name, email, phone_number, password) VALUES (?, ?, ?, ?)")) {
                insert.setString(1, "Demo Admin");
                insert.setString(2, "admin@example.com");
                insert.setString(3, "9000000001");
                insert.setString(4, hash);
                if (insert.executeUpdate() != 1) throw new SQLException("Insert failed");
            }
            try (var verify = connection.prepareStatement("SELECT password FROM admin WHERE email = ?")) {
                verify.setString(1, "admin@example.com");
                try (var result = verify.executeQuery()) {
                    if (!result.next() || !encoder.matches(password, result.getString(1))) {
                        connection.rollback();
                        throw new SQLException("Verification failed");
                    }
                }
            }
            connection.commit();
            System.out.println("PASS - Created and verified one local demo admin.");
        } catch (SQLException ex) {
            System.err.println("Database setup failed. SQL state " + ex.getSQLState() + ", code " + ex.getErrorCode());
            System.exit(1);
        }
    }
}
