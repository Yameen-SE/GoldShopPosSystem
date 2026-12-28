import java.util.Scanner;

public class Sales {

    static class Node implements java.io.Serializable {

        int SaleID;
        int CustomerID;
        int ItemID;
        int Quantity;
        String SaleDate;
        long TotalAmount;
        long AmountPaid;
        String PaymentMethod;
        Node next;

        Node(int saleID, int customerID, int itemID, int quantity, String saleDate, long totalAmount, long amountPaid, String paymentMethod) {

            SaleID = saleID;
            CustomerID = customerID;
            ItemID = itemID;
            Quantity = quantity;
            SaleDate = saleDate;
            TotalAmount = totalAmount;
            AmountPaid = amountPaid;
            PaymentMethod = paymentMethod;
            next = null;
        }
    }

    static Node head = null;
    static int saleID = 1;

    public static void addSale(Scanner input) {

        System.out.println("Select Customer Type:");
        System.out.println("1. Existing Customer");
        System.out.println("2. New Customer");

        System.out.print("Enter Choice: ");
        int customerChoice = input.nextInt();

        int customerId = -1;

        if (customerChoice == 1) {

            if (Customer.head == null) {
                System.out.println("No Customers Available. Add a New Customer.");
                return;
            }

            System.out.print("Enter Customer ID: ");
            customerId = input.nextInt();

            Customer.Node CN = Customer.head;
            boolean customerFound = false;

            while (CN != null) {

                if (CN.CustomerID == customerId) {
                    customerFound = true;
                    break;
                }

                CN = CN.next;
            }

            if (customerFound == false) {
                System.out.println("Customer Not Found.");
                return;
            }

        } else if (customerChoice == 2) {

            customerId = Customer.addCustomer(input);

            if (customerId == -1) {
                System.out.println("Sale Cancelled. Customer Was Not Added.");
                return;
            }

        } else {

            System.out.println("Invalid Customer Choice.");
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

        GoldRates.Node CN3 = GoldRates.head;

        while (CN3 != null && CN3.next != null) {
            CN3 = CN3.next;
        }

        if (CN3 == null) {
            System.out.println("Gold Rate Not Available.");
            return;
        }

        double purityRate = 0;

        if (CN2.Purity.matches("24K")) {
            purityRate = CN3.Rate24K;
        } else if (CN2.Purity.matches("22K")) {
            purityRate = CN3.Rate22K;
        } else if (CN2.Purity.matches("18K")) {
            purityRate = CN3.Rate18K;
        } else {
            System.out.println("Invalid Item Purity.");
            return;
        }

        if (purityRate <= 0) {
            System.out.println("Invalid Gold Rate.");
            return;
        }

        System.out.print("Enter Quantity: ");
        int quantity = input.nextInt();

        if (quantity <= 0) {
            System.out.println("Invalid Quantity.");
            return;
        }

        input.nextLine();

        System.out.print("Enter Sale Date: ");
        String date = input.nextLine();

        if (date.trim().length() == 0) {
            System.out.println("Invalid Sale Date.");
            return;
        }

        double ratePerGram = purityRate / 11.664;
        double itemAmount = (CN2.Weight * ratePerGram)
                + CN2.MakingCharges;

        long total = (long) (itemAmount * quantity + 0.5);

        if (total <= 0) {
            System.out.println("Invalid Sale Amount.");
            return;
        }

        System.out.println("Gold Rate per Gram: "
                + (long) (ratePerGram + 0.5));
        System.out.println("Total Amount: " + total + " Rs");

        System.out.print("Enter Amount Paid: ");
        long amountPaid = input.nextLong();

        if (amountPaid < 0 || amountPaid > total) {
            System.out.println("Invalid Amount Paid.");
            return;
        }

        String method = "None";

        if (amountPaid > 0) {

            System.out.println("Select Payment Method:");
            System.out.println("1. Cash");
            System.out.println("2. Card");
            System.out.println("3. Online");

            System.out.print("Enter Choice: ");
            int choice = input.nextInt();

            if (choice == 1) {
                method = "Cash";
            } else if (choice == 2) {
                method = "Card";
            } else if (choice == 3) {
                method = "Online";
            } else {
                System.out.println("Invalid Payment Method.");
                return;
            }
        }

        boolean stockAvailable = Inventory.reduceStock(itemId, quantity);

        if (stockAvailable == false) {
            System.out.println("Sale Could Not Be Completed.");
            return;
        }

        Node newNode = new Node(
            saleID, customerId, itemId, quantity,
            date, total, amountPaid, method
        );

        if (head == null) {

            head = newNode;

        } else {

            Node CN4 = head;

            while (CN4.next != null) {
                CN4 = CN4.next;
            }

            CN4.next = newNode;
        }

        System.out.println("Sale Added Successfully.");
        System.out.println("Sale ID: " + saleID);

        if (amountPaid > 0) {
            Receipts.addReceipt(newNode, amountPaid, date);
        }

        saleID++;
    }

    public static void displaySales() {

        if (head == null) {
            System.out.println("No Sales Found.");
            return;
        }

        Node CN = head;

        while (CN != null) {

            System.out.println("Sale ID: " + CN.SaleID);
            System.out.println("Customer ID: " + CN.CustomerID);
            System.out.println("Item ID: " + CN.ItemID);
            System.out.println("Quantity: " + CN.Quantity);
            System.out.println("Sale Date: " + CN.SaleDate);
            System.out.println("Total Amount: " + CN.TotalAmount + " Rs");
            System.out.println("Total Paid: " + CN.AmountPaid + " Rs");
            System.out.println("Remaining Amount: " + (CN.TotalAmount - CN.AmountPaid) + " Rs");
            System.out.println("Last Payment Method: " + CN.PaymentMethod);

            if (CN.AmountPaid == 0) {
                System.out.println("Payment Status: Unpaid");
            } else if (CN.AmountPaid < CN.TotalAmount) {
                System.out.println("Payment Status: Partial");
            } else {
                System.out.println("Payment Status: Paid");
            }

            System.out.println("-----------------------------");

            CN = CN.next;
        }
    }

    public static void updatePayment(Scanner input, int id) {

        Node CN = head;

        while (CN != null) {

            if (CN.SaleID == id) {

                long remaining = CN.TotalAmount - CN.AmountPaid;

                if (remaining <= 0) {
                    System.out.println("Payment Already Completed.");
                    return;
                }

                System.out.println("Total Amount: " + CN.TotalAmount + " Rs");
                System.out.println("Already Paid: " + CN.AmountPaid + " Rs");
                System.out.println("Remaining Amount: " + remaining + " Rs");

                System.out.print("Enter Payment Amount: ");
                long payment = input.nextLong();

                if (payment <= 0 || payment > remaining) {
                    System.out.println("Invalid Payment Amount.");
                    return;
                }

                System.out.println("Select Payment Method:");
                System.out.println("1. Cash");
                System.out.println("2. Card");
                System.out.println("3. Online");

                System.out.print("Enter Choice: ");
                int choice = input.nextInt();

                String method;

                if (choice == 1) {
                    method = "Cash";
                } else if (choice == 2) {
                    method = "Card";
                } else if (choice == 3) {
                    method = "Online";
                } else {
                    System.out.println("Invalid Payment Method.");
                    return;
                }

                input.nextLine();

                System.out.print("Enter Payment Date: ");
                String paymentDate = input.nextLine();

                if (paymentDate.trim().length() == 0) {
                    System.out.println("Invalid Payment Date.");
                    return;
                }

                CN.AmountPaid = CN.AmountPaid + payment;
                CN.PaymentMethod = method;

                System.out.println("Payment Updated Successfully.");

                Receipts.addReceipt(CN, payment, paymentDate);
                return;
            }

            CN = CN.next;
        }

        System.out.println("Sale Not Found.");
    }
}
