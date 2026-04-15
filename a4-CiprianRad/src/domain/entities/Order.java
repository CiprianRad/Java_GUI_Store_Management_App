package domain.entities;

import domain.IDGenerator.IDGenerator;
import domain.validators.OrderValidator;

import jakarta.persistence.*;
import java.io.Serial;
import java.util.Date;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

@jakarta.persistence.Entity
@Table(name = "orders")
public class Order implements Entity {

    @Serial
    private static final long serialVersionUID = 1L;
    private static final AtomicInteger counter;
    private static final String filepath = "a4-CiprianRad/src/domain/data/order_id";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
//    @Column(name = "id")
    private int id;

    @ManyToMany(fetch = FetchType.EAGER, cascade = CascadeType.MERGE)
    @JoinTable(
            name = "order_items",
            joinColumns = @JoinColumn(name = "order_id"),
            inverseJoinColumns = @JoinColumn(name = "product_id")
    )
    private List<Product> products;

    @Column(name = "delivery_date")
    @Temporal(TemporalType.DATE)
    private Date delivary_date;

    static {
        IDGenerator generator = new IDGenerator(filepath);
        int current_id = generator.ReadFile();
        counter = new AtomicInteger(current_id);
    }



//    private static int ReadFile(){
//        File file = new File(filepath);
//        try (Scanner sc = new Scanner(new FileReader(file))) {
//            if (sc.hasNextLine()) {
//                String line = sc.nextLine().trim();
//                int current = Integer.parseInt(line);
//                if (current < 0)
//                {
//                    throw new NegativeNumberException("Negative order ID in file.");
//                }
//                return current;
//            } else {
//                System.err.println("File empty. Starting order ID from 100.");
//                return 100;
//            }
//        } catch (FileNotFoundException e) {
//            System.err.println("File not found: " + e.getMessage());
//        } catch (NumberFormatException e) {
//            System.err.println("Invalid number in order_id file. Resetting to 100.");
//        } catch (NegativeNumberException e) {
//            System.err.println("Negative car ID in order_id file. Resetting to 100");
//        }
//        return 100;
//    }
//
//    private static void WriteFile(int current) {
//        File file = new File(filepath);
//        try (FileWriter fw = new FileWriter(file, false)) {
//            fw.write(String.valueOf(current));
//            fw.flush();
//        }
//        catch (FileNotFoundException e) {
//            System.err.println("File not found: " + e.getMessage());
//        }
//        catch (IOException e) {
//            System.err.println("Error writing file: " + e.getMessage());
//        }
//    }

    public Order(List<Product> products, Date delivary_date) {
        this.id = counter.incrementAndGet();
        this.products = products;
        this.delivary_date = delivary_date;
        OrderValidator validator = new OrderValidator();
        validator.validate(this);
        IDGenerator generator = new IDGenerator(filepath);
        generator.WriteFile(counter.get());
    }

    public Order(int id,  List<Product> products, Date delivary_date) {
        this.id = id;
        this.products = products;
        this.delivary_date = delivary_date;
        OrderValidator validator = new OrderValidator();
        validator.validate(this);
    }

    public Order() {
    }

    public List<Product> getProducts() {
        return products;
    }

    public void setProducts(List<Product> products) {
        this.products = products;
    }

    public Date getDelivary_date() {
        return delivary_date;
    }

    public void setDelivary_date(Date delivary_date) {
        this.delivary_date = delivary_date;
    }

    @Override
    public int getId() {
        return id;
    }

    @Override
    public String toString() {
        return "Order has id: " + this.getId() + "\nproducts: "  + this.getProducts().toString() + "\ndate: " + this.getDelivary_date().getTime();
    }

    @Override
    public boolean equals(Object o) {
        if ((!(o instanceof Order))) return false;
        Order order = (Order) o;
        return this.getId() == order.getId();
    }
}
