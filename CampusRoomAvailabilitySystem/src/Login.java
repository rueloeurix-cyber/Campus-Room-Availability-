import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class Login {

    public static void login() {
        while (true) {
            System.out.println("\n========================================");
            System.out.println("   CAMPUS ROOM AVAILABILITY SYSTEM");
            System.out.println("   PUP San Pedro Campus");
            System.out.println("========================================");
            String username = InputHelper.askLine("Username (type 'exit' to quit): ");
            if (username.equalsIgnoreCase("exit")) {
                return;
            }
            String password = InputHelper.askLine("Password: ");

            try (PreparedStatement ps = DatabaseManager.conn.prepareStatement(
                    "SELECT role FROM users WHERE username = ? AND password = ?")) {
                ps.setString(1, username);
                ps.setString(2, password);
                ResultSet rs = ps.executeQuery();

                if (rs.next()) {
                    CampusRoomAvailabilitySystem.currentUser = username;
                    CampusRoomAvailabilitySystem.currentRole = rs.getString("role");
                    System.out.println("\nLogin successful!");
                    System.out.println("Welcome, " + CampusRoomAvailabilitySystem.currentUser + " (" + CampusRoomAvailabilitySystem.currentRole + ")");

                    if (CampusRoomAvailabilitySystem.currentRole.equals("FACULTY")) {
                        System.out.println("You can access the Faculty Dashboard from the Main Menu.");
                    }
                    return;
                } else {
                    System.out.println("\nInvalid credentials. Please try again.");
                }
            } catch (SQLException e) {
                System.out.println("Error during login: " + e.getMessage());
            }
        }
    }
}
