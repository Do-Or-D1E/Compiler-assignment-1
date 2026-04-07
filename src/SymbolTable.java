import java.util.HashMap;
import java.util.Map;

public class SymbolTable {
    private static class SymbolEntry {
        String name;
        String type; // "Identifier" for now, as semantic type isn't known yet
        int firstLine;
        int frequency;

        SymbolEntry(String name, int firstLine) {
            this.name = name;
            this.type = "Identifier"; 
            this.firstLine = firstLine;
            this.frequency = 1;
        }
    }

    private Map<String, SymbolEntry> table = new HashMap<>();

    public void addIdentifier(String name, int line) {
        if (table.containsKey(name)) {
            table.get(name).frequency++;
        } else {
            table.put(name, new SymbolEntry(name, line));
        }
    }

    public void printTable() {
        System.out.println("\n--- Symbol Table ---");
        System.out.printf("%-20s %-15s %-15s %-10s%n", "Name", "Type", "First Line", "Freq");
        System.out.println("-------------------------------------------------------------");
        for (SymbolEntry entry : table.values()) {
            System.out.printf("%-20s %-15s %-15d %-10d%n", 
                entry.name, entry.type, entry.firstLine, entry.frequency);
        }
    }
}