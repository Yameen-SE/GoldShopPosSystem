public class Category {

    static class Node {

        int CategoryID;
        String CategoryName;

        Node next;
    
 public Category(int CategoryID, String CategoryName) {

        this.CategoryID = CategoryID;
        this.CategoryName = CategoryName;
    }
    
 public void displayCategory() {

        System.out.println("Category ID: " + CategoryID);
        System.out.println("Category Name: " + CategoryName);
    }
}
