public class Customer {

    static class Node {

        int CustomerID;
        String CustomerName;
        String Phone;
        String Address;

        Node next;

        Node(int id, String name, String phone, String address) {
            CustomerID = id;
            CustomerName = name;
            Phone = phone;
            Address = address;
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
    
    public static void addCustomer(Scanner input) {

        input.nextLine();
        String name;
        while (true) {

            System.out.print("Enter Customer Name: ");
            name = input.nextLine();

             if (name.length() >= 3 && name.matches("[a-zA-Z ]+")) {
                break;
            } else {
                System.out.println("Invalid Name. Please enter a valid name.");
            }
        }

        String phone;
        while (true) {
            
            System.out.print("Enter Phone Number: ");
            phone = input.nextLine();

            if (phone.matches("[0-9]{11}")) {
                break; 
            } else {
                System.out.println("Invalid Phone Number. Enter exactly 11 digits.");
            }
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

        customerID++;
    }
    
    public static void displayCustomers() {
        if (head == null) {
            System.out.println("No Customers Available.");
            return;
        }
        Node CN = head;

        while (CN != null) {
            System.out.println("----------------------");
            CN.displayCustomer();
            CN = CN.next;
        }
    }

    public static void searchCustomer(int id) {
        if (head == null) {
            System.out.println("No Customers Available.");
            return;
        }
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
        }
        else {
            CN.next = CN.next.next;
            System.out.println("Customer Deleted Successfully!");
        }
    }
}
