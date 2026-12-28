import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.LocalDate;
import java.util.*;

public class WebServer {
    private static final int PORT = 8081;
    private static final Object DATA_LOCK = new Object();

    public static void main(String[] args) throws Exception {
        FileManager.loadData();
        FileManager.saveData(); // persist any legacy ID migration immediately
        HttpServer server = HttpServer.create(new InetSocketAddress(PORT), 0);
        server.createContext("/api/data", WebServer::getData);
        server.createContext("/api/action", WebServer::action);
        server.createContext("/", WebServer::serveFile);
        server.setExecutor(java.util.concurrent.Executors.newCachedThreadPool());
        server.start();
        System.out.println("Horeen Jewellers POS running at http://localhost:" + PORT);
    }

    private static void serveFile(HttpExchange ex) throws IOException {
        String requestPath = ex.getRequestURI().getPath();
        if (requestPath.equals("/")) requestPath = "/index.html";
        Path webRoot = Paths.get("web").toAbsolutePath().normalize();
        Path file = webRoot.resolve(requestPath.substring(1)).normalize();
        if (!file.startsWith(webRoot) || !Files.isRegularFile(file)) {
            send(ex, 404, "text/plain; charset=utf-8", "File not found"); return;
        }
        String type = requestPath.endsWith(".css") ? "text/css; charset=utf-8"
                : requestPath.endsWith(".js") ? "application/javascript; charset=utf-8"
                : "text/html; charset=utf-8";
        byte[] bytes = Files.readAllBytes(file);
        ex.getResponseHeaders().set("Content-Type", type);
        ex.getResponseHeaders().set("Cache-Control", "no-store");
        ex.sendResponseHeaders(200, bytes.length);
        ex.getResponseBody().write(bytes);
        ex.close();
    }

    private static void getData(HttpExchange ex) throws IOException {
        if (!"GET".equals(ex.getRequestMethod())) {
            sendJson(ex, 405, "{\"ok\":false,\"message\":\"GET required\"}"); return;
        }
        synchronized (DATA_LOCK) {
            try {
                FileManager.loadData();
                sendJson(ex, 200, dataJson());
            } catch (RuntimeException e) {
                sendJson(ex, 500, errorJson("Could not load saved data: " + e.getMessage()));
            }
        }
    }

    private static void action(HttpExchange ex) throws IOException {
        if (!"POST".equals(ex.getRequestMethod())) {
            sendJson(ex, 405, errorJson("POST required")); return;
        }
        Map<String,String> p = parseForm(new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
        synchronized (DATA_LOCK) {
            try {
                FileManager.loadData();
                String message = perform(p.getOrDefault("op", ""), p);
                FileManager.saveData();
                sendJson(ex, 200, "{\"ok\":true,\"message\":" + q(message) + ",\"data\":" + dataJson() + "}");
            } catch (IllegalArgumentException e) {
                sendJson(ex, 400, errorJson(e.getMessage()));
            } catch (Exception e) {
                sendJson(ex, 500, errorJson("Operation failed: " + safeMessage(e)));
            }
        }
    }

    private static String perform(String op, Map<String,String> p) {
        if (op.equals("addCustomer")) {
            Customer.Node n = createCustomer(required(p,"name"), required(p,"phone"), required(p,"address"));
            return "Customer saved. ID: " + n.CustomerID;
        }
        if (op.equals("deleteCustomer")) {
            int id=positive(p,"id");
            if (findCustomer(id)==null) throw new IllegalArgumentException("Customer not found.");
            if (hasCustomerReferences(id)) throw new IllegalArgumentException("Customer is linked to sales or repairs and cannot be deleted.");
            Customer.Node prev=null,n=Customer.head;
            while(n!=null && n.CustomerID!=id){prev=n;n=n.next;}
            if(prev==null)Customer.head=n.next;else prev.next=n.next;
            return "Customer deleted.";
        }
        if (op.equals("addCategory")) {
            String name=required(p,"name");
            if(name.length()<2) throw new IllegalArgumentException("Enter a category name (at least 2 characters).");
            Category.Node n=new Category.Node(Category.categoryID++,name);
            appendCategory(n); return "Category saved. ID: "+n.CategoryID;
        }
        if (op.equals("deleteCategory")) {
            int id=positive(p,"id");
            if(findCategory(id)==null)throw new IllegalArgumentException("Category not found.");
            for(Item.Node i=Item.head;i!=null;i=i.next) if(i.CategoryID==id)
                throw new IllegalArgumentException("This category is assigned to an item.");
            Category.Node prev=null,n=Category.head;
            while(n!=null&&n.CategoryID!=id){prev=n;n=n.next;}
            if(prev==null)Category.head=n.next;else prev.next=n.next;
            return "Category deleted.";
        }
        if (op.equals("addItem")) {
            String name=required(p,"name"),purity=required(p,"purity");
            int cat=positive(p,"categoryId");
            double weight=decimal(p,"weight"),making=decimal(p,"making"),price=decimal(p,"price");
            if(name.length()<2 || !name.matches("[\\p{L}\\p{N} .'-]+"))
                throw new IllegalArgumentException("Item name can contain letters, numbers, spaces, dots, apostrophes and hyphens.");
            if(findCategory(cat)==null)throw new IllegalArgumentException("Please select a valid category.");
            if(weight<=0 || making<0 || price<=0)throw new IllegalArgumentException("Weight and price must be positive; making charges cannot be negative.");
            if(!validPurity(purity))throw new IllegalArgumentException("Select 24K, 22K or 18K purity.");
            Item.Node n=new Item.Node(Item.itemID++,name,cat,weight,purity,making,price);
            appendItem(n); return "Item saved. ID: "+n.ItemID;
        }
        if (op.equals("deleteItem")) {
            int id=positive(p,"id"); if(findItem(id)==null)throw new IllegalArgumentException("Item not found.");
            for(Sales.Node s=Sales.head;s!=null;s=s.next)if(s.ItemID==id)throw new IllegalArgumentException("Item has sales and cannot be deleted.");
            for(Purchases.Node s=Purchases.head;s!=null;s=s.next)if(s.ItemID==id)throw new IllegalArgumentException("Item has purchase records and cannot be deleted.");
            for(Repairs.Node r=Repairs.head;r!=null;r=r.next)if(r.ItemID==id)throw new IllegalArgumentException("Item has repair records and cannot be deleted.");
            unlinkItem(id); return "Item deleted.";
        }
        if (op.equals("addGoldRate")) {
            String date=required(p,"date"); double rate=decimal(p,"rate");
            if(rate<=0)throw new IllegalArgumentException("Gold rate must be greater than zero.");
            GoldRates.Node n=new GoldRates.Node(GoldRates.rateID++,date,rate,rate*22/24,rate*18/24);
            appendGoldRate(n); return "Gold rate saved.";
        }
        if (op.equals("updateGoldRate")) {
            int id=positive(p,"id"); double rate=decimal(p,"rate");
            if(rate<=0)throw new IllegalArgumentException("Rate must be greater than zero.");
            for(GoldRates.Node n=GoldRates.head;n!=null;n=n.next)if(n.RateID==id){
                n.Rate24K=rate;n.Rate22K=rate*22/24;n.Rate18K=rate*18/24;return "Gold rate updated.";
            }
            throw new IllegalArgumentException("Gold rate not found.");
        }
        if (op.equals("addPurchase")) {
            int itemId=positive(p,"itemId"),qty=positive(p,"quantity");String date=required(p,"date");
            Item.Node item=findItem(itemId);if(item==null)throw new IllegalArgumentException("Item not found.");
            Inventory.addStock(itemId,qty);
            Purchases.Node n=new Purchases.Node(Purchases.purchaseID++,itemId,qty,date,item.Price*qty);
            appendPurchase(n);return "Purchase saved. Stock increased. ID: "+n.PurchaseID;
        }
        if (op.equals("deletePurchase")) {
            int id=positive(p,"id");Purchases.Node prev=null,n=Purchases.head;
            while(n!=null&&n.PurchaseID!=id){prev=n;n=n.next;}
            if(n==null)throw new IllegalArgumentException("Purchase not found.");
            if(!Inventory.reduceStock(n.ItemID,n.Quantity))throw new IllegalArgumentException("Purchase cannot be deleted because some stock has already been used.");
            if(prev==null)Purchases.head=n.next;else prev.next=n.next;
            return "Purchase deleted and stock adjusted.";
        }
        if (op.equals("addSale")) {
            int itemId=positive(p,"itemId"),qty=positive(p,"quantity");
            String date=p.getOrDefault("date",LocalDate.now().toString()).trim();
            String method=p.getOrDefault("method","").trim();
            long paid=longNum(p,"paid");
            int customerId;
            if ("new".equals(p.get("customerType"))) {
                Customer.Node customer=createCustomer(required(p,"customerName"),required(p,"customerPhone"),required(p,"customerAddress"));
                customerId=customer.CustomerID;
            } else {
                customerId=positive(p,"customerId");
                if(findCustomer(customerId)==null)throw new IllegalArgumentException("Please select an existing customer.");
            }
            Item.Node item=findItem(itemId);if(item==null)throw new IllegalArgumentException("Please select a valid item.");
            if(date.isEmpty())throw new IllegalArgumentException("Sale date is required.");
            GoldRates.Node rate=latestRate(); if(rate==null)throw new IllegalArgumentException("Please add today's gold rate before creating a sale.");
            double purityRate=item.Purity.equals("24K")?rate.Rate24K:item.Purity.equals("22K")?rate.Rate22K:rate.Rate18K;
            double perGram=purityRate/11.664;
            long total=Math.round(((item.Weight*perGram)+item.MakingCharges)*qty);
            if(total<=0||paid<0||paid>total)throw new IllegalArgumentException("Payment must be between 0 and total amount ("+total+" Rs).");
            if(paid>0&&!validMethod(method))throw new IllegalArgumentException("Select Cash, Card or Online.");
            if(!Inventory.reduceStock(itemId,qty))throw new IllegalArgumentException("Insufficient stock. Record a purchase first.");
            Sales.Node n=new Sales.Node(Sales.saleID++,customerId,itemId,qty,date,total,paid,paid==0?"None":method);
            appendSale(n);
            Receipts.addReceipt(n,paid,date);
            return "Sale created. ID: "+n.SaleID+" | Total: "+total+" Rs";
        }
        if (op.equals("updatePayment")) {
            int id=positive(p,"id");long payment=longNum(p,"payment");
            String method=required(p,"method"),date=required(p,"date");
            for(Sales.Node n=Sales.head;n!=null;n=n.next)if(n.SaleID==id){
                long left=n.TotalAmount-n.AmountPaid;
                if(payment<=0||payment>left)throw new IllegalArgumentException("Payment must be within remaining amount ("+left+" Rs).");
                if(!validMethod(method))throw new IllegalArgumentException("Select Cash, Card or Online.");
                n.AmountPaid+=payment;n.PaymentMethod=method;Receipts.addReceipt(n,payment,date);
                return "Payment saved and receipt generated.";
            }
            throw new IllegalArgumentException("Sale not found.");
        }
        if (op.equals("addRepair")) {
            int customerId=positive(p,"customerId"),itemId=positive(p,"itemId");
            String date=required(p,"date"),problem=required(p,"problem");double charges=decimal(p,"charges");
            if(findCustomer(customerId)==null||findItem(itemId)==null)throw new IllegalArgumentException("Select an existing customer and item.");
            if(charges<0)throw new IllegalArgumentException("Repair charges cannot be negative.");
            Repairs.Node n=new Repairs.Node(Repairs.repairID++,customerId,itemId,date,problem,charges,1);
            appendRepair(n);return "Repair saved. ID: "+n.RepairID;
        }
        if (op.equals("updateRepair")) {
            int id=positive(p,"id"),status=positive(p,"status");
            if(status!=1&&status!=2)throw new IllegalArgumentException("Invalid repair status.");
            for(Repairs.Node n=Repairs.head;n!=null;n=n.next)if(n.RepairID==id){n.Status=status;return "Repair status updated.";}
            throw new IllegalArgumentException("Repair not found.");
        }
        throw new IllegalArgumentException("Unknown operation.");
    }

    private static Customer.Node createCustomer(String name,String phone,String address) {
        if(name.trim().length()<2)throw new IllegalArgumentException("Customer name must contain at least 2 characters.");
        if(!phone.matches("[0-9]{11}"))throw new IllegalArgumentException("Phone number must be exactly 11 digits.");
        Customer.Node n=new Customer.Node(Customer.customerID++,name.trim(),phone,address.trim());
        appendCustomer(n);return n;
    }
    private static String dataJson() {
        StringBuilder b=new StringBuilder("{");
        b.append("\"customers\":[");boolean f=true;
        for(Customer.Node n=Customer.head;n!=null;n=n.next){if(!f)b.append(',');f=false;b.append("{\"id\":").append(n.CustomerID).append(",\"name\":").append(q(n.CustomerName)).append(",\"phone\":").append(q(n.Phone)).append(",\"address\":").append(q(n.Address)).append('}');}
        b.append("],\"categories\":[");f=true;
        for(Category.Node n=Category.head;n!=null;n=n.next){if(!f)b.append(',');f=false;b.append("{\"id\":").append(n.CategoryID).append(",\"name\":").append(q(n.CategoryName)).append('}');}
        b.append("],\"items\":[");f=true;
        for(Item.Node n=Item.head;n!=null;n=n.next){if(!f)b.append(',');f=false;b.append("{\"id\":").append(n.ItemID).append(",\"name\":").append(q(n.ItemName)).append(",\"categoryId\":").append(n.CategoryID).append(",\"weight\":").append(n.Weight).append(",\"purity\":").append(q(n.Purity)).append(",\"making\":").append(n.MakingCharges).append(",\"price\":").append(n.Price).append('}');}
        b.append("],\"goldRates\":[");f=true;
        for(GoldRates.Node n=GoldRates.head;n!=null;n=n.next){if(!f)b.append(',');f=false;b.append("{\"id\":").append(n.RateID).append(",\"date\":").append(q(n.RateDate)).append(",\"rate24\":").append(n.Rate24K).append(",\"rate22\":").append(n.Rate22K).append(",\"rate18\":").append(n.Rate18K).append('}');}
        b.append("],\"inventory\":[");f=true;
        for(Inventory.Node n=Inventory.head;n!=null;n=n.next){if(!f)b.append(',');f=false;b.append("{\"id\":").append(n.InventoryID).append(",\"itemId\":").append(n.ItemID).append(",\"stock\":").append(n.StockLeft).append('}');}
        b.append("],\"purchases\":[");f=true;
        for(Purchases.Node n=Purchases.head;n!=null;n=n.next){if(!f)b.append(',');f=false;b.append("{\"id\":").append(n.PurchaseID).append(",\"itemId\":").append(n.ItemID).append(",\"quantity\":").append(n.Quantity).append(",\"date\":").append(q(n.PurchaseDate)).append(",\"total\":").append(n.TotalAmount).append('}');}
        b.append("],\"sales\":[");f=true;
        for(Sales.Node n=Sales.head;n!=null;n=n.next){if(!f)b.append(',');f=false;b.append("{\"id\":").append(n.SaleID).append(",\"customerId\":").append(n.CustomerID).append(",\"itemId\":").append(n.ItemID).append(",\"quantity\":").append(n.Quantity).append(",\"date\":").append(q(n.SaleDate)).append(",\"total\":").append(n.TotalAmount).append(",\"paid\":").append(n.AmountPaid).append(",\"method\":").append(q(n.PaymentMethod)).append('}');}
        b.append("],\"repairs\":[");f=true;
        for(Repairs.Node n=Repairs.head;n!=null;n=n.next){if(!f)b.append(',');f=false;b.append("{\"id\":").append(n.RepairID).append(",\"customerId\":").append(n.CustomerID).append(",\"itemId\":").append(n.ItemID).append(",\"date\":").append(q(n.RepairDate)).append(",\"problem\":").append(q(n.Problem)).append(",\"charges\":").append(n.RepairCharges).append(",\"status\":").append(n.Status).append('}');}
        b.append("],\"receipts\":[");f=true;
        for(Receipts.Node n=Receipts.head;n!=null;n=n.next){if(!f)b.append(',');f=false;b.append("{\"id\":").append(n.ReceiptID).append(",\"saleId\":").append(n.SaleID).append(",\"customerId\":").append(n.CustomerID).append(",\"itemId\":").append(n.ItemID).append(",\"quantity\":").append(n.Quantity).append(",\"saleDate\":").append(q(n.SaleDate)).append(",\"date\":").append(q(n.ReceiptDate)).append(",\"payment\":").append(n.ThisPayment).append(",\"total\":").append(n.TotalAmount).append(",\"paid\":").append(n.TotalPaid).append(",\"remaining\":").append(n.RemainingAmount).append(",\"method\":").append(q(n.PaymentMethod)).append(",\"status\":").append(q(n.PaymentStatus)).append('}');}
        return b.append("]}").toString();
    }

    private static Map<String,String> parseForm(String body) {
        Map<String,String> m=new HashMap<>();
        for(String part:body.split("&")){String[] a=part.split("=",2);try{m.put(URLDecoder.decode(a[0],"UTF-8"),a.length>1?URLDecoder.decode(a[1],"UTF-8"):"");}catch(Exception ignored){}}
        return m;
    }
    private static String required(Map<String,String> p,String k){String v=p.getOrDefault(k,"").trim();if(v.isEmpty())throw new IllegalArgumentException("Please fill: "+k+".");return v;}
    private static int positive(Map<String,String> p,String k){try{int n=Integer.parseInt(required(p,k));if(n<=0)throw new Exception();return n;}catch(Exception e){throw new IllegalArgumentException("Invalid "+k+".");}}
    private static long longNum(Map<String,String> p,String k){try{long n=Long.parseLong(required(p,k));if(n<0)throw new Exception();return n;}catch(Exception e){throw new IllegalArgumentException("Invalid amount.");}}
    private static double decimal(Map<String,String> p,String k){try{double d=Double.parseDouble(required(p,k));if(Double.isNaN(d)||Double.isInfinite(d))throw new Exception();return d;}catch(Exception e){throw new IllegalArgumentException("Invalid numeric value for "+k+".");}}
    private static boolean validMethod(String m){return m.equals("Cash")||m.equals("Card")||m.equals("Online");}
    private static boolean validPurity(String p){return p.equals("24K")||p.equals("22K")||p.equals("18K");}
    private static String q(String s){if(s==null)return "\"\"";return "\""+s.replace("\\","\\\\").replace("\"","\\\"").replace("\n","\\n").replace("\r","\\r")+"\"";}
    private static String errorJson(String s){return "{\"ok\":false,\"message\":"+q(s)+"}";}
    private static String safeMessage(Exception e){return e.getMessage()==null?e.getClass().getSimpleName():e.getMessage();}
    private static void sendJson(HttpExchange ex,int code,String s)throws IOException{send(ex,code,"application/json; charset=utf-8",s);}
    private static void send(HttpExchange ex,int code,String type,String s)throws IOException{byte[] bytes=s.getBytes(StandardCharsets.UTF_8);ex.getResponseHeaders().set("Content-Type",type);ex.getResponseHeaders().set("Cache-Control","no-store");ex.sendResponseHeaders(code,bytes.length);ex.getResponseBody().write(bytes);ex.close();}
    private static Customer.Node findCustomer(int id){for(Customer.Node n=Customer.head;n!=null;n=n.next)if(n.CustomerID==id)return n;return null;}
    private static Category.Node findCategory(int id){for(Category.Node n=Category.head;n!=null;n=n.next)if(n.CategoryID==id)return n;return null;}
    private static Item.Node findItem(int id){for(Item.Node n=Item.head;n!=null;n=n.next)if(n.ItemID==id)return n;return null;}
    private static GoldRates.Node latestRate(){GoldRates.Node n=GoldRates.head;if(n==null)return null;while(n.next!=null)n=n.next;return n;}
    private static boolean hasCustomerReferences(int id){for(Sales.Node n=Sales.head;n!=null;n=n.next)if(n.CustomerID==id)return true;for(Repairs.Node n=Repairs.head;n!=null;n=n.next)if(n.CustomerID==id)return true;return false;}
    private static void appendCustomer(Customer.Node n){if(Customer.head==null)Customer.head=n;else{Customer.Node c=Customer.head;while(c.next!=null)c=c.next;c.next=n;}}
    private static void appendCategory(Category.Node n){if(Category.head==null)Category.head=n;else{Category.Node c=Category.head;while(c.next!=null)c=c.next;c.next=n;}}
    private static void appendItem(Item.Node n){if(Item.head==null)Item.head=n;else{Item.Node c=Item.head;while(c.next!=null)c=c.next;c.next=n;}}
    private static void appendGoldRate(GoldRates.Node n){if(GoldRates.head==null)GoldRates.head=n;else{GoldRates.Node c=GoldRates.head;while(c.next!=null)c=c.next;c.next=n;}}
    private static void appendPurchase(Purchases.Node n){if(Purchases.head==null)Purchases.head=n;else{Purchases.Node c=Purchases.head;while(c.next!=null)c=c.next;c.next=n;}}
    private static void appendSale(Sales.Node n){if(Sales.head==null)Sales.head=n;else{Sales.Node c=Sales.head;while(c.next!=null)c=c.next;c.next=n;}}
    private static void appendRepair(Repairs.Node n){if(Repairs.head==null)Repairs.head=n;else{Repairs.Node c=Repairs.head;while(c.next!=null)c=c.next;c.next=n;}}
    private static void unlinkItem(int id){Item.Node prev=null,n=Item.head;while(n!=null&&n.ItemID!=id){prev=n;n=n.next;}if(prev==null)Item.head=n.next;else prev.next=n.next;}
}
