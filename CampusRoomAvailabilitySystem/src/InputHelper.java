import java.time.LocalDate;
import java.util.Scanner;

public class InputHelper {

    static Scanner input = new Scanner(System.in);

    public static String askLine(String prompt) {
        System.out.print(prompt);
        return input.nextLine().trim();
    }
    public static int askInt(String prompt) {
        while (true) {
            String text = askLine(prompt);
            try {
                return Integer.parseInt(text);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a number.");
            }
        }
    }
    public static String askValidDate() {
        while (true) {
            String date = askLine("Date (yyyy-MM-dd, example 2026-12-20): ");
            try {
                LocalDate.parse(date); // checks the format and that the date really exists
                return date;
            } catch (Exception e) {
                System.out.println("Invalid date format. Please use yyyy-MM-dd.");
            }
        }
    }
    public static String askValidTime(String prompt) {
        while (true) {
            String time = askLine(prompt);
            boolean valid = time.length() == 5 && time.charAt(2) == ':';
            if (valid) {
                try {
                    int hour = Integer.parseInt(time.substring(0, 2));
                    int minute = Integer.parseInt(time.substring(3, 5));
                    valid = hour >= 0 && hour <= 23 && minute >= 0 && minute <= 59;
                } catch (NumberFormatException e) {
                    valid = false;
                }
            }
            if (valid) {
                return time;
            }
            System.out.println("Invalid time format. Please use HH:mm (example 09:00).");
        }
    }
    // Convert "09:30" to minutes (9 * 60 + 30 = 570) for easier comparison
    public static int timeToMinutes(String time) {
        int hour = Integer.parseInt(time.substring(0, 2));
        int minute = Integer.parseInt(time.substring(3, 5));
        return hour * 60 + minute;
    }
}
