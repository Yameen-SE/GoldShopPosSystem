import java.io.*;
import java.nio.file.*;

public class FileManager {
    private static final Path DATA_FILE = Paths.get("data", "pos-data.dat");

    public static synchronized void saveData() {
        try {
            Files.createDirectories(DATA_FILE.getParent());
            Object[] state = {
                Customer.head, Customer.customerID,
                Category.head, Category.categoryID,
                Item.head, Item.itemID,
                Sales.head, Sales.saleID,
                Purchases.head, Purchases.purchaseID,
                Repairs.head, Repairs.repairID,
                GoldRates.head, GoldRates.rateID,
                Inventory.head, Inventory.inventoryID,
                Receipts.head, Receipts.receiptID
            };
            Path temp = DATA_FILE.resolveSibling("pos-data.dat.tmp");
            try (ObjectOutputStream out = new ObjectOutputStream(Files.newOutputStream(temp))) {
                out.writeObject(state);
                out.flush();
            }
            try {
                Files.move(temp, DATA_FILE, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(temp, DATA_FILE, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (Exception e) {
            throw new RuntimeException("Could not save POS data: " + e.getMessage(), e);
        }
    }

    public static synchronized void loadData() {
        if (!Files.exists(DATA_FILE)) return;
        try (ObjectInputStream in = new ObjectInputStream(Files.newInputStream(DATA_FILE))) {
            Object[] s = (Object[]) in.readObject();
            Customer.head = (Customer.Node)s[0]; Customer.customerID = (Integer)s[1];
            Category.head = (Category.Node)s[2]; Category.categoryID = (Integer)s[3];
            Item.head = (Item.Node)s[4]; Item.itemID = (Integer)s[5];
            Sales.head = (Sales.Node)s[6]; Sales.saleID = (Integer)s[7];
            Purchases.head = (Purchases.Node)s[8]; Purchases.purchaseID = (Integer)s[9];
            Repairs.head = (Repairs.Node)s[10]; Repairs.repairID = (Integer)s[11];
            GoldRates.head = (GoldRates.Node)s[12]; GoldRates.rateID = (Integer)s[13];
            Inventory.head = (Inventory.Node)s[14]; Inventory.inventoryID = (Integer)s[15];
            Receipts.head = (Receipts.Node)s[16]; Receipts.receiptID = (Integer)s[17];
            normalizeIds();
        } catch (Exception e) {
            throw new RuntimeException("Could not load POS data: " + e.getMessage(), e);
        }
    }

    // Migrate the old category/customer ID 0 format and repair next-ID counters.
    private static void normalizeIds() {
        boolean shiftCustomers = Customer.head != null && Customer.head.CustomerID <= 0;
        if (shiftCustomers) {
            for (Customer.Node n=Customer.head;n!=null;n=n.next) n.CustomerID++;
            for (Sales.Node n=Sales.head;n!=null;n=n.next) n.CustomerID++;
            for (Repairs.Node n=Repairs.head;n!=null;n=n.next) n.CustomerID++;
            for (Receipts.Node n=Receipts.head;n!=null;n=n.next) n.CustomerID++;
        }
        boolean shiftCategories = Category.head != null && Category.head.CategoryID <= 0;
        if (shiftCategories) {
            for (Category.Node n=Category.head;n!=null;n=n.next) n.CategoryID++;
            for (Item.Node n=Item.head;n!=null;n=n.next) n.CategoryID++;
        }
        Customer.customerID = Math.max(Customer.customerID, maxCustomer()+1);
        Category.categoryID = Math.max(Category.categoryID, maxCategory()+1);
        Item.itemID = Math.max(Item.itemID, maxItem()+1);
        Sales.saleID = Math.max(Sales.saleID, maxSale()+1);
        Purchases.purchaseID = Math.max(Purchases.purchaseID, maxPurchase()+1);
        Repairs.repairID = Math.max(Repairs.repairID, maxRepair()+1);
        GoldRates.rateID = Math.max(GoldRates.rateID, maxRate()+1);
        Inventory.inventoryID = Math.max(Inventory.inventoryID, maxInventory()+1);
        Receipts.receiptID = Math.max(Receipts.receiptID, maxReceipt()+1);
        if (Customer.customerID < 1) Customer.customerID=1;
        if (Category.categoryID < 1) Category.categoryID=1;
    }
    private static int maxCustomer(){int m=0;for(Customer.Node n=Customer.head;n!=null;n=n.next)m=Math.max(m,n.CustomerID);return m;}
    private static int maxCategory(){int m=0;for(Category.Node n=Category.head;n!=null;n=n.next)m=Math.max(m,n.CategoryID);return m;}
    private static int maxItem(){int m=0;for(Item.Node n=Item.head;n!=null;n=n.next)m=Math.max(m,n.ItemID);return m;}
    private static int maxSale(){int m=0;for(Sales.Node n=Sales.head;n!=null;n=n.next)m=Math.max(m,n.SaleID);return m;}
    private static int maxPurchase(){int m=0;for(Purchases.Node n=Purchases.head;n!=null;n=n.next)m=Math.max(m,n.PurchaseID);return m;}
    private static int maxRepair(){int m=0;for(Repairs.Node n=Repairs.head;n!=null;n=n.next)m=Math.max(m,n.RepairID);return m;}
    private static int maxRate(){int m=0;for(GoldRates.Node n=GoldRates.head;n!=null;n=n.next)m=Math.max(m,n.RateID);return m;}
    private static int maxInventory(){int m=0;for(Inventory.Node n=Inventory.head;n!=null;n=n.next)m=Math.max(m,n.InventoryID);return m;}
    private static int maxReceipt(){int m=0;for(Receipts.Node n=Receipts.head;n!=null;n=n.next)m=Math.max(m,n.ReceiptID);return m;}
}
