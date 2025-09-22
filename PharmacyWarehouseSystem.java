import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

// Enums
enum MovementType {
    IN, OUT
}

// DrugCategory class
class DrugCategory {
    private static int nextId = 1;
    private int id;
    private String name;
    private String description;

    public DrugCategory(String name, String description) {
        this.id = nextId++;
        this.name = name;
        this.description = description;
    }

    // Getters and setters
    public int getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    
    @Override
    public String toString() {
        return name;
    }
}

// Drug class
class Drug {
    private static int nextId = 1;
    private int id;
    private String name;
    private String code;
    private double price;
    private int stock;
    private DrugCategory category;

    public Drug(String name, String code, double price, int stock, DrugCategory category) {
        this.id = nextId++;
        this.name = name;
        this.code = code;
        this.price = price;
        this.stock = stock;
        this.category = category;
    }

    // Getters and setters
    public int getId() { return id; }
    public String getName() { return name; }
    public String getCode() { return code; }
    public double getPrice() { return price; }
    public int getStock() { return stock; }
    public DrugCategory getCategory() { return category; }
    
    public void setStock(int stock) { this.stock = stock; }
    
    public void addStock(int quantity) {
        this.stock += quantity;
    }
    
    public void removeStock(int quantity) {
        if (this.stock >= quantity) {
            this.stock -= quantity;
        } else {
            throw new IllegalArgumentException("Insufficient stock");
        }
    }
    
    @Override
    public String toString() {
        return String.format("%s (%s) - Price: %.2f, Stock: %d, Category: %s", 
                           name, code, price, stock, category.getName());
    }
}

// InventoryMovement class
class InventoryMovement {
    private static int nextId = 1;
    private int id;
    private MovementType type;
    private Drug drug;
    private int quantity;
    private LocalDate date;

    public InventoryMovement(MovementType type, Drug drug, int quantity) {
        this.id = nextId++;
        this.type = type;
        this.drug = drug;
        this.quantity = quantity;
        this.date = LocalDate.now();
    }

    public InventoryMovement(MovementType type, Drug drug, int quantity, LocalDate date) {
        this.id = nextId++;
        this.type = type;
        this.drug = drug;
        this.quantity = quantity;
        this.date = date;
    }

    // Getters
    public int getId() { return id; }
    public MovementType getType() { return type; }
    public Drug getDrug() { return drug; }
    public int getQuantity() { return quantity; }
    public LocalDate getDate() { return date; }
    
    @Override
    public String toString() {
        return String.format("%s - %s: %d units of %s on %s", 
                           type, drug.getName(), quantity, drug.getName(), date);
    }
}

// Warehouse management system
class WarehouseManager {
    private List<DrugCategory> categories;
    private List<Drug> drugs;
    private List<InventoryMovement> movements;

    public WarehouseManager() {
        this.categories = new ArrayList<>();
        this.drugs = new ArrayList<>();
        this.movements = new ArrayList<>();
    }

    // Category management
    public void addCategory(DrugCategory category) {
        categories.add(category);
    }

    public List<DrugCategory> getCategories() {
        return new ArrayList<>(categories);
    }

    // Drug management
    public void addDrug(Drug drug) {
        drugs.add(drug);
    }

    public List<Drug> getAllDrugs() {
        return new ArrayList<>(drugs);
    }

    public Drug findDrugById(int id) {
        return drugs.stream()
                   .filter(d -> d.getId() == id)
                   .findFirst()
                   .orElse(null);
    }

    public Drug findDrugByCode(String code) {
        return drugs.stream()
                   .filter(d -> d.getCode().equals(code))
                   .findFirst()
                   .orElse(null);
    }

    // Inventory movements
    public void addMovement(InventoryMovement movement) {
        movements.add(movement);
        
        // Update stock
        if (movement.getType() == MovementType.IN) {
            movement.getDrug().addStock(movement.getQuantity());
        } else {
            movement.getDrug().removeStock(movement.getQuantity());
        }
    }

    public List<InventoryMovement> getExportMovements(Drug drug, LocalDate startDate, LocalDate endDate) {
        return movements.stream()
                       .filter(m -> m.getType() == MovementType.OUT)
                       .filter(m -> drug == null || m.getDrug().equals(drug))
                       .filter(m -> startDate == null || !m.getDate().isBefore(startDate))
                       .filter(m -> endDate == null || !m.getDate().isAfter(endDate))
                       .collect(Collectors.toList());
    }

    public List<InventoryMovement> getAllMovements() {
        return new ArrayList<>(movements);
    }
}

// Main application class
public class PharmacyWarehouseSystem {
    public static void main(String[] args) {
        WarehouseManager manager = new WarehouseManager();

        // Create categories
        DrugCategory antibiotics = new DrugCategory("Antibiotics", "Medications that destroy or slow down bacteria");
        DrugCategory painkillers = new DrugCategory("Painkillers", "Medications that relieve pain");
        DrugCategory supplements = new DrugCategory("Supplements", "Dietary supplements and vitamins");
        
        manager.addCategory(antibiotics);
        manager.addCategory(painkillers);
        manager.addCategory(supplements);

        // Create drugs
        Drug amoxicillin = new Drug("Amoxicillin", "AMX500", 15.99, 100, antibiotics);
        Drug ibuprofen = new Drug("Ibuprofen", "IBU200", 8.50, 200, painkillers);
        Drug vitaminC = new Drug("Vitamin C", "VITC1000", 12.75, 150, supplements);
        
        manager.addDrug(amoxicillin);
        manager.addDrug(ibuprofen);
        manager.addDrug(vitaminC);

        // Display all drugs
        System.out.println("=== ALL DRUGS IN WAREHOUSE ===");
        manager.getAllDrugs().forEach(System.out::println);

        // Create inventory movements
        manager.addMovement(new InventoryMovement(MovementType.IN, amoxicillin, 50));
        manager.addMovement(new InventoryMovement(MovementType.OUT, amoxicillin, 20));
        manager.addMovement(new InventoryMovement(MovementType.IN, ibuprofen, 100));
        manager.addMovement(new InventoryMovement(MovementType.OUT, vitaminC, 30));

        // Display updated drugs
        System.out.println("\n=== DRUGS AFTER MOVEMENTS ===");
        manager.getAllDrugs().forEach(System.out::println);

        // Display export movements for a specific period
        LocalDate startDate = LocalDate.now().minusDays(7);
        LocalDate endDate = LocalDate.now();
        
        System.out.println("\n=== EXPORT MOVEMENTS ===");
        manager.getExportMovements(null, startDate, endDate)
               .forEach(System.out::println);

        // Display all movements
        System.out.println("\n=== ALL MOVEMENTS ===");
        manager.getAllMovements().forEach(System.out::println);
    }
}