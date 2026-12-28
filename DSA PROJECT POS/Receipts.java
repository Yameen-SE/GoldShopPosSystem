public class Receipts {

    static class Node implements java.io.Serializable {

        int ReceiptID;
        int SaleID;
        int CustomerID;
        int ItemID;
        int Quantity;
        String SaleDate;
        String ReceiptDate;
        long TotalAmount;
        long ThisPayment;
        long TotalPaid;
        long RemainingAmount;
        String PaymentMethod;
        String PaymentStatus;
        Node next;

        Node(int receiptID, Sales.Node sale, long thisPayment,String receiptDate) {

            ReceiptID = receiptID;
            SaleID = sale.SaleID;
            CustomerID = sale.CustomerID;
            ItemID = sale.ItemID;
            Quantity = sale.Quantity;
            SaleDate = sale.SaleDate;
            ReceiptDate = receiptDate;
            TotalAmount = sale.TotalAmount;
            ThisPayment = thisPayment;
            TotalPaid = sale.AmountPaid;
            RemainingAmount = sale.TotalAmount - sale.AmountPaid;
            PaymentMethod = sale.PaymentMethod;

            if (RemainingAmount == 0) {
                PaymentStatus = "Paid";
            } else if (TotalPaid > 0) {
                PaymentStatus = "Partial";
            } else {
                PaymentStatus = "Unpaid";
            }
        }

        public void displayReceipt() {

            System.out.println("       HOREEN JEWELLERS");
            System.out.println("          RECEIPT");
            System.out.println("-----------------------------");
            System.out.println("Receipt ID: " + ReceiptID);
            System.out.println("Sale ID: " + SaleID);
            System.out.println("Customer ID: " + CustomerID);
            System.out.println("Item ID: " + ItemID);
            System.out.println("Quantity: " + Quantity);
            System.out.println("Sale Date: " + SaleDate);
            System.out.println("Receipt Date: " + ReceiptDate);
            System.out.println("-----------------------------");
            System.out.println("Total Sale Amount: " + TotalAmount + " Rs");
            System.out.println("This Payment: " + ThisPayment + " Rs");
            System.out.println("Total Paid: " + TotalPaid + " Rs");
            System.out.println("Remaining Amount: " + RemainingAmount + " Rs");
            System.out.println("Payment Method: " + PaymentMethod);
            System.out.println("Payment Status: " + PaymentStatus);
            System.out.println("-----------------------------");
            System.out.println("       Thank You!");
        }
    }

    static Node head = null;
    static int receiptID = 1;

    public static void addReceipt(Sales.Node sale, long payment,String date) {

        Node newReceipt = new Node(receiptID, sale, payment, date);

        if (head == null) {

            head = newReceipt;

        } else {

            Node CN = head;

            while (CN.next != null) {
                CN = CN.next;
            }

            CN.next = newReceipt;
        }

        receiptID++;
    }

    public static void displayReceipts() {

        if (head == null) {

            System.out.println("No Receipts Available.");
            return;
        }

        Node CN = head;

        while (CN != null) {

            System.out.println("-----------------------------");
            CN.displayReceipt();

            CN = CN.next;
        }
    }
}
