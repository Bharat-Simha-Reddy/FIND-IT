import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class FileHandler {
    private final File dataDirectory = new File("data");
    private final File lostFile = new File(dataDirectory, "lost_items.txt");
    private final File foundFile = new File(dataDirectory, "found_items.txt");
    private final File claimsFile = new File(dataDirectory, "claims.txt");

    public FileHandler() {
        if (!dataDirectory.exists() && !dataDirectory.mkdirs()) {
            throw new RuntimeException("Could not create data directory.");
        }
        createIfMissing(lostFile);
        createIfMissing(foundFile);
        createIfMissing(claimsFile);
    }

    private void createIfMissing(File file) {
        try {
            if (!file.exists() && !file.createNewFile()) {
                throw new IOException("Could not create " + file.getName());
            }
        } catch (IOException e) {
            throw new RuntimeException("Unable to initialize " + file.getName(), e);
        }
    }

    public void saveItem(Item item) {
        File target = item.getType().equals("LOST") ? lostFile : foundFile;
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(target, StandardCharsets.UTF_8, true))) {
            writer.write(item.toFileLine());
            writer.newLine();
        } catch (IOException e) {
            throw new RuntimeException("Unable to save item: " + e.getMessage(), e);
        }
    }

    public void rewriteItems(List<Item> items) {
        List<Item> lostItems = new ArrayList<>();
        List<Item> foundItems = new ArrayList<>();
        for (Item item : items) {
            if (item.getType().equals("LOST")) {
                lostItems.add(item);
            } else {
                foundItems.add(item);
            }
        }
        writeItemFile(lostFile, lostItems);
        writeItemFile(foundFile, foundItems);
    }

    private void writeItemFile(File file, List<Item> items) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file, StandardCharsets.UTF_8, false))) {
            for (Item item : items) {
                writer.write(item.toFileLine());
                writer.newLine();
            }
        } catch (IOException e) {
            throw new RuntimeException("Unable to update " + file.getName(), e);
        }
    }

    public List<Item> readItems() {
        List<Item> items = new ArrayList<>();
        readItemFile(lostFile, items);
        readItemFile(foundFile, items);
        return items;
    }

    private void readItemFile(File file, List<Item> items) {
        try (BufferedReader reader = new BufferedReader(new FileReader(file, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                Item item = Item.fromFileLine(line);
                if (item != null) items.add(item);
            }
        } catch (IOException e) {
            throw new RuntimeException("Unable to read " + file.getName(), e);
        }
    }

    public void saveClaim(Claim claim) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(claimsFile, StandardCharsets.UTF_8, true))) {
            writer.write(claim.toFileLine());
            writer.newLine();
        } catch (IOException e) {
            throw new RuntimeException("Unable to save claim: " + e.getMessage(), e);
        }
    }

    public void rewriteClaims(List<Claim> claims) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(claimsFile, StandardCharsets.UTF_8, false))) {
            for (Claim claim : claims) {
                writer.write(claim.toFileLine());
                writer.newLine();
            }
        } catch (IOException e) {
            throw new RuntimeException("Unable to update claims: " + e.getMessage(), e);
        }
    }

    public List<Claim> readClaims() {
        List<Claim> claims = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(claimsFile, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                Claim claim = Claim.fromFileLine(line);
                if (claim != null) claims.add(claim);
            }
        } catch (IOException e) {
            throw new RuntimeException("Unable to read claims: " + e.getMessage(), e);
        }
        return claims;
    }
}