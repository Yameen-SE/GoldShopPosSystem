public class Purchases {

    static class Node {

        int PurchaseID;
        int ItemID;
        String PurchaseDate;
        String SupplierName;
        int Quantity;
        double Cost;

        Node next;

         Node(int purchaseID, int itemID, String purchaseDate,String supplierName, int quantity, double cost) {

            PurchaseID = purchaseID;
            ItemID = itemID;
            PurchaseDate = purchaseDate;
            SupplierName = supplierName;
            Quantity = quantity;
            Cost = cost;

            next = null;
        }

    }
}
 
