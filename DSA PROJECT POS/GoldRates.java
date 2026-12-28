import java.util.Scanner;

public class GoldRates {

    static class Node implements java.io.Serializable {

        int RateID;
        String RateDate;
        double Rate24K;
        double Rate22K;
        double Rate18K;

        Node next;

        Node(int RateID, String RateDate, double Rate24K, double Rate22K, double Rate18K) {

            this.RateID = RateID;
            this.RateDate = RateDate;
            this.Rate24K = Rate24K;
            this.Rate22K = Rate22K;
            this.Rate18K = Rate18K;

            next = null;
        }

        void displayGoldRate() {

            System.out.println("Rate ID: " + RateID);
            System.out.println("Date: " + RateDate);
            System.out.println("24K Rate per TOLA: " + (long) (Rate24K + 0.5));
            System.out.println("22K Rate per TOLA: " + (long) (Rate22K + 0.5));
            System.out.println("18K Rate per TOLA: " + (long) (Rate18K + 0.5));
            System.out.println("--------------------------");
        }
    }

    static Node head = null;
    static int rateID = 1;

    public static void addGoldRate(Scanner input) {

        input.nextLine();

        System.out.print("Enter Rate Date: ");
        String date = input.nextLine();

        if (date.trim().isEmpty()) {
            System.out.println("Date Cannot Be Empty.");
            return;
        }

        System.out.print("Enter 24K Gold Rate per TOLA: ");

        if (input.hasNextDouble() == false) {
            System.out.println("Invalid Gold Rate.");
            input.next();
            return;
        }

        double rate24 = input.nextDouble();

        if (rate24 <= 0 || Double.isInfinite(rate24)
                || Double.isNaN(rate24)) {

            System.out.println("Invalid Gold Rate.");
            return;
        }

        double rate22 = rate24 * 22 / 24;
        double rate18 = rate24 * 18 / 24;

        Node newRate = new Node(rateID, date,
                rate24, rate22, rate18);

        if (head == null) {

            head = newRate;

        } else {

            Node CN = head;

            while (CN.next != null) {
                CN = CN.next;
            }

            CN.next = newRate;
        }

        System.out.println("Gold Rate Added Successfully!");
        System.out.println("Rate ID: " + rateID);

        rateID++;
    }

    public static void displayGoldRates() {

        if (head == null) {
            System.out.println("No Gold Rates Found.");
            return;
        }

        Node CN = head;

        while (CN != null) {

            CN.displayGoldRate();

            CN = CN.next;
        }
    }
    
    public static void updateGoldRate(Scanner input, int id) {

        Node CN = head;

        while (CN != null) {

            if (CN.RateID == id) {

                System.out.print("Enter New 24K Gold Rate: ");

                if (input.hasNextDouble() == false) {
                    System.out.println("Invalid Gold Rate.");
                    input.next();
                    return;
                }

                double rate24 = input.nextDouble();

                if (rate24 <= 0 || Double.isInfinite(rate24)
                        || Double.isNaN(rate24)) {

                    System.out.println("Invalid Gold Rate.");
                    return;
                }

                CN.Rate24K = rate24;
                CN.Rate22K = rate24 * 22 / 24;
                CN.Rate18K = rate24 * 18 / 24;

                System.out.println("Gold Rate Updated Successfully!");
                return;
            }

            CN = CN.next;
        }

        System.out.println("Gold Rate Not Found.");
    }
}
