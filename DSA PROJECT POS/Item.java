public class Item {

    static class Node {

        int ItemID;
        String ItemName;
        int CategoryID;
        String GoldPurity;
        double Weight;
        double Price;

        Node next;

        Node(int id, String name, int catID, String purity,double weight, double price) {

            ItemID = id;
            ItemName = name;
            CategoryID = catID;
            GoldPurity = purity;
            Weight = weight;
            Price = price;
            next = null;
        }

        public void displayItem() {
            System.out.println("Item ID: " + ItemID);
            System.out.println("Item Name: " + ItemName);
            System.out.println("Category ID: " + CategoryID);
            System.out.println("Gold Purity: " + GoldPurity);
            System.out.println("Weight: " + Weight + " grams");
            System.out.println("Price: " + Price);
        }
    }

    static Node head = null;
}
