import java.sql.SQLException;

public class CampusRoomAvailabilitySystem {

    public static String currentUser = "";
    public static String currentRole = "";

    public static void main(String[] args) {
        DatabaseManager.connectDatabase();
        DatabaseManager.createTables();
        DatabaseManager.insertSampleDataIfNeeded();

        Login.login();

        if (currentUser.isEmpty()) {
            System.out.println("\nProgram ended. END");
        } else {
            MainMenu.mainMenu();
            System.out.println("\nThank you for using the Campus Room Availability System. END");
        }

        try {
            if (DatabaseManager.conn != null) {
                DatabaseManager.conn.close();
            }
        } catch (SQLException e) {
            System.out.println("Error closing database: " + e.getMessage());
        }
    }
}
