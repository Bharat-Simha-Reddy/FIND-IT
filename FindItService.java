import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

public class FindItService {
    private final FileHandler fileHandler = new FileHandler();

    public Item reportItem(String type, String name, String category, String description,
                           String location, String date, String contactName, String contact) {
        String id = "ITM-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase(Locale.ROOT);
        Item item = new Item(id, type, name, category, description, location, date, contactName, contact, "OPEN");
        fileHandler.saveItem(item);
        return item;
    }

    public List<Item> getAllItems() {
        return fileHandler.readItems();
    }

    public List<Item> search(String query) {
        List<Item> result = new ArrayList<>();
        if (query == null || query.isBlank()) return result;

        String q = query.trim().toLowerCase(Locale.ROOT);
        for (Item item : getAllItems()) {
            if (item.getId().toLowerCase(Locale.ROOT).contains(q)
                    || item.getName().toLowerCase(Locale.ROOT).contains(q)
                    || item.getCategory().toLowerCase(Locale.ROOT).contains(q)
                    || item.getLocation().toLowerCase(Locale.ROOT).contains(q)
                    || item.getDescription().toLowerCase(Locale.ROOT).contains(q)) {
                result.add(item);
            }
        }
        return result;
    }

    public List<String> findMatches() {
        List<Item> all = getAllItems();
        List<String> matches = new ArrayList<>();

        for (Item lost : all) {
            if (!lost.getType().equals("LOST") || !lost.getStatus().equals("OPEN")) continue;
            for (Item found : all) {
                if (!found.getType().equals("FOUND") || !found.getStatus().equals("OPEN")) continue;

                int nameScore = getNameMatchScore(lost.getName(), found.getName());
                if (nameScore == 0) continue; // Avoid false matches between unrelated items

                int score = nameScore;
                if (lost.getCategory().equalsIgnoreCase(found.getCategory())) score++;
                if (isPartialMatch(lost.getLocation(), found.getLocation())) score++;

                if (score >= 2) {
                    matches.add("Possible match (score " + score + "/4)\n"
                            + "LOST: " + lost.getName() + " | " + lost.getLocation()
                            + " | ID: " + lost.getId() + "\n"
                            + "FOUND: " + found.getName() + " | " + found.getLocation()
                            + " | ID: " + found.getId() + "\n"
                            + "------------------------------------");
                }
            }
        }
        return matches;
    }

    private int getNameMatchScore(String name1, String name2) {
        String a = name1.trim().toLowerCase(Locale.ROOT);
        String b = name2.trim().toLowerCase(Locale.ROOT);
        if (a.equals(b)) return 2;
        if (a.contains(b) || b.contains(a)) return 1;

        String[] tokensA = a.split("\\s+");
        String[] tokensB = b.split("\\s+");
        for (String ta : tokensA) {
            if (ta.length() < 3) continue;
            for (String tb : tokensB) {
                if (ta.equals(tb)) return 1;
            }
        }
        return 0;
    }

    private boolean isPartialMatch(String text1, String text2) {
        String a = text1.trim().toLowerCase(Locale.ROOT);
        String b = text2.trim().toLowerCase(Locale.ROOT);
        return a.equals(b) || a.contains(b) || b.contains(a);
    }

    public Claim submitClaim(String itemId, String claimantName, String reason) {
        Item target = null;
        for (Item item : getAllItems()) {
            if (item.getId().equalsIgnoreCase(itemId) && item.getType().equals("FOUND")) {
                target = item;
                break;
            }
        }
        if (target == null) {
            throw new IllegalArgumentException("Found item ID not available. Please check the ID.");
        }
        if (!target.getStatus().equals("OPEN")) {
            throw new IllegalStateException("This item has already been claimed.");
        }

        for (Claim existing : getClaims()) {
            if (existing.getItemId().equalsIgnoreCase(target.getId())
                    && existing.getClaimantName().equalsIgnoreCase(claimantName)
                    && existing.getStatus().equals("PENDING")) {
                throw new IllegalStateException("You already have a pending claim for this item.");
            }
        }

        String id = "CLM-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase(Locale.ROOT);
        Claim claim = new Claim(id, target.getId(), claimantName, reason, "PENDING");
        fileHandler.saveClaim(claim);
        return claim;
    }

    public Claim updateClaimStatus(String claimId, boolean approve) {
        List<Claim> claims = getClaims();
        int targetIndex = -1;
        for (int i = 0; i < claims.size(); i++) {
            if (claims.get(i).getId().equalsIgnoreCase(claimId)) {
                targetIndex = i;
                break;
            }
        }

        if (targetIndex == -1) {
            throw new IllegalArgumentException("Claim ID not found.");
        }

        Claim targetClaim = claims.get(targetIndex);
        if (!targetClaim.getStatus().equals("PENDING")) {
            throw new IllegalStateException("Claim is already " + targetClaim.getStatus() + ".");
        }

        String newStatus = approve ? "APPROVED" : "REJECTED";
        Claim updatedClaim = targetClaim.withStatus(newStatus);
        claims.set(targetIndex, updatedClaim);

        if (approve) {
            // Auto-reject any other pending claims for the same item
            for (int i = 0; i < claims.size(); i++) {
                Claim c = claims.get(i);
                if (i != targetIndex
                        && c.getItemId().equalsIgnoreCase(targetClaim.getItemId())
                        && c.getStatus().equals("PENDING")) {
                    claims.set(i, c.withStatus("REJECTED"));
                }
            }

            // Mark the found item as CLAIMED
            List<Item> items = getAllItems();
            for (int i = 0; i < items.size(); i++) {
                Item item = items.get(i);
                if (item.getId().equalsIgnoreCase(targetClaim.getItemId())) {
                    items.set(i, item.withStatus("CLAIMED"));
                    break;
                }
            }
            fileHandler.rewriteItems(items);
        }

        fileHandler.rewriteClaims(claims);
        return updatedClaim;
    }

    public List<Claim> getClaims() {
        return fileHandler.readClaims();
    }
}