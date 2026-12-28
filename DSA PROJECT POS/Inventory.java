public class Inventory {

    static class Node implements java.io.Serializable {

        int InventoryID;
        int ItemID;
        int StockLeft;

        Node next;

        Node(int InventoryID, int ItemID, int StockLeft) {

            this.InventoryID = InventoryID;
            this.ItemID = ItemID;
            this.StockLeft = StockLeft;

            next = null;
        }

        public void displayInventory() {

            System.out.println("Inventory ID: " + InventoryID);
            System.out.println("Item ID: " + ItemID);
            System.out.println("Stock Left: " + StockLeft);
        }
    }

    static Node head = null;
    static int inventoryID = 1;

    public static boolean addStock(int itemId, int quantity) {

        if (itemId <= 0 || quantity <= 0) {

            return false;
        }

        Node CN = head;

        while (CN != null) {

            if (CN.ItemID == itemId) {

                CN.StockLeft = CN.StockLeft + quantity;

                return true;
            }

            CN = CN.next;
        }

        Node newInventory = new Node(inventoryID, itemId, quantity);

        if (head == null) {

            head = newInventory;

        } else {

            Node CN2 = head;

            while (CN2.next != null) {
                CN2 = CN2.next;
            }

            CN2.next = newInventory;
        }

        inventoryID++;

        return true;
    }

    public static boolean reduceStock(int itemId, int quantity) {

        if (itemId <= 0 || quantity <= 0) {

            return false;
        }

        Node CN = head;

        while (CN != null) {

            if (CN.ItemID == itemId) {

                if (CN.StockLeft >= quantity) {

                    CN.StockLeft = CN.StockLeft - quantity;

                    return true;

                } else {

                    return false;
                }
            }

            CN = CN.next;
        }

        return false;
    }

    public static void displayInventory() {

        if (head == null) {

            System.out.println("No Inventory Available.");
            return;
        }

        Node CN = head;

        while (CN != null) {

            System.out.println("----------------------");
            CN.displayInventory();

            CN = CN.next;
        }
    }

    public static void displayLowStock() {

        Node CN = head;
        boolean found = false;

        while (CN != null) {

            if (CN.StockLeft <= 5) {

                CN.displayInventory();
                System.out.println("----------------------");

                found = true;
            }

            CN = CN.next;
        }

        if (found == false) {

            System.out.println("No Low Stock Items.");
        }
    }
}
