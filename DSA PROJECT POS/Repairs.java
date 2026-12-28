import java.util.Scanner;

public class Repairs {

    static class Node implements java.io.Serializable {

        int RepairID;
        int CustomerID;
        int ItemID;
        String RepairDate;
        String Problem;
        double RepairCharges;
        int Status;

        Node next;

        Node(int RepairID, int CustomerID, int ItemID, String RepairDate, String Problem, double RepairCharges, int Status) {

            this.RepairID = RepairID;
            this.CustomerID = CustomerID;
            this.ItemID = ItemID;
            this.RepairDate = RepairDate;
            this.Problem = Problem;
            this.RepairCharges = RepairCharges;
            this.Status = Status;

            next = null;
        }

        public void displayRepair() {

            System.out.println("Repair ID: " + RepairID);
            System.out.println("Customer ID: " + CustomerID);
            System.out.println("Item ID: " + ItemID);
            System.out.println("Repair Date: " + RepairDate);
            System.out.println("Problem: " + Problem);
            System.out.println("Repair Charges: " + RepairCharges);

            if (Status == 1) {
                System.out.println("Status: Pending");
            } else {
                System.out.println("Status: Completed");
            }
        }
    }

    static Node head = null;
    static int repairID = 1;

    public static void addRepair(Scanner input) {

        System.out.print("Enter Customer ID: ");
        int customerId = input.nextInt();

        Customer.Node CN = Customer.head;
        boolean found = false;

        while (CN != null) {

            if (CN.CustomerID == customerId) {
                found = true;
                break;
            }

            CN = CN.next;
        }

        if (found == false) {
            System.out.println("Customer Not Found.");
            return;
        }

        System.out.print("Enter Item ID: ");
        int itemId = input.nextInt();

        Item.Node CN2 = Item.head;
        boolean itemFound = false;

        while (CN2 != null) {

            if (CN2.ItemID == itemId) {
                itemFound = true;
                break;
            }

            CN2 = CN2.next;
        }

        if (itemFound == false) {
            System.out.println("Item Not Found.");
            return;
        }

        input.nextLine();

        System.out.print("Enter Repair Date: ");
        String date = input.nextLine();

        System.out.print("Enter Problem: ");
        String problem = input.nextLine();

        System.out.print("Enter Repair Charges: ");
        double charges = input.nextDouble();

        if (charges < 0) {
