import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class CancelReservation {

    public static void cancelReservation() {
        System.out.println("\n--- CANCEL RESERVATION ---");

        boolean found = false;
        try {
            PreparedStatement ps;
            if (CampusRoomAvailabilitySystem.currentRole.equals("FACULTY")) {
                ps = DatabaseManager.conn.prepareStatement(
                        "SELECT r.reference_no, rm.room_number, rm.building, r.date, " +
                        "r.start_time, r.end_time, r.purpose, r.requested_by " +
                        "FROM reservations r JOIN rooms rm ON r.room_id = rm.id " +
                        "WHERE r.status = 'APPROVED' ORDER BY r.date, r.start_time");
            } else {
                ps = DatabaseManager.conn.prepareStatement(
                        "SELECT r.reference_no, rm.room_number, rm.building, r.date, " +
                        "r.start_time, r.end_time, r.purpose, r.requested_by " +
                        "FROM reservations r JOIN rooms rm ON r.room_id = rm.id " +
                        "WHERE r.status = 'APPROVED' AND r.requested_by = ? " +
                        "ORDER BY r.date, r.start_time");
                ps.setString(1, CampusRoomAvailabilitySystem.currentUser);
            }
            ResultSet rs = ps.executeQuery();
            System.out.println("Approved reservations:");
            while (rs.next()) {
                found = true;
                System.out.println("  " + rs.getString("reference_no") + " | Room " +
                        rs.getString("room_number") + " (" + rs.getString("building") + ") | " +
                        rs.getString("date") + " " + rs.getString("start_time") + "-" +
                        rs.getString("end_time") + " | " + rs.getString("purpose") +
                        " | by " + rs.getString("requested_by"));
            }
            ps.close();
        } catch (SQLException e) {
            System.out.println("Error listing reservations: " + e.getMessage());
        }

        if (!found) {
            System.out.println("No approved reservation to cancel.");
            return;
        }

        String referenceNo = InputHelper.askLine("Enter Reference No. to cancel (example RES-0001): ");

        try {
            PreparedStatement ps = DatabaseManager.conn.prepareStatement(
                    "SELECT requested_by, status FROM reservations WHERE reference_no = ?");
            ps.setString(1, referenceNo);
            ResultSet rs = ps.executeQuery();

            if (!rs.next()) {
                System.out.println("Reservation not found.");
                ps.close();
                return;
            }
            String owner = rs.getString("requested_by");
            String status = rs.getString("status");
            ps.close();

            if (!status.equals("APPROVED")) {
                System.out.println("This reservation cannot be cancelled. Status: " + status);
                return;
            }
            if (!CampusRoomAvailabilitySystem.currentRole.equals("FACULTY") && !owner.equals(CampusRoomAvailabilitySystem.currentUser)) {
                System.out.println("You can only cancel your own reservation.");
                return;
            }

            PreparedStatement psUpdate = DatabaseManager.conn.prepareStatement(
                    "UPDATE reservations SET status = 'CANCELLED' WHERE reference_no = ?");
            psUpdate.setString(1, referenceNo);
            psUpdate.executeUpdate();
            psUpdate.close();

            System.out.println("\nReservation " + referenceNo + " cancelled.");
            System.out.println("The room is AVAILABLE again for that time slot (unless a class uses it).");
            System.out.println("[NOTIFICATION] Cancellation sent to " + owner + ".");

        } catch (SQLException e) {
            System.out.println("Error cancelling reservation: " + e.getMessage());
        }
    }
}
