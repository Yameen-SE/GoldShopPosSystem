import java.util.Scanner;

public class Customer {

    static class Node implements java.io.Serializable {

        int CustomerID;
        String CustomerName;
        String Phone;
        String Address;

        Node next;

        Node(int CustomerID, String CustomerName, String Phone, String Address) {

            this.CustomerID = CustomerID;
            this.CustomerName = CustomerName;
            this.Phone = Phone;
            this.Address = Address;

            next = null;
        }

        public void displayCustomer() {
            System.out.println("Customer ID: " + CustomerID);
            System.out.println("Customer Name: " + CustomerName);
            System.out.println("Phone: " + Phone);
            System.out.println("Address: " + Address);
        }
    }

    static Node head = null;
    static int customerID = 0;

    public static int addCustomer(Scanner input) {
        input.nextLine();

        System.out.print("Enter Customer Name: ");
        String name = input.nextLine();

        if (name.length() < 3 || !name.matches("[a-zA-Z ]+")) {
            System.out.println("Invalid Customer Name.");
            return -1;
        }

        System.out.print("Enter Phone Number: ");
        String phone = input.nextLine();

        if (!phone.matches("[0-9]{11}")) {
            System.out.println("Invalid Phone Number. Enter 11 digits.");
            return -1;
        }

        System.out.print("Enter Address: ");
        String address = input.nextLine();

        Node newCustomer = new Node(customerID, name, phone, address);

        if (head == null) {
            head = newCustomer;
        } else {

            Node CN = head;

            while (CN.next != null) {
                CN = CN.next;
            }

            CN.next = newCustomer;
        }

        System.out.println("Customer Added Successfully!");
        System.out.println("Customer ID: " + customerID);

        int newCustomerID = customerID;
        customerID++;

        return newCustomerID;
    }
    
    public static void displayCustomers() {

        if (head == null) {
            System.out.println("No Customers Available.");
            return;
        }

        Node CN = head;

        while (CN != null) {

            CN.displayCustomer();
            System.out.println("----------------------");

            CN = CN.next;
        }
    }

    public static void searchCustomer(int id) {

        Node CN = head;

        while (CN != null) {

            if (CN.CustomerID == id) {
                System.out.println("Customer Found!");
                CN.displayCustomer();
                return;
            }

            CN = CN.next;
        }

        System.out.println("Customer Not Found.");
    }

    public static void deleteCustomer(int id) {

        if (head == null) {
            System.out.println("No Customers Available.");
            return;
        }

        if (head.CustomerID == id) {

            head = head.next;

            System.out.println("Customer Deleted Successfully!");
            return;
        }

        Node CN = head;

        while (CN.next != null && CN.next.CustomerID != id) {
            CN = CN.next;
        }

        if (CN.next == null) {
            System.out.println("Customer Not Found.");
        } else {

            CN.next = CN.next.next;

            System.out.println("Customer Deleted Successfully!");
        }
    }
}
