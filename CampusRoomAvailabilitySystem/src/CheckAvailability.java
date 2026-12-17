import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class CheckAvailability {

    public static void checkAvailability() {
        System.out.println("\n--- CHECK ROOM AVAILABILITY ---");
        if (!DatabaseManager.printRooms()) {
            return;
        }
        int roomId = InputHelper.askInt("Enter Room ID: ");
        if (!DatabaseManager.roomExists(roomId)) {
            System.out.println("Room ID not found.");
            return;
        }

        String date = InputHelper.askValidDate();
        String start = InputHelper.askValidTime("Start time (HH:mm, example 09:00): ");
        String end = InputHelper.askValidTime("End time   (HH:mm, example 11:00): ");

        if (InputHelper.timeToMinutes(end) <= InputHelper.timeToMinutes(start)) {
            System.out.println("Invalid time: End time must be after Start time.");
            return;
        }

        String roomLabel = DatabaseManager.getRoomLabel(roomId);
        String classConflict = getClassConflict(roomId, date, start, end);
        String reservationConflict = getReservationConflict(roomId, date, start, end);

        if (!classConflict.isEmpty()) {
            System.out.println("\nRoom Currently Occupied");
            System.out.println(roomLabel + " | " + date + " | " + start + " - " + end);
            System.out.println("Class: " + classConflict);
        } else if (!reservationConflict.isEmpty()) {
            System.out.println("\nRoom Already Reserved");
            System.out.println(roomLabel + " | " + date + " | " + start + " - " + end);
            System.out.println("Reservation: " + reservationConflict);
        } else {
            System.out.println("\nAVAILABLE");
            System.out.println(roomLabel + " | " + date + " | " + start + " - " + end);

            String answer = InputHelper.askLine("Do you want to reserve this room? (yes/no): ");
            if (answer.equalsIgnoreCase("yes")) {
                String purpose = InputHelper.askLine("Purpose of reservation: ");
                if (purpose.isEmpty()) {
                    purpose = "General use";
                }
                ReserveRoom.submitReservation(roomId, date, start, end, purpose);
            } else {
                System.out.println("Okay. You can check another room or view the schedule.");
            }
        }
    }
    public static String getClassConflict(int roomId, String date, String start, String end) {
        try (PreparedStatement ps = DatabaseManager.conn.prepareStatement(
                "SELECT subject, teacher, start_time, end_time FROM schedules " +
                "WHERE room_id = ? AND date = ?")) {
            ps.setInt(1, roomId);
            ps.setString(2, date);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                String existStart = rs.getString("start_time");
                String existEnd = rs.getString("end_time");
                if (overlaps(start, end, existStart, existEnd)) {
                    return rs.getString("subject") + " (" +
                            existStart + " - " + existEnd + ", " + rs.getString("teacher") + ")";
                }
            }
        } catch (SQLException e) {
            System.out.println("Error checking class schedule: " + e.getMessage());
        }
        return "";
    }
    public static String getReservationConflict(int roomId, String date, String start, String end) {
        try (PreparedStatement ps = DatabaseManager.conn.prepareStatement(
                "SELECT reference_no, requested_by, purpose, start_time, end_time " +
                "FROM reservations WHERE room_id = ? AND date = ? AND status = 'APPROVED'")) {
            ps.setInt(1, roomId);
            ps.setString(2, date);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                String existStart = rs.getString("start_time");
                String existEnd = rs.getString("end_time");
                if (overlaps(start, end, existStart, existEnd)) {
                    return rs.getString("reference_no") + " - " +
                            rs.getString("purpose") + " by " + rs.getString("requested_by") +
                            " (" + existStart + " - " + existEnd + ")";
                }
            }
        } catch (SQLException e) {
            System.out.println("Error checking reservations: " + e.getMessage());
        }
        return "";
    }
    // Two time ranges overlap if the new start is before the existing end
    // AND the new end is after the existing start.
    // This works because times are in "HH:mm" format (example: 09:00 < 10:00).
    private static boolean overlaps(String newStart, String newEnd, String existStart, String existEnd) {
        return newStart.compareTo(existEnd) < 0 && newEnd.compareTo(existStart) > 0;
    }
}
