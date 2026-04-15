package domain.entities;

import domain.IDGenerator.IDGenerator;


import jakarta.persistence.*;
import java.io.Serial;
import java.util.concurrent.atomic.AtomicInteger;

@jakarta.persistence.Entity
@Table(name = "products")
public class Product implements Entity {

    @Serial
    private static final long serialVersionUID = 1L;
    private static final AtomicInteger counter;
    private static final String filepath = "a4-CiprianRad/src/domain/data/product_id";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
//    @Column(name = "id")
    private int id;

    @Column(name = "category")
    private String category;

    @Column(name = "name")
    private String name;

    @Column(name = "price")
    private int price;

    static {
        IDGenerator generator = new IDGenerator(filepath);
        int current_id = generator.ReadFile();
        counter = new AtomicInteger(current_id);
    }

    public Product() {}


//    private static int ReadFile(){
//        File file = new File(filepath);
//        try (Scanner sc = new Scanner(new FileReader(file))) {
//            if (sc.hasNextLine()) {
//                String line = sc.nextLine().trim();
//                int current = Integer.parseInt(line);
//                if (current < 0)
//                {
//                    throw new NegativeNumberException("Negative Product ID in file.");
//                }
//                return current;
//            } else {
//                System.err.println("File empty. Starting Product ID from 100.");
//                return 100;
//            }
//        } catch (FileNotFoundException e) {
//            System.err.println("File not found: " + e.getMessage());
//        } catch (NumberFormatException e) {
//            System.err.println("Invalid number in product_id file. Resetting to 100.");
//        } catch (NegativeNumberException e) {
//            System.err.println("Negative car ID in product_id file. Resetting to 100");
//        }
//        return 100;
//    }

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

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public Product(String category, String name, int price) {
        this.category = category;
        this.name = name;
        this.price = price;
        this.id =  counter.incrementAndGet();
        IDGenerator generator = new IDGenerator(filepath);
        generator.WriteFile(counter.get());
    }

    public Product(int id, String category, String name, int price) {
        this.id = id;
        this.category = category;
        this.name = name;
        this.price = price;
    }


    @Override
    public int getId() {
        return id;
    }

    public int getPrice() {
        return price;
    }

    public void setPrice(int price) {
        this.price = price;
    }

    @Override
    public String toString() {
        return "Product has id: " + this.getId() + "\ncategory: "  + this.getCategory() + "\nname: " + this.getName() + "\nprice: " + this.getPrice();
    }

    @Override
    public boolean equals(Object o) {
        if ((!(o instanceof Product))) return false;
        Product product = (Product) o;
        return this.getId() == product.getId();
    }
}
