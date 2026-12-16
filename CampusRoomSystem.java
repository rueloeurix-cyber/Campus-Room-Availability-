import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Scanner;

public class CampusRoomSystem {

    static final int MAX_LOGIN_ATTEMPTS = 3;
    static final int MAX_HOURS = 3;
    static final int OPEN_HOUR = 7;
    static final int CLOSE_HOUR = 21;

    static class User {
        String username;
        String password;
        String role; // "STUDENT", "PROFESSOR", or "FACULTY"
        String contact;

        User(String username, String password, String role, String contact) {
            this.username = username;
            this.password = password;
            this.role = role;
            this.contact = contact;
        }
    }

    static class Room {
        String name;
        String building;
        boolean open = true;

        Room(String name, String building) {
            this.name = name;
            this.building = building;
        }

        String label() {
            if (open) {
                return name + " (" + building + ")";
            }
            return name + " (" + building + ") [CLOSED]";
        }
    }

    static class ScheduledClass {
        Room room;
        DayOfWeek day;
        int startHour;
        int endHour;
        String subject;

        ScheduledClass(Room room, DayOfWeek day, int startHour, int endHour, String subject) {
            this.room = room;
            this.day = day;
            this.startHour = startHour;
            this.endHour = endHour;
            this.subject = subject;
        }
    }

    static class Reservation {
        int refNo;
        User requester;
        Room room;
        LocalDate date;
        int startHour;
        int endHour;
        String purpose;
        String status; // "PENDING", "APPROVED", "REJECTED", or "CANCELLED"

        Reservation(int refNo, User requester, Room room, LocalDate date,
                    int startHour, int endHour, String purpose, String status) {
            this.refNo = refNo;
            this.requester = requester;
            this.room = room;
            this.date = date;
            this.startHour = startHour;
            this.endHour = endHour;
            this.purpose = purpose;
            this.status = status;
        }

        boolean isActive() {
            return status.equals("PENDING") || status.equals("APPROVED");
        }

        String summary() {
            return "Ref " + refNo + " | " + room.name + " | " + date + " | "
                    + formatHour(startHour) + "-" + formatHour(endHour) + " | " + status
                    + " | " + purpose + " | by " + requester.username;
        }
    }

    static ArrayList<User> users = new ArrayList<User>();
    static ArrayList<Room> rooms = new ArrayList<Room>();
    static ArrayList<ScheduledClass> classes = new ArrayList<ScheduledClass>();
    static ArrayList<Reservation> reservations = new ArrayList<Reservation>();
    static int nextRefNo = 1001;

    static Scanner input = new Scanner(System.in);

    public static void main(String[] args) {
        loadSampleData();
        System.out.println("=== Campus Room Availability System ===");
        System.out.println("PUP San Pedro Campus - Classroom Availability and Reservation");

        boolean running = true;
        while (running) {
            User user = login();
            if (user == null) {
                running = false;
            } else if (user.role.equals("FACULTY")) {
                facultyDashboard(user);
            } else {
                mainMenu(user);
            }
        }
        System.out.println("Goodbye!");
    }

    static void loadSampleData() {
        users.add(new User("juan", "1234", "STUDENT", "juan@pup.edu.ph"));
        users.add(new User("prof.cruz", "pass", "PROFESSOR", "cruz@pup.edu.ph"));
        users.add(new User("dean.reyes", "admin", "FACULTY", "reyes@pup.edu.ph"));

        Room r101 = new Room("R101", "Main Building");
        Room r102 = new Room("R102", "Main Building");
        Room lab1 = new Room("LAB1", "IT Building");
        rooms.add(r101);
        rooms.add(r102);
        rooms.add(lab1);

        classes.add(new ScheduledClass(r101, DayOfWeek.MONDAY, 8, 10, "IT101"));
        classes.add(new ScheduledClass(lab1, DayOfWeek.TUESDAY, 13, 16, "CS201 Lab"));
    }

    static User login() {
        int attempts = 0;
        while (attempts < MAX_LOGIN_ATTEMPTS) {
            System.out.println();
            System.out.print("Username (or 'exit' to quit): ");
            String username = input.nextLine().trim();
            if (username.equalsIgnoreCase("exit")) {
                return null;
            }
            System.out.print("Password: ");
            String password = input.nextLine().trim();

            for (User u : users) {
                if (u.username.equals(username) && u.password.equals(password)) {
                    System.out.println("Welcome, " + u.username + " (" + u.role + ")");
                    return u;
                }
            }
            attempts++;
            System.out.println("Invalid credentials. Attempts left: " + (MAX_LOGIN_ATTEMPTS - attempts));
        }
        System.out.println("Too many failed attempts. Closing the system.");
        return null;
    }

    static void mainMenu(User user) {
        boolean loggedIn = true;
        while (loggedIn) {
            System.out.println();
            System.out.println("--- MAIN MENU ---");
            System.out.println("1. Check Availability");
            System.out.println("2. View Schedule");
            System.out.println("3. Reserve a Room");
            System.out.println("4. Cancel Reservation");
            System.out.println("5. Logout");
            int choice = readInt("Choose: ");

            if (choice == 1) {
                checkAvailability(user, false);
            } else if (choice == 2) {
                viewSchedule();
            } else if (choice == 3) {
                checkAvailability(user, true);
            } else if (choice == 4) {
                cancelReservation(user);
            } else if (choice == 5) {
                System.out.println("Session ended. Goodbye, " + user.username + ".");
                loggedIn = false;
            } else {
                System.out.println("Please choose 1-5.");
            }
        }
    }

    static void checkAvailability(User user, boolean directReserve) {
        boolean tryAgain = true;
        while (tryAgain) {
            tryAgain = false;

            LocalDate date = readDate();
            int start = readHour("Start hour (24h, " + OPEN_HOUR + "-" + (CLOSE_HOUR - 1) + "): ");
            int end = readHour("End hour (24h, up to " + CLOSE_HOUR + "): ");
            Room room = selectBuildingOrClassroom();

            if (room == null || end <= start) {
                System.out.println("Invalid time range or room.");
                tryAgain = askYesNo("Try another slot?");
            } else {
                String status = getRoomStatus(room, date, start, end);

                if (status.equals("AVAILABLE")) {
                    System.out.println("AVAILABLE");
                    if (directReserve || askYesNo("Do you want to reserve this room?")) {
                        boolean approved = submitReservation(user, room, date, start, end);
                        if (!approved) {
                            // Flowchart: Reservation Not Approved -> Check Another Room / Try another slot
                            tryAgain = askYesNo("Check another room / Try another slot?");
                        }
                    }
                } else {
                    if (status.equals("OCCUPIED")) {
                        System.out.println("Room Currently Occupied");
                    } else {
                        System.out.println("Room Already Reserved");
                    }
                    viewRoomDetails(room, date);
                }
            }
        }
    }

    static String getRoomStatus(Room room, LocalDate date, int start, int end) {
        if (!room.open) {
            return "OCCUPIED";
        }
        for (ScheduledClass c : classes) {
            if (c.room == room && c.day == date.getDayOfWeek() && overlaps(start, end, c.startHour, c.endHour)) {
                return "OCCUPIED";
            }
        }
        for (Reservation r : reservations) {
            if (r.room == room && r.date.equals(date) && r.status.equals("APPROVED")
                    && overlaps(start, end, r.startHour, r.endHour)) {
                return "RESERVED";
            }
        }
        return "AVAILABLE";
    }

    static boolean overlaps(int start1, int end1, int start2, int end2) {
        return start1 < end2 && start2 < end1;
    }

    static void viewRoomDetails(Room room, LocalDate date) {
        System.out.println("1. Daily schedule (" + date + ")");
        System.out.println("2. Monthly schedule (" + date.getMonth() + " " + date.getYear() + ")");
        int choice = readInt("View Room Details: ");

        if (choice == 2) {
            showMonthlyDetails(room, date);
        } else {
            showDailyDetails(room, date);
        }
    }

    static void showDailyDetails(Room room, LocalDate date) {
        System.out.println("Schedule of " + room.label() + " on " + date + ":");
        boolean found = false;
        for (ScheduledClass c : classes) {
            if (c.room == room && c.day == date.getDayOfWeek()) {
                System.out.println("  Class       " + formatHour(c.startHour) + "-" + formatHour(c.endHour) + "  " + c.subject);
                found = true;
            }
        }
        for (Reservation r : reservations) {
            if (r.room == room && r.date.equals(date) && r.isActive()) {
                System.out.println("  " + r.status + "  " + formatHour(r.startHour) + "-" + formatHour(r.endHour) + "  " + r.purpose);
                found = true;
            }
        }
        if (!found) {
            System.out.println("  (nothing scheduled)");
        }
    }

    static void showMonthlyDetails(Room room, LocalDate date) {
        System.out.println("Monthly schedule of " + room.label() + " for " + date.getMonth() + " " + date.getYear() + ":");
        boolean found = false;
        for (ScheduledClass c : classes) {
            if (c.room == room) {
                System.out.println("  Every " + c.day + "  " + formatHour(c.startHour) + "-" + formatHour(c.endHour) + "  " + c.subject);
                found = true;
            }
        }
        for (Reservation r : reservations) {
            if (r.room == room && r.isActive()
                    && r.date.getYear() == date.getYear()
                    && r.date.getMonth() == date.getMonth()) {
                System.out.println("  " + r.date + "  " + r.status + "  "
                        + formatHour(r.startHour) + "-" + formatHour(r.endHour) + "  " + r.purpose);
                found = true;
            }
        }
        if (!found) {
            System.out.println("  (nothing scheduled)");
        }
    }

    static boolean submitReservation(User user, Room room, LocalDate date, int start, int end) {
        System.out.print("Purpose of reservation: ");
        String purpose = input.nextLine().trim();

        String problem = checkReservationRules(user, room, date, start, end, purpose);
        if (problem != null) {
            System.out.println("Reservation Not Approved: " + problem);
            return false;
        }

        // Professors are approved right away; students wait for faculty review.
        String status = "APPROVED";
        if (user.role.equals("STUDENT")) {
            status = "PENDING";
        }

        Reservation r = new Reservation(nextRefNo, user, room, date, start, end, purpose, status);
        nextRefNo++;
        reservations.add(r);

        System.out.println("=== RESERVATION CONFIRMATION ===");
        System.out.println("Reference No.: " + r.refNo);
        System.out.println("Room         : " + room.label());
        System.out.println("Date         : " + date);
        System.out.println("Time         : " + formatHour(start) + "-" + formatHour(end));
        if (status.equals("PENDING")) {
            System.out.println("Status       : PENDING (waiting for faculty approval)");
        } else {
            System.out.println("Status       : APPROVED");
        }
        notifyUser(user, "Your reservation " + r.refNo + " is " + status + ".");
        return true;
    }

    static String checkReservationRules(User user, Room room, LocalDate date,
                                        int start, int end, String purpose) {
        if (!user.role.equals("STUDENT") && !user.role.equals("PROFESSOR") && !user.role.equals("FACULTY")) {
            return "You are not authorized to reserve rooms.";
        }
        if (purpose.isEmpty()) {
            return "Purpose is required.";
        }
        if (date.isBefore(LocalDate.now())) {
            return "Date is in the past.";
        }
        if (start < OPEN_HOUR || end > CLOSE_HOUR) {
            return "Rooms are only open " + formatHour(OPEN_HOUR) + "-" + formatHour(CLOSE_HOUR) + ".";
        }
        if (end - start > MAX_HOURS) {
            return "Maximum is " + MAX_HOURS + " hours per reservation.";
        }
        if (!getRoomStatus(room, date, start, end).equals("AVAILABLE")) {
            return "The slot is no longer available.";
        }
        return null;
    }

    static void viewSchedule() {
        LocalDate date = readDate();
        System.out.println("=== Schedule for " + date + " (" + date.getDayOfWeek() + ") ===");
        for (Room room : rooms) {
            showDailyDetails(room, date);
        }
    }

    static void cancelReservation(User user) {
        ArrayList<Reservation> mine = new ArrayList<Reservation>();
        for (Reservation r : reservations) {
            if (r.requester == user && r.isActive()) {
                mine.add(r);
            }
        }
        if (mine.isEmpty()) {
            System.out.println("You have no active reservations.");
            return;
        }
        for (int i = 0; i < mine.size(); i++) {
            System.out.println((i + 1) + ". " + mine.get(i).summary());
        }
        int choice = readInt("Select reservation to cancel (0 = back): ");
        if (choice < 1 || choice > mine.size()) {
            return;
        }
        Reservation r = mine.get(choice - 1);
        r.status = "CANCELLED";
        System.out.println("Reservation " + r.refNo + " cancelled. The slot is free again.");
        notifyUser(user, "Your reservation " + r.refNo + " was cancelled.");
    }

    static void facultyDashboard(User user) {
        boolean open = true;
        while (open) {
            System.out.println();
            System.out.println("--- FACULTY DASHBOARD ---");
            System.out.println("1. Manage Rooms and Schedules");
            System.out.println("2. Update Room Availability");
            System.out.println("3. Review Reservation Requests");
            System.out.println("4. View Room Availability Reports");
            System.out.println("5. View Schedule");
            System.out.println("6. Logout");
            int choice = readInt("Choose: ");

            if (choice == 1) {
                manageRoomsAndSchedules();
            } else if (choice == 2) {
                updateRoomAvailability();
            } else if (choice == 3) {
                reviewRequests();
            } else if (choice == 4) {
                showReports();
            } else if (choice == 5) {
                viewSchedule();
            } else if (choice == 6) {
                System.out.println("Session ended. Goodbye, " + user.username + ".");
                open = false;
            } else {
                System.out.println("Please choose 1-6.");
            }
        }
    }

    static void manageRoomsAndSchedules() {
        System.out.println("1. Add room   2. Edit room   3. Remove room   4. Add class schedule   5. Remove class schedule");
        int choice = readInt("Choose: ");

        if (choice == 1) {
            System.out.print("Room name: ");
            String name = input.nextLine().trim();
            System.out.print("Building: ");
            String building = input.nextLine().trim();
            if (name.isEmpty() || building.isEmpty()) {
                System.out.println("Name and building are required.");
            } else {
                rooms.add(new Room(name, building));
                System.out.println("Room added.");
            }
        } else if (choice == 2 || choice == 3) {
            Room room = chooseRoomFromList(rooms);
            if (room == null) {
                return;
            }
            if (choice == 2) {
                System.out.print("New room name (" + room.name + "): ");
                String name = input.nextLine().trim();
                System.out.print("New building (" + room.building + "): ");
                String building = input.nextLine().trim();
                if (!name.isEmpty()) {
                    room.name = name;
                }
                if (!building.isEmpty()) {
                    room.building = building;
                }
                System.out.println("Room updated.");
            } else if (hasActiveReservations(room)) {
                System.out.println("Cannot remove: the room still has active reservations.");
            } else {
                rooms.remove(room);
                for (int i = classes.size() - 1; i >= 0; i--) {
                    if (classes.get(i).room == room) {
                        classes.remove(i);
                    }
                }
                System.out.println("Room removed.");
            }
        } else if (choice == 4) {
            addClassSchedule();
        } else if (choice == 5) {
            removeClassSchedule();
        } else {
            System.out.println("Invalid choice.");
        }
    }

    static void addClassSchedule() {
        Room room = chooseRoomFromList(rooms);
        if (room == null) {
            return;
        }
        DayOfWeek day = readDayOfWeek();
        int start = readHour("Start hour (24h, " + OPEN_HOUR + "-" + (CLOSE_HOUR - 1) + "): ");
        int end = readHour("End hour (24h, up to " + CLOSE_HOUR + "): ");
        if (end <= start || start < OPEN_HOUR || end > CLOSE_HOUR) {
            System.out.println("Invalid time range.");
            return;
        }
        System.out.print("Subject name: ");
        String subject = input.nextLine().trim();
        if (subject.isEmpty()) {
            System.out.println("Subject name is required.");
            return;
        }
        classes.add(new ScheduledClass(room, day, start, end, subject));
        System.out.println("Class schedule added.");
    }

    static void removeClassSchedule() {
        if (classes.isEmpty()) {
            System.out.println("No scheduled classes in the system.");
            return;
        }
        for (int i = 0; i < classes.size(); i++) {
            ScheduledClass c = classes.get(i);
            System.out.println((i + 1) + ". " + c.room.name + " | " + c.day + " | "
                    + formatHour(c.startHour) + "-" + formatHour(c.endHour) + " | " + c.subject);
        }
        int choice = readInt("Select schedule to remove (0 = back): ");
        if (choice < 1 || choice > classes.size()) {
            return;
        }
        classes.remove(choice - 1);
        System.out.println("Class schedule removed.");
    }

    static boolean hasActiveReservations(Room room) {
        for (Reservation r : reservations) {
            if (r.room == room && r.isActive()) {
                return true;
            }
        }
        return false;
    }

    static void updateRoomAvailability() {
        Room room = chooseRoomFromList(rooms);
        if (room != null) {
            room.open = !room.open;
            if (room.open) {
                System.out.println(room.name + " is now OPEN.");
            } else {
                System.out.println(room.name + " is now CLOSED.");
            }
        }
    }

    static void reviewRequests() {
        ArrayList<Reservation> pending = new ArrayList<Reservation>();
        for (Reservation r : reservations) {
            if (r.status.equals("PENDING")) {
                pending.add(r);
            }
        }
        if (pending.isEmpty()) {
            System.out.println("No pending requests.");
            return;
        }
        for (int i = 0; i < pending.size(); i++) {
            System.out.println((i + 1) + ". " + pending.get(i).summary());
        }
        int choice = readInt("Select request (0 = back): ");
        if (choice < 1 || choice > pending.size()) {
            return;
        }
        Reservation r = pending.get(choice - 1);

        boolean approve = askYesNo("Approve this request? (no = reject)");
        if (approve) {
            r.status = "APPROVED";
        } else {
            r.status = "REJECTED";
        }
        System.out.println("Request " + r.refNo + " " + r.status + ". Room schedule updated.");
        notifyUser(r.requester, "Your reservation " + r.refNo + " was " + r.status + ".");
    }

    static void showReports() {
        System.out.println("=== Room Availability Report ===");
        for (Room room : rooms) {
            int approved = 0;
            int pending = 0;
            int rejected = 0;
            int cancelled = 0;
            for (Reservation r : reservations) {
                if (r.room != room) {
                    continue;
                }
                if (r.status.equals("APPROVED")) {
                    approved++;
                } else if (r.status.equals("PENDING")) {
                    pending++;
                } else if (r.status.equals("REJECTED")) {
                    rejected++;
                } else {
                    cancelled++;
                }
            }
            System.out.println(room.label() + " -> approved: " + approved + ", pending: " + pending
                    + ", rejected: " + rejected + ", cancelled: " + cancelled);
        }
    }

    static void notifyUser(User user, String message) {
        System.out.println("[EMAIL/SMS to " + user.contact + "] " + message);
    }

    static Room selectBuildingOrClassroom() {
        if (rooms.isEmpty()) {
            System.out.println("No rooms in the system.");
            return null;
        }
        System.out.println("1. Filter by Building   2. Select Classroom directly");
        int mode = readInt("Choose: ");
        if (mode == 1) {
            ArrayList<String> buildings = new ArrayList<String>();
            for (Room r : rooms) {
                if (!buildings.contains(r.building)) {
                    buildings.add(r.building);
                }
            }
            for (int i = 0; i < buildings.size(); i++) {
                System.out.println((i + 1) + ". " + buildings.get(i));
            }
            int bChoice = readInt("Select building number: ");
            if (bChoice < 1 || bChoice > buildings.size()) {
                System.out.println("Invalid building number.");
                return null;
            }
            String chosenBuilding = buildings.get(bChoice - 1);
            ArrayList<Room> filtered = new ArrayList<Room>();
            for (Room r : rooms) {
                if (r.building.equals(chosenBuilding)) {
                    filtered.add(r);
                }
            }
            return chooseRoomFromList(filtered);
        }
        return chooseRoomFromList(rooms);
    }

    static Room chooseRoomFromList(ArrayList<Room> list) {
        if (list.isEmpty()) {
            System.out.println("No rooms in the system.");
            return null;
        }
        for (int i = 0; i < list.size(); i++) {
            System.out.println((i + 1) + ". " + list.get(i).label());
        }
        int choice = readInt("Select room number: ");
        if (choice < 1 || choice > list.size()) {
            System.out.println("Invalid room number.");
            return null;
        }
        return list.get(choice - 1);
    }

    static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Integer.parseInt(input.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Please type a number.");
            }
        }
    }

    static int readHour(String prompt) {
        int h = readInt(prompt);
        while (h < 0 || h > 24) {
            System.out.println("Hour must be 0-24.");
            h = readInt(prompt);
        }
        return h;
    }

    static LocalDate readDate() {
        while (true) {
            System.out.print("Date (yyyy-MM-dd): ");
            try {
                return LocalDate.parse(input.nextLine().trim());
            } catch (DateTimeParseException e) {
                System.out.println("Invalid date. Example: 2026-12-21");
            }
        }
    }

    static DayOfWeek readDayOfWeek() {
        while (true) {
            System.out.print("Day of week (e.g. MONDAY): ");
            try {
                return DayOfWeek.valueOf(input.nextLine().trim().toUpperCase());
            } catch (IllegalArgumentException e) {
                System.out.println("Invalid day. Example: MONDAY");
            }
        }
    }

    static boolean askYesNo(String question) {
        System.out.print(question + " (y/n): ");
        return input.nextLine().trim().equalsIgnoreCase("y");
    }

    static String formatHour(int h) {
        if (h < 10) {
            return "0" + h + ":00";
        }
        return h + ":00";
    }
}
