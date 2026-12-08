public class Claim {
    private final String id;
    private final String itemId;
    private final String claimantName;
    private final String reason;
    private final String status;

    public Claim(String id, String itemId, String claimantName, String reason, String status) {
        this.id = id;
        this.itemId = itemId;
        this.claimantName = claimantName;
        this.reason = reason;
        this.status = status;
    }

    public String getId() { return id; }
    public String getItemId() { return itemId; }
    public String getClaimantName() { return claimantName; }
    public String getReason() { return reason; }
    public String getStatus() { return status; }

    public Claim withStatus(String newStatus) {
        return new Claim(id, itemId, claimantName, reason, newStatus);
    }

    public String toFileLine() {
        return String.join("|", id, itemId, claimantName, reason, status);
    }

    public static Claim fromFileLine(String line) {
        if (line == null || line.isBlank()) return null;
        String[] p = line.split("\\|", -1);
        if (p.length != 5) return null;
        return new Claim(p[0], p[1], p[2], p[3], p[4]);
    }

    @Override
    public String toString() {
        return "Claim ID: " + id + " | Item ID: " + itemId +
                " | Name: " + claimantName + " | Status: " + status +
                "\nReason: " + reason + "\n------------------------------------";
    }
}