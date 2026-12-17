import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class FacultyDashboard {

    public static void facultyDashboard() {
        while (true) {
            System.out.println("\n========================================");
            System.out.println(" FACULTY DASHBOARD");
            System.out.println("----------------------------------------");
            System.out.println("1 - Add Room");
            System.out.println("2 - Remove Room");
            System.out.println("3 - Add Class Schedule (makes room OCCUPIED)");
            System.out.println("4 - Review and Reject Requests");
            System.out.println("0 - Back to Main Menu");
            System.out.println("========================================");

            int choice = InputHelper.askInt("Enter your choice: ");

            if (choice == 1) {
                addRoom();
            } else if (choice == 2) {
                removeRoom();
            } else if (choice == 3) {
                addSchedule();
            } else if (choice == 4) {
                reviewReservationRequests();
            } else if (choice == 0) {
                return;
            } else {
                System.out.println("Invalid choice. Please enter 0 to 4.");
            }
        }
    }
    static void addRoom() {
        System.out.println("\n--- ADD ROOM ---");
        String roomNumber = InputHelper.askLine("Room number (example 105 or Lab 3): ");
        String building = InputHelper.askLine("Building (example Main Building): ");
        int capacity = InputHelper.askInt("Capacity (number of seats): ");
        if (capacity <= 0) {
            System.out.println("Invalid capacity. It must be more than 0.");
            return;
        }
        try {
            PreparedStatement ps = DatabaseManager.conn.prepareStatement(
                    "INSERT INTO rooms (room_number, building, capacity) VALUES (?, ?, ?)");
            ps.setString(1, roomNumber);
            ps.setString(2, building);
            ps.setInt(3, capacity);
            ps.executeUpdate();
            ps.close();
            System.out.println("\nRoom " + roomNumber + " added successfully.");
        } catch (SQLException e) {
            System.out.println("Error adding room (room number may already exist): " + e.getMessage());
        }
    }
    static void removeRoom() {
        System.out.println("\n--- REMOVE ROOM ---");
        if (!DatabaseManager.printRooms()) {
            return;
        }
        int roomId = InputHelper.askInt("Enter Room ID to remove: ");
        if (!DatabaseManager.roomExists(roomId)) {
            System.out.println("Room ID not found.");
            return;
        }
        String answer = InputHelper.askLine("WARNING: Its classes and reservations will also be removed. " +
                "Continue? (yes/no): ");
        if (!answer.equalsIgnoreCase("yes")) {
            System.out.println("Cancelled.");
            return;
        }
        try {
            // Connected records first, then the room itself
            String[] deleteSql = {
                "DELETE FROM schedules WHERE room_id = ?",
                "DELETE FROM reservations WHERE room_id = ?",
                "DELETE FROM rooms WHERE id = ?"
            };
            for (String sql : deleteSql) {
                PreparedStatement ps = DatabaseManager.conn.prepareStatement(sql);
                ps.setInt(1, roomId);
                ps.executeUpdate();
                ps.close();
            }

            System.out.println("\nRoom removed from the database.");
        } catch (SQLException e) {
            System.out.println("Error removing room: " + e.getMessage());
        }
    }
    static void addSchedule() {
        System.out.println("\n--- ADD CLASS SCHEDULE ---");
        if (!DatabaseManager.printRooms()) {
            return;
        }
        int roomId = InputHelper.askInt("Enter Room ID: ");
        if (!DatabaseManager.roomExists(roomId)) {
            System.out.println("Room ID not found.");
            return;
        }
        String subject = InputHelper.askLine("Subject (example COMP 101 - Intro to Computing): ");
        String teacher = InputHelper.askLine("Teacher name: ");
        String date = InputHelper.askValidDate();
        String start = InputHelper.askValidTime("Start time (HH:mm, example 08:00): ");
        String end = InputHelper.askValidTime("End time   (HH:mm, example 10:00): ");

        if (InputHelper.timeToMinutes(end) <= InputHelper.timeToMinutes(start)) {
            System.out.println("Invalid time: End time must be after Start time.");
            return;
        }
        if (!CheckAvailability.getClassConflict(roomId, date, start, end).isEmpty()) {
            System.out.println("Cannot add: Room is Occupied at that time.");
            return;
        }
        if (!CheckAvailability.getReservationConflict(roomId, date, start, end).isEmpty()) {
            System.out.println("Cannot add: Room is Already Reserved at that time.");
            return;
        }

        try {
            DatabaseManager.insertSchedule(roomId, subject, teacher, date, start, end);
            System.out.println("\nClass schedule saved.");
            System.out.println("The room will now show OCCUPIED during that time.");
        } catch (SQLException e) {
            System.out.println("Error adding schedule: " + e.getMessage());
        }
    }
    static void reviewReservationRequests() {
        System.out.println("\n--- REVIEW RESERVATION REQUESTS ---");
        boolean found = false;
        try {
            PreparedStatement ps = DatabaseManager.conn.prepareStatement(
                    "SELECT r.reference_no, rm.room_number, rm.building, r.date, " +
                    "r.start_time, r.end_time, r.purpose, r.requested_by, r.status " +
                    "FROM reservations r JOIN rooms rm ON r.room_id = rm.id " +
                    "WHERE r.status = 'APPROVED' ORDER BY r.date, r.start_time");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                found = true;
                System.out.println("  " + rs.getString("reference_no") + " | Room " +
                        rs.getString("room_number") + " (" + rs.getString("building") + ") | " +
                        rs.getString("date") + " " + rs.getString("start_time") + "-" +
                        rs.getString("end_time") + " | " + rs.getString("purpose") +
                        " | by " + rs.getString("requested_by") + " | " + rs.getString("status"));
            }
            ps.close();
        } catch (SQLException e) {
            System.out.println("Error listing requests: " + e.getMessage());
        }

        if (!found) {
            System.out.println("No approved reservation requests to review.");
            return;
        }

        String referenceNo = InputHelper.askLine("Enter Reference No. to reject (press ENTER to go back): ");
        if (referenceNo.isEmpty()) {
            return;
        }

        try {
            PreparedStatement ps = DatabaseManager.conn.prepareStatement(
                    "UPDATE reservations SET status = 'REJECTED' WHERE reference_no = ? " +
                    "AND status = 'APPROVED'");
            ps.setString(1, referenceNo);
            int changed = ps.executeUpdate();
            ps.close();
            if (changed > 0) {
                System.out.println("\nReservation " + referenceNo + " REJECTED.");
                System.out.println("Room schedule updated. The room is AVAILABLE again for that time.");
                System.out.println("[NOTIFICATION] Rejection sent to the requester.");
            } else {
                System.out.println("Reference No. not found or not APPROVED.");
            }
        } catch (SQLException e) {
            System.out.println("Error rejecting reservation: " + e.getMessage());
        }
    }
}
