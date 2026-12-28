import java.util.Scanner;

public class Category {

    static class Node implements java.io.Serializable {

        int CategoryID;
        String CategoryName;

        Node next;

        Node(int CategoryID, String CategoryName) {

            this.CategoryID = CategoryID;
            this.CategoryName = CategoryName;
            next = null;
        }

        public void displayCategory() {
            
            System.out.println("Category ID: " + CategoryID);
            System.out.println("Category Name: " + CategoryName);
        }
    }

    static Node head = null;
    static int categoryID = 1;

    public static void addCategory(Scanner input) {

        input.nextLine();

        System.out.print("Enter Category Name: ");
        String name = input.nextLine();

        if (name.length() < 3 || !name.matches("[a-zA-Z ]+")) {
            System.out.println("Invalid Category Name.");
            return;
        }

        Node newCategory = new Node(categoryID, name);

        if (head == null) {
            head = newCategory;
        } else {

            Node CN = head;

            while (CN.next != null) {
                CN = CN.next;
            }

            CN.next = newCategory;
        }

        System.out.println("Category Added Successfully!");
        System.out.println("Category ID: " + categoryID);

        categoryID++;
    }

    public static void displayCategories() {

        if (head == null) {
            System.out.println("No Categories Available.");
            return;
        }

        Node CN = head;

        while (CN != null) {

            CN.displayCategory();
            System.out.println("----------------------");

            CN = CN.next;
        }
    }

    public static void updateCategory(Scanner input, int id) {

        Node CN = head;

        while (CN != null) {

            if (CN.CategoryID == id) {

                input.nextLine();

                System.out.print("Enter New Category Name: ");
                String name = input.nextLine();

                if (name.length() < 3 || !name.matches("[a-zA-Z ]+")) {
                    System.out.println("Invalid Category Name.");
                    return;
                }

                CN.CategoryName = name;

                System.out.println("Category Updated Successfully!");
                return;
            }

            CN = CN.next;
        }

        System.out.println("Category Not Found.");
    }

    public static void deleteCategory(int id) {

        if (head == null) {
            System.out.println("No Categories Available.");
            return;
        }

        if (head.CategoryID == id) {

            head = head.next;

            System.out.println("Category Deleted Successfully!");
            return;
        }

        Node CN = head;

        while (CN.next != null && CN.next.CategoryID != id) {
            CN = CN.next;
        }

        if (CN.next == null) {
            System.out.println("Category Not Found.");
        } else {

            CN.next = CN.next.next;

            System.out.println("Category Deleted Successfully!");
        }
    }
}
