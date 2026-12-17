import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class ReserveRoom {

    public static void reserveRoom() {
        System.out.println("\n--- RESERVE A ROOM ---");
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

        String purpose = InputHelper.askLine("Purpose of reservation: ");
        if (purpose.isEmpty()) {
            purpose = "General use";
        }

        submitReservation(roomId, date, start, end, purpose);
    }
    public static void submitReservation(int roomId, String date, String start, String end, String purpose) {
        if (CampusRoomAvailabilitySystem.currentUser.isEmpty()) {
            System.out.println("\nReservation Not Approved: You must log in first.");
            return;
        }

        int durationMinutes = InputHelper.timeToMinutes(end) - InputHelper.timeToMinutes(start);
        if (durationMinutes <= 0) {
            System.out.println("\nReservation Not Approved: End time must be after Start time.");
            return;
        }
        if (durationMinutes > 4 * 60) {
            System.out.println("\nReservation Not Approved: Maximum reservation is 4 hours.");
            return;
        }

        String classConflict = CheckAvailability.getClassConflict(roomId, date, start, end);
        if (!classConflict.isEmpty()) {
            System.out.println("\nReservation Not Approved");
            System.out.println("Room Currently Occupied: " + classConflict);
            System.out.println("Please try another slot / check another room.");
            return;
        }

        String reservationConflict = CheckAvailability.getReservationConflict(roomId, date, start, end);
        if (!reservationConflict.isEmpty()) {
            System.out.println("\nReservation Not Approved");
            System.out.println("Room Already Reserved: " + reservationConflict);
            System.out.println("Please try another slot / check another room.");
            return;
        }

        try {
            PreparedStatement ps = DatabaseManager.conn.prepareStatement(
                    "INSERT INTO reservations " +
                    "(room_id, requested_by, date, start_time, end_time, purpose, status) " +
                    "VALUES (?, ?, ?, ?, ?, ?, 'APPROVED')",
                    Statement.RETURN_GENERATED_KEYS);
            ps.setInt(1, roomId);
            ps.setString(2, CampusRoomAvailabilitySystem.currentUser);
            ps.setString(3, date);
            ps.setString(4, start);
            ps.setString(5, end);
            ps.setString(6, purpose);
            ps.executeUpdate();

            ResultSet keys = ps.getGeneratedKeys();
            int newId = 0;
            if (keys.next()) {
                newId = keys.getInt(1);
            }
            String referenceNo = String.format("RES-%04d", newId);
            PreparedStatement psUpdate = DatabaseManager.conn.prepareStatement(
                    "UPDATE reservations SET reference_no = ? WHERE id = ?");
            psUpdate.setString(1, referenceNo);
            psUpdate.setInt(2, newId);
            psUpdate.executeUpdate();
            psUpdate.close();
            ps.close();

            System.out.println("\n========================================");
            System.out.println(" RESERVATION CONFIRMED");
            System.out.println("----------------------------------------");
            System.out.println(" Reference No. : " + referenceNo);
            System.out.println(" Room          : " + DatabaseManager.getRoomLabel(roomId));
            System.out.println(" Date          : " + date);
            System.out.println(" Time          : " + start + " - " + end);
            System.out.println(" Purpose       : " + purpose);
            System.out.println(" Requested by  : " + CampusRoomAvailabilitySystem.currentUser);
            System.out.println(" Status        : RESERVED");
            System.out.println("========================================");
            System.out.println("The room is now saved as RESERVED in the database.");

            // Real Email/SMS sending needs an external service, so this only prints.
            System.out.println("[NOTIFICATION] Confirmation sent to " + CampusRoomAvailabilitySystem.currentUser +
                    " about " + referenceNo + ".");

        } catch (SQLException e) {
            System.out.println("Error saving reservation: " + e.getMessage());
        }
    }
}
