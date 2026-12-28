import java.util.Scanner;

public class Purchases {

    static class Node implements java.io.Serializable {

        int PurchaseID;
        int ItemID;
        int Quantity;
        String PurchaseDate;
        double TotalAmount;

        Node next;

        Node(int PurchaseID, int ItemID, int Quantity,String PurchaseDate, double TotalAmount) {

            this.PurchaseID = PurchaseID;
            this.ItemID = ItemID;
            this.Quantity = Quantity;
            this.PurchaseDate = PurchaseDate;
            this.TotalAmount = TotalAmount;

            next = null;
        }

        public void displayPurchase() {

            System.out.println("Purchase ID: " + PurchaseID);
            System.out.println("Item ID: " + ItemID);
            System.out.println("Quantity: " + Quantity);
            System.out.println("Purchase Date: " + PurchaseDate);
            System.out.println("Total Amount: " + (long) (TotalAmount + 0.5) + " Rs");
        }
    }

    static Node head = null;
    static int purchaseID = 1;

    public static void addPurchase(Scanner input) {

        System.out.print("Enter Item ID: ");
        int itemId = input.nextInt();

        Item.Node CN = Item.head;

        boolean found = false;
        double price = 0;

        while (CN != null) {

            if (CN.ItemID == itemId) {

                found = true;
                price = CN.Price;
                break;
            }

            CN = CN.next;
        }

        if (found == false) {

            System.out.println("Item Not Found.");
            return;
        }

        System.out.print("Enter Quantity: ");
        int quantity = input.nextInt();

        if (quantity <= 0) {

            System.out.println("Invalid Quantity.");
            return;
        }

        input.nextLine();

        System.out.print("Enter Purchase Date: ");
        String date = input.nextLine().trim();

        if (date.length() == 0) {
            System.out.println("Invalid Purchase Date.");
            return;
        }

        double total = price * quantity;

        if (Inventory.addStock(itemId, quantity) == false) {
            System.out.println("Purchase Could Not Be Completed.");
            return;
        }

        Node newPurchase = new Node(purchaseID, itemId, quantity, date, total);

        if (head == null) {

            head = newPurchase;

        } else {

            Node CN2 = head;

            while (CN2.next != null) {
                CN2 = CN2.next;
            }

            CN2.next = newPurchase;
        }

        System.out.println("Purchase Added Successfully!");
        System.out.println("Purchase ID: " + purchaseID);
        System.out.println("Total Amount: " + (long) (total + 0.5) + " Rs");

        purchaseID++;
    }

    public static void displayPurchases() {

        if (head == null) {

            System.out.println("No Purchases Available.");
            return;
        }

        Node CN = head;

        while (CN != null) {

            System.out.println("----------------------");
            CN.displayPurchase();

            CN = CN.next;
        }
    }

    public static void deletePurchase(int id) {

        if (head == null) {

            System.out.println("No Purchases Available.");
            return;
        }

        if (head.PurchaseID == id) {

            if (Inventory.reduceStock(head.ItemID, head.Quantity) == false) {
                System.out.println("Purchase Cannot Be Deleted Because Its Stock Has Already Been Used.");
                return;
            }

            head = head.next;

            System.out.println("Purchase Deleted Successfully!");
            return;
        }

        Node CN = head;

        while (CN.next != null && CN.next.PurchaseID != id) {

            CN = CN.next;
        }

        if (CN.next == null) {

            System.out.println("Purchase Not Found.");

        } else {

            if (Inventory.reduceStock(CN.next.ItemID, CN.next.Quantity) == false) {
                System.out.println("Purchase Cannot Be Deleted Because Its Stock Has Already Been Used.");
                return;
            }

            CN.next = CN.next.next;

            System.out.println("Purchase Deleted Successfully!");
        }
    }
}
