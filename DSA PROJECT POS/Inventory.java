public class Inventory {

    static class Node {

        int InventoryID;
        int ItemID;
        int StockLeft;

        Node next;
        
      Node(int id, int itemID, int stock) {
            InventoryID = id;
            ItemID = itemID;
            StockLeft = stock;
            next = null;
        }

     
        public void displayInventory() {
            System.out.println("Inventory ID: " + InventoryID);
            System.out.println("Item ID: " + ItemID);
            System.out.println("Stock Left: " + StockLeft);
        }
    }

    static Node head = null;
}
