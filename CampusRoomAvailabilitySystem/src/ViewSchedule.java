import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class ViewSchedule {

    public static void viewSchedule() {
        System.out.println("\n--- VIEW ROOM SCHEDULE (Daily) ---");
        if (!DatabaseManager.printRooms()) {
            return;
        }
        int roomId = InputHelper.askInt("Enter Room ID: ");
        if (!DatabaseManager.roomExists(roomId)) {
            System.out.println("Room ID not found.");
            return;
        }
        String date = InputHelper.askValidDate();
        String roomLabel = DatabaseManager.getRoomLabel(roomId);

        boolean hasSchedule = false;

        System.out.println("\nClasses in " + roomLabel + " on " + date + ":");
        try {
            PreparedStatement ps = DatabaseManager.conn.prepareStatement(
                    "SELECT subject, teacher, start_time, end_time FROM schedules " +
                    "WHERE room_id = ? AND date = ? ORDER BY start_time");
            ps.setInt(1, roomId);
            ps.setString(2, date);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                hasSchedule = true;
                System.out.println("  [OCCUPIED] " + rs.getString("start_time") + " - " +
                        rs.getString("end_time") + "  " + rs.getString("subject") +
                        " (" + rs.getString("teacher") + ")");
            }
            ps.close();
        } catch (SQLException e) {
            System.out.println("Error viewing schedule: " + e.getMessage());
        }

        System.out.println("\nApproved reservations in " + roomLabel + " on " + date + ":");
        try {
            PreparedStatement ps = DatabaseManager.conn.prepareStatement(
                    "SELECT reference_no, purpose, requested_by, start_time, end_time " +
                    "FROM reservations WHERE room_id = ? AND date = ? AND status = 'APPROVED' " +
                    "ORDER BY start_time");
            ps.setInt(1, roomId);
            ps.setString(2, date);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                hasSchedule = true;
                System.out.println("  [RESERVED] " + rs.getString("start_time") + " - " +
                        rs.getString("end_time") + "  " + rs.getString("purpose") +
                        " (" + rs.getString("reference_no") + ", by " + rs.getString("requested_by") + ")");
            }
            ps.close();
        } catch (SQLException e) {
            System.out.println("Error viewing reservations: " + e.getMessage());
        }

        if (!hasSchedule) {
            System.out.println("\nNo class or reservation on this date.");
            System.out.println("The room is AVAILABLE - use 'Check Room Availability' for a specific time.");
        }
    }
}
