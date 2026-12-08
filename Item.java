public class Item {
    private final String id;
    private final String type;
    private final String name;
    private final String category;
    private final String description;
    private final String location;
    private final String date;
    private final String contactName;
    private final String contact;
    private final String status;

    public Item(String id, String type, String name, String category, String description,
                String location, String date, String contactName, String contact) {
        this(id, type, name, category, description, location, date, contactName, contact, "OPEN");
    }

    public Item(String id, String type, String name, String category, String description,
                String location, String date, String contactName, String contact, String status) {
        this.id = id;
        this.type = type;
        this.name = name;
        this.category = category;
        this.description = description;
        this.location = location;
        this.date = date;
        this.contactName = contactName;
        this.contact = contact;
        this.status = status;
    }

    public String getId() { return id; }
    public String getType() { return type; }
    public String getName() { return name; }
    public String getCategory() { return category; }
    public String getDescription() { return description; }
    public String getLocation() { return location; }
    public String getDate() { return date; }
    public String getContactName() { return contactName; }
    public String getContact() { return contact; }
    public String getStatus() { return status; }

    public Item withStatus(String newStatus) {
        return new Item(id, type, name, category, description, location,
                date, contactName, contact, newStatus);
    }

    public String toFileLine() {
        return String.join("|", id, type, name, category, description, location,
                date, contactName, contact, status);
    }

    public static Item fromFileLine(String line) {
        if (line == null || line.isBlank()) return null;
        String[] p = line.split("\\|", -1);
        if (p.length == 9) {
            return new Item(p[0], p[1], p[2], p[3], p[4], p[5], p[6], p[7], p[8], "OPEN");
        }
        if (p.length == 10) {
            return new Item(p[0], p[1], p[2], p[3], p[4], p[5], p[6], p[7], p[8], p[9]);
        }
        return null;
    }

    @Override
    public String toString() {
        return "\nID: " + id + " | " + type + " | Status: " + status +
                "\nName: " + name +
                "\nCategory: " + category +
                "\nDescription: " + description +
                "\nLocation: " + location +
                "\nDate: " + date +
                "\nReported by: " + contactName +
                "\nContact: " + contact +
                "\n------------------------------------";
    }
}