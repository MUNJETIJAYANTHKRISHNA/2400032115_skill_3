package main;

import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.Query;
import entity.Product;
import util.HibernateUtil;
import java.util.List;

public class MainApp {

    public static void main(String[] args) {
        // Insert records first
        insertProducts();

        Session session = HibernateUtil.getSessionFactory().openSession();
        try {
            System.out.println("====== SORTING ======");
            // Retrieve all products sorted by price ascending
            System.out.println("\n--- All products sorted by price ascending ---");
            Query<Product> q1 = session.createQuery("from Product order by price asc", Product.class);
            printList(q1.list());

            // Retrieve all products sorted by price descending
            System.out.println("\n--- All products sorted by price descending ---");
            Query<Product> q2 = session.createQuery("from Product order by price desc", Product.class);
            printList(q2.list());

            // Retrieve products sorted by quantity highest first
            System.out.println("\n--- All products sorted by quantity highest first ---");
            Query<Product> q3 = session.createQuery("from Product order by quantity desc", Product.class);
            printList(q3.list());

            System.out.println("\n====== PAGINATION ======");
            // Show first 3 products using setFirstResult and setMaxResults
            System.out.println("\n--- First 3 products ---");
            Query<Product> p1 = session.createQuery("from Product", Product.class);
            p1.setFirstResult(0);
            p1.setMaxResults(3);
            printList(p1.list());

            // Show next 3 products
            System.out.println("\n--- Next 3 products ---");
            Query<Product> p2 = session.createQuery("from Product", Product.class);
            p2.setFirstResult(3);
            p2.setMaxResults(3);
            printList(p2.list());

            System.out.println("\n====== AGGREGATE FUNCTIONS ======");
            // Count total number of products
            Query<Long> a1 = session.createQuery("select count(p) from Product p", Long.class);
            System.out.println("Total number of products: " + a1.uniqueResult());

            // Count products where quantity > 0
            Query<Long> a2 = session.createQuery("select count(p) from Product p where p.quantity > 0", Long.class);
            System.out.println("Total products with quantity > 0: " + a2.uniqueResult());

            // Find minimum price
            Query<Double> a4 = session.createQuery("select min(p.price) from Product p", Double.class);
            System.out.println("Minimum price: " + a4.uniqueResult());

            // Find maximum price
            Query<Double> a5 = session.createQuery("select max(p.price) from Product p", Double.class);
            System.out.println("Maximum price: " + a5.uniqueResult());

            System.out.println("\n====== GROUP BY & AGGREGATE ======");
            // Count products grouped by description
            System.out.println("\n--- Count products grouped by description ---");
            Query<Object[]> g1 = session.createQuery("select p.description, count(p) from Product p group by p.description", Object[].class);
            List<Object[]> g1List = g1.list();
            for (Object[] obj : g1List) {
                System.out.println("Description: " + obj[0] + ", Count: " + obj[1]);
            }

            System.out.println("\n====== WHERE CONDITION ======");
            // Filter products within price range (100 to 500)
            System.out.println("\n--- Filter products within price range (100 to 500) ---");
            Query<Product> w1 = session.createQuery("from Product p where p.price between 100 and 500", Product.class);
            printList(w1.list());

            System.out.println("\n====== LIKE QUERIES ======");
            // Names starting with 'A'
            System.out.println("\n--- Names starting with 'A' ---");
            Query<Product> l1 = session.createQuery("from Product p where p.name like 'A%'", Product.class);
            printList(l1.list());

            // Names ending with 'e'
            System.out.println("\n--- Names ending with 'e' ---");
            Query<Product> l2 = session.createQuery("from Product p where p.name like '%e'", Product.class);
            printList(l2.list());

            // Names containing 'pro'
            System.out.println("\n--- Names containing 'pro' ---");
            Query<Product> l3 = session.createQuery("from Product p where lower(p.name) like '%pro%'", Product.class);
            printList(l3.list());

            // Names with exactly 5 characters
            System.out.println("\n--- Names with exactly 5 characters ---");
            Query<Product> l4 = session.createQuery("from Product p where p.name like '_____' ", Product.class);
            printList(l4.list());

        } finally {
            session.close();
        }

        HibernateUtil.getSessionFactory().close();
    }

    private static void insertProducts() {
        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction tx = null;
        try {
            tx = session.beginTransaction();
            
            // Check if products already exist to avoid duplicate inserts on multiple runs
            Long count = session.createQuery("select count(p) from Product p", Long.class).uniqueResult();
            if (count == 0) {
                Product[] products = {
                    new Product("Apple", "Fruit", 150.0, 50),
                    new Product("Orange", "Fruit", 80.0, 80),
                    new Product("Laptop", "Electronics", 850.0, 5),
                    new Product("Mouse", "Electronics", 25.0, 20),
                    new Product("Table", "Furniture", 200.0, 10),
                    new Product("Chair", "Furniture", 100.0, 25),
                    new Product("ProBook", "Electronics", 700.0, 8),
                    new Product("Aloe", "Plant", 30.0, 15)
                };

                for (Product p : products) {
                    session.save(p);
                }
                tx.commit();
                System.out.println("8 products inserted successfully!\n");
            } else {
                tx.rollback();
            }
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
        } finally {
            session.close();
        }
    }

    private static void printList(List<Product> products) {
        for (Product p : products) {
            System.out.println(p);
        }
    }
}
