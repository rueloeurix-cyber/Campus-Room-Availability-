import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;

public class DatabaseManager {

    public static Connection conn;

    public static void connectDatabase() {
        try {
            Class.forName("org.sqlite.JDBC");
            conn = DriverManager.getConnection("jdbc:sqlite:campus.db");
            System.out.println("Database connected: campus.db");
        } catch (ClassNotFoundException | SQLException e) {
            System.out.println("ERROR: Cannot connect to database.");
            System.out.println("Make sure sqlite-jdbc.jar is added to your project libraries.");
            System.out.println("Details: " + e.getMessage());
            System.exit(0);
        }
    }
    public static void createTables() {
        try {
            Statement stmt = conn.createStatement();

            stmt.execute("CREATE TABLE IF NOT EXISTS users (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "username TEXT UNIQUE NOT NULL, " +
                    "password TEXT NOT NULL, " +
                    "role TEXT NOT NULL)");

            stmt.execute("CREATE TABLE IF NOT EXISTS rooms (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "room_number TEXT UNIQUE NOT NULL, " +
                    "building TEXT NOT NULL, " +
                    "capacity INTEGER NOT NULL)");

            stmt.execute("CREATE TABLE IF NOT EXISTS schedules (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "room_id INTEGER NOT NULL, " +
                    "subject TEXT NOT NULL, " +
                    "teacher TEXT, " +
                    "date TEXT NOT NULL, " +
                    "start_time TEXT NOT NULL, " +
                    "end_time TEXT NOT NULL)");

            stmt.execute("CREATE TABLE IF NOT EXISTS reservations (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "reference_no TEXT UNIQUE, " +
                    "room_id INTEGER NOT NULL, " +
                    "requested_by TEXT NOT NULL, " +
                    "date TEXT NOT NULL, " +
                    "start_time TEXT NOT NULL, " +
                    "end_time TEXT NOT NULL, " +
                    "purpose TEXT, " +
                    "status TEXT NOT NULL)");

            stmt.close();
        } catch (SQLException e) {
            System.out.println("Error creating tables: " + e.getMessage());
        }
    }
    public static void insertSampleDataIfNeeded() {
        try {
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT COUNT(*) AS total FROM users");
            rs.next();
            int totalUsers = rs.getInt("total");
            stmt.close();
            if (totalUsers > 0) {
                return;
            }

            System.out.println("First run: creating sample accounts and rooms...");

            PreparedStatement psUser = conn.prepareStatement(
                    "INSERT INTO users (username, password, role) VALUES (?, ?, ?)");
            String[][] accounts = {
                {"student", "student123", "STUDENT"},
                {"professor", "prof123", "PROFESSOR"},
                {"faculty", "faculty123", "FACULTY"}
            };
            for (String[] account : accounts) {
                psUser.setString(1, account[0]);
                psUser.setString(2, account[1]);
                psUser.setString(3, account[2]);
                psUser.executeUpdate();
            }
            psUser.close();

            PreparedStatement psRoom = conn.prepareStatement(
                    "INSERT INTO rooms (room_number, building, capacity) VALUES (?, ?, ?)");
            String[][] rooms = {
                {"101", "Main Building", "40"},
                {"102", "Main Building", "40"},
                {"103", "Main Building", "30"},
                {"104", "Main Building", "30"},
                {"201", "Main Building", "50"},
                {"Lab 1", "Annex Building", "25"},
                {"Lab 2", "Annex Building", "25"}
            };
            for (String[] room : rooms) {
                psRoom.setString(1, room[0]);
                psRoom.setString(2, room[1]);
                psRoom.setInt(3, Integer.parseInt(room[2]));
                psRoom.executeUpdate();
            }
            psRoom.close();

            // Tomorrow's classes, so an OCCUPIED room is ready to demo on first run
            String tomorrow = LocalDate.now().plusDays(1).toString();
            insertSchedule(getRoomIdByNumber("101"), "COMP 101 - Intro to Computing",
                    "Juan Dela Cruz", tomorrow, "08:00", "10:00");
            insertSchedule(getRoomIdByNumber("101"), "IT 102 - Computer Fundamentals",
                    "Maria Santos", tomorrow, "10:00", "12:00");
            insertSchedule(getRoomIdByNumber("Lab 1"), "Database Systems",
                    "Ana Reyes", tomorrow, "13:00", "16:00");

        } catch (SQLException e) {
            System.out.println("Error inserting sample data: " + e.getMessage());
        }
    }
    public static void insertSchedule(int roomId, String subject, String teacher,
                               String date, String start, String end) throws SQLException {
        PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO schedules (room_id, subject, teacher, date, start_time, end_time) " +
                "VALUES (?, ?, ?, ?, ?, ?)");
        ps.setInt(1, roomId);
        ps.setString(2, subject);
        ps.setString(3, teacher);
        ps.setString(4, date);
        ps.setString(5, start);
        ps.setString(6, end);
        ps.executeUpdate();
        ps.close();
    }
    static int getRoomIdByNumber(String roomNumber) {
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT id FROM rooms WHERE room_number = ?")) {
            ps.setString(1, roomNumber);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt("id");
            }
        } catch (SQLException e) {
            System.out.println("Error finding room: " + e.getMessage());
        }
        return -1;
    }
    public static boolean printRooms() {
        boolean found = false;
        try {
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(
                    "SELECT id, room_number, building, capacity FROM rooms " +
                    "ORDER BY id");
            System.out.println("\nAvailable rooms:");
            System.out.println("  ID | Room    | Building          | Capacity");
            System.out.println("  ------------------------------------------------");
            while (rs.next()) {
                found = true;
                System.out.println("  " + rs.getInt("id") + "  | " +
                        rs.getString("room_number") + " | " +
                        rs.getString("building") + " | " +
                        rs.getInt("capacity"));
            }
            stmt.close();
        } catch (SQLException e) {
            System.out.println("Error listing rooms: " + e.getMessage());
        }
        if (!found) {
            System.out.println("No rooms in the database yet. Faculty can add rooms in the Faculty Dashboard.");
        }
        return found;
    }
    public static boolean roomExists(int roomId) {
        try (PreparedStatement ps = conn.prepareStatement("SELECT id FROM rooms WHERE id = ?")) {
            ps.setInt(1, roomId);
            ResultSet rs = ps.executeQuery();
            return rs.next();
        } catch (SQLException e) {
            System.out.println("Error checking room: " + e.getMessage());
            return false;
        }
    }
    public static String getRoomLabel(int roomId) {
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT room_number, building FROM rooms WHERE id = ?")) {
            ps.setInt(1, roomId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return "Room " + rs.getString("room_number") +
                        " (" + rs.getString("building") + ")";
            }
        } catch (SQLException e) {
            System.out.println("Error getting room name: " + e.getMessage());
        }
        return "Room ID " + roomId;
    }
}
