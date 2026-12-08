import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

public class Main {
    private static final Scanner sc = new Scanner(System.in);
    private static final FindItService service = new FindItService();

    public static void main(String[] args) {
        System.out.println("====================================");
        System.out.println("       FINDIT - LOST & FOUND");
        System.out.println("====================================");

        while (true) {
            System.out.println("\n1. Report Lost Item");
            System.out.println("2. Report Found Item");
            System.out.println("3. View All Items");
            System.out.println("4. Search Items");
            System.out.println("5. Find Possible Matches");
            System.out.println("6. Submit Claim");
            System.out.println("7. View Claims");
            System.out.println("8. Update Claim Status (Approve/Reject)");
            System.out.println("0. Exit");
            System.out.print("Choose an option: ");

            String choice = sc.nextLine().trim();
            try {
                switch (choice) {
                    case "1" -> reportItem("LOST");
                    case "2" -> reportItem("FOUND");
                    case "3" -> viewItems(service.getAllItems());
                    case "4" -> searchItems();
                    case "5" -> showMatches();
                    case "6" -> submitClaim();
                    case "7" -> viewClaims();
                    case "8" -> updateClaimStatus();
                    case "0" -> {
                        System.out.println("Thank you for using FindIt!");
                        sc.close();
                        return;
                    }
                    default -> System.out.println("Invalid option. Try again.");
                }
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private static void reportItem(String type) {
        System.out.println("\n--- Report " + type + " Item ---");
        System.out.print("Item name: ");
        String name = requiredInput();
        System.out.print("Category: ");
        String category = requiredInput();
        System.out.print("Description: ");
        String description = requiredInput();
        System.out.print(type.equals("LOST") ? "Last seen location: " : "Found location: ");
        String location = requiredInput();
        System.out.print(type.equals("LOST") ? "Date lost (YYYY-MM-DD): " : "Date found (YYYY-MM-DD): ");
        String date = validDateInput();
        System.out.print("Contact name: ");
        String contactName = requiredInput();
        System.out.print("Contact details (phone/email): ");
        String contact = requiredInput();

        Item item = service.reportItem(type, name, category, description, location, date, contactName, contact);
        System.out.println("Successfully saved! Your item ID is: " + item.getId());
    }

    private static String requiredInput() {
        while (true) {
            String value = sc.nextLine().trim().replace("|", "/");
            if (!value.isEmpty()) return value;
            System.out.print("This field cannot be empty. Enter again: ");
        }
    }

    private static String validDateInput() {
        while (true) {
            String value = sc.nextLine().trim();
            try {
                LocalDate.parse(value);
                return value;
            } catch (DateTimeParseException e) {
                System.out.print("Invalid date format. Please use YYYY-MM-DD (e.g. 2026-12-02): ");
            }
        }
    }

    private static void searchItems() {
        System.out.print("Enter item ID, name, category, description or location: ");
        String query = requiredInput();
        viewItems(service.search(query));
    }

    private static void showMatches() {
        List<String> matches = service.findMatches();
        if (matches.isEmpty()) {
            System.out.println("No possible matches found yet.");
        } else {
            System.out.println("\n--- Possible Matches ---");
            matches.forEach(System.out::println);
        }
    }

    private static void submitClaim() {
        System.out.print("Enter FOUND item ID you want to claim: ");
        String itemId = requiredInput();
        System.out.print("Your name: ");
        String name = requiredInput();
        System.out.print("Why do you think this item belongs to you? ");
        String reason = requiredInput();

        Claim claim = service.submitClaim(itemId, name, reason);
        System.out.println("Claim submitted. Claim ID: " + claim.getId());
    }

    private static void updateClaimStatus() {
        System.out.print("Enter Claim ID to review: ");
        String claimId = requiredInput();
        System.out.print("Approve or Reject? (A/R): ");
        String decision = requiredInput().toUpperCase();

        boolean approve;
        if (decision.equals("A") || decision.equals("APPROVE")) {
            approve = true;
        } else if (decision.equals("R") || decision.equals("REJECT")) {
            approve = false;
        } else {
            System.out.println("Invalid choice. Enter A for Approve or R for Reject.");
            return;
        }

        Claim updated = service.updateClaimStatus(claimId, approve);
        System.out.println("Claim " + updated.getId() + " has been marked as " + updated.getStatus() + ".");
    }

    private static void viewItems(List<Item> items) {
        if (items.isEmpty()) {
            System.out.println("No items to display.");
            return;
        }
        System.out.println("\n--- Items ---");
        for (Item item : items) System.out.println(item);
    }

    private static void viewClaims() {
        List<Claim> claims = service.getClaims();
        if (claims.isEmpty()) {
            System.out.println("No claims submitted.");
            return;
        }
        System.out.println("\n--- Claim Requests ---");
        claims.forEach(System.out::println);
    }
}