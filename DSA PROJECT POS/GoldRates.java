public class GoldRates {

  static class Node {
    
        int RateID;
        String RateDate;
        double Rate24K;
        double Rate21K;
        double Rate18K;

        Node next;

        Node(int rateID, String rateDate,double rate24K, double rate21K,double rate18K){
            RateID = rateID;
            RateDate = rateDate;
            Rate24K = rate24K;
            Rate21K = rate21K;
            Rate18K = rate18K;
            next = null;
        }
        public void displayGoldRate(){
            System.out.println("Rate ID: " + RateID);
            System.out.println("Rate Date: " + RateDate);
            System.out.println("24K Rate: " + Rate24K);
            System.out.println("21K Rate: " + Rate21K);
            System.out.println("18K Rate: " + Rate18K);
        }
}
