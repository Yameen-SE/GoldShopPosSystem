public class Sales {

    static class Node {

        int SaleID;
        int CustomerID;
        int ItemID;
        String SaleDate;
        int Quantity;
        double Weight;
        String GoldPurity;
        double GoldRateUsed;
        double MakingCharges;
        double TotalAmount;
        String PaymentStatus;

        Node next;

        Node(int saleID, int customerID, int itemID,String saleDate, int quantity, double weight,String goldPurity, double goldRateUsed,double makingCharges, double totalAmount,String paymentStatus) {

            SaleID = saleID;
            CustomerID = customerID;
            ItemID = itemID;
            SaleDate = saleDate;
            Quantity = quantity;
            Weight = weight;
            GoldPurity = goldPurity;
            GoldRateUsed = goldRateUsed;
            MakingCharges = makingCharges;
            TotalAmount = totalAmount;
            PaymentStatus = paymentStatus;

            next = null;
        }
        
        public void displaySale() {

            System.out.println("Sale ID: " + SaleID);
            System.out.println("Customer ID: " + CustomerID);
            System.out.println("Item ID: " + ItemID);
            System.out.println("Sale Date: " + SaleDate);
            System.out.println("Quantity: " + Quantity);
            System.out.println("Weight: " + Weight + " grams");
            System.out.println("Gold Purity: " + GoldPurity);
            System.out.println("Gold Rate Used: " + GoldRateUsed);
            System.out.println("Making Charges: " + MakingCharges);            
            System.out.println("Total Amount: " + TotalAmount);
            System.out.println("Payment Status: " + PaymentStatus);
        }
    }
    
    static Node head = null;
}
    
