public class Repairs {
   
   static class Node {
      
      int RepairID;
      int CustomerID;
      int ItemID;
      String RepairDate;
      String Problem;
      double RepairCharges;
      String Status;

      Node next;

      Node(int repairID, int customerID, int itemID,String repairDate, String problem,double repairCharges, String status) {
         RepairID = repairID;
         CustomerID = customerID;
         ItemID = itemID;
         RepairDate = repairDate;
         Problem = problem;
         RepairCharges = repairCharges;
         Status = status;

         next = null;
         
        }
      public void displayRepair() {
         System.out.println("Repair ID: " + RepairID);
         System.out.println("Customer ID: " + CustomerID);
         System.out.println("Item ID: " + ItemID);
         System.out.println("Repair Date: " + RepairDate);
         System.out.println("Problem: " + Problem);
         System.out.println("Repair Charges: " + RepairCharges);
         System.out.println("Status: " + Status);

         }
      }
   static Node head = null;

}
