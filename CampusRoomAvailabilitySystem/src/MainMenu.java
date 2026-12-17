public class MainMenu {

    public static void mainMenu() {
        while (true) {
            System.out.println("\n========================================");
            System.out.println(" MAIN MENU");
            System.out.println(" User: " + CampusRoomAvailabilitySystem.currentUser + " | Role: " + CampusRoomAvailabilitySystem.currentRole);
            System.out.println("----------------------------------------");
            System.out.println("1 - Check Room Availability");
            System.out.println("2 - View Schedule");
            System.out.println("3 - Reserve a Room");
            System.out.println("4 - Cancel Reservation");
            if (CampusRoomAvailabilitySystem.currentRole.equals("FACULTY")) {
                System.out.println("5 - Faculty Dashboard");
            }
            System.out.println("6 - Logout");
            System.out.println("========================================");

            int choice = InputHelper.askInt("Enter your choice: ");

            if (choice == 1) {
                CheckAvailability.checkAvailability();
            } else if (choice == 2) {
                ViewSchedule.viewSchedule();
            } else if (choice == 3) {
                ReserveRoom.reserveRoom();
            } else if (choice == 4) {
                CancelReservation.cancelReservation();
            } else if (choice == 5) {
                if (CampusRoomAvailabilitySystem.currentRole.equals("FACULTY")) {
                    FacultyDashboard.facultyDashboard();
                } else {
                    System.out.println("\nOnly FACULTY members can open the Faculty Dashboard.");
                }
            } else if (choice == 6) {
                System.out.println("Logged out. Session ended.");
                return;
            } else {
                System.out.println("\nInvalid choice. Please enter 1 to 6.");
            }
        }
    }
}
