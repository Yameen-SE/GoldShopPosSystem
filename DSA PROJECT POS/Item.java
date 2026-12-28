import java.util.Scanner;

public class Item {

    static class Node implements java.io.Serializable {

        int ItemID;
        String ItemName;
        int CategoryID;
        double Weight;
        String Purity;
        double MakingCharges;
        double Price;

        Node next;

        Node(int ItemID, String ItemName, int CategoryID, double Weight, String Purity, double MakingCharges, double Price) {

            this.ItemID = ItemID;
            this.ItemName = ItemName;
            this.CategoryID = CategoryID;
            this.Weight = Weight;
            this.Purity = Purity;
            this.MakingCharges = MakingCharges;
            this.Price = Price;

            next = null;
        }

        public void displayItem() {
            System.out.println("Item ID: " + ItemID);
            System.out.println("Item Name: " + ItemName);
            System.out.println("Category ID: " + CategoryID);
            System.out.println("Weight: " + Weight + " grams");
            System.out.println("Purity: " + Purity);
            System.out.println("Making Charges: " + MakingCharges);
            System.out.println("Recorded Price: " + (long) (Price + 0.5));
        }
    }

    static Node head = null;
    static int itemID = 1;

    public static void addItem(Scanner input) {

        input.nextLine();

        System.out.print("Enter Item Name: ");
        String name = input.nextLine();

        if (name.length() < 3 || !name.matches("[a-zA-Z ]+")) {

            System.out.println("Invalid Item Name.");
            return;
        }

        System.out.print("Enter Category ID: ");
        int categoryId = input.nextInt();

        Category.Node CN = Category.head;
        boolean found = false;

        while (CN != null) {

            if (CN.CategoryID == categoryId) {
                found = true;
                break;
            }

            CN = CN.next;
        }

        if (found == false) {

            System.out.println("Category ID Not Found.");
            return;
        }

        System.out.print("Enter Weight in Grams: ");
        double weight = input.nextDouble();

        if (weight <= 0) {

            System.out.println("Invalid Weight.");
            return;
        }

        System.out.println("Select Gold Purity:");
        System.out.println("1. 24K");
        System.out.println("2. 22K");
        System.out.println("3. 18K");
        System.out.print("Enter Choice: ");
        int purityChoice = input.nextInt();

        String purity = "";

        if (purityChoice == 1) {
            purity = "24K";
        } else if (purityChoice == 2) {
            purity = "22K";
        } else if (purityChoice == 3) {
            purity = "18K";
        } else {
            System.out.println("Invalid Purity Choice.");
            return;
        }

        System.out.print("Enter Making Charges per Item: ");
        double makingCharges = input.nextDouble();

        if (makingCharges < 0) {

            System.out.println("Invalid Making Charges.");
            return;
        }

        System.out.print("Enter Recorded Item Price: ");
        double price = input.nextDouble();

        if (price <= 0) {

            System.out.println("Invalid Price.");
            return;
        }

        Node newItem = new Node(itemID, name, categoryId, weight, purity, makingCharges, price);

        if (head == null) {

            head = newItem;

        } else {

            Node CN2 = head;

            while (CN2.next != null) {
                CN2 = CN2.next;
            }

            CN2.next = newItem;
        }

        System.out.println("Item Added Successfully!");
        System.out.println("Item ID: " + itemID);

        itemID++;
    }

    public static void displayItems() {

        if (head == null) {

            System.out.println("No Items Available.");
            return;
        }

        Node CN = head;

        while (CN != null) {

            System.out.println("----------------------");
            CN.displayItem();

            CN = CN.next;
        }
    }

    public static void deleteItem(int id) {

        if (head == null) {

            System.out.println("No Items Available.");
            return;
        }

        if (head.ItemID == id) {

            head = head.next;

            System.out.println("Item Deleted Successfully!");
            return;
        }

        Node CN = head;

        while (CN.next != null && CN.next.ItemID != id) {

            CN = CN.next;
        }

        if (CN.next == null) {

            System.out.println("Item Not Found.");

        } else {

            CN.next = CN.next.next;

            System.out.println("Item Deleted Successfully!");
        }
    }
}
