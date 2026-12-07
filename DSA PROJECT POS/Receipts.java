public class Receipts {

    static class Node {

        int ReceiptID;
        int SaleID;
        String ReceiptDate;
        double AmountPaid;
        String PaymentMethod;

        Node next;

        Node(int receiptID, int saleID,String receiptDate, double amountPaid,String paymentMethod) {

            ReceiptID = receiptID;
            SaleID = saleID;
            ReceiptDate = receiptDate;
            AmountPaid = amountPaid;
            PaymentMethod = paymentMethod;

            next = null;
        }

        public void displayReceipt() {

            System.out.println("Receipt ID: " + ReceiptID);
            System.out.println("Sale ID: " + SaleID);
            System.out.println("Receipt Date: " + ReceiptDate);
            System.out.println("Amount Paid: " + AmountPaid);
            System.out.println("Payment Method: " + PaymentMethod);
        }
    }

    static Node head = null;
}
