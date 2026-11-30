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
