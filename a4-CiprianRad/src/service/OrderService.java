package service;

import domain.entities.Order;
import domain.entities.Product;
import repository.repositories.interfaces.IRepository;
import repository.exceptions.RepositoryException;

import java.time.ZoneId;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class OrderService {

    public IRepository<Order> orders;

    public void save(Order order) throws RepositoryException {
        orders.add(order);
    }

    public void delete(int id) {
        orders.delete(id);
    }

    public void update(Order order) {
        orders.update(order);
    }

    public List<Order> getAll() {
        return (List<Order>) orders.getAll();
    }

    public Order getById(int id) {
        return orders.getById(id);
    }

    public OrderService(IRepository<Order> orders) {
        this.orders = orders;
    }

    public IRepository<Order> getRepository() {
        return orders;
    }

//    First report

    private Map<String, Long> countProductsPerCategory() {
        return getAll().stream()
                .flatMap(order -> order.getProducts().stream())
                .collect(Collectors.groupingBy(Product::getCategory, Collectors.counting()));
    }

    private Map<String, Long> sortMapByValueDescending(Map<String, Long> map) {
        return map.entrySet().stream()
                .sorted((e1, e2) -> Long.compare(e2.getValue(), e1.getValue()))
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue,
                        (e1, e2) -> e1,
                        LinkedHashMap::new));
    }

    public Map<String, Long> getProductCountByCategory() {
        Map<String, Long> counts = countProductsPerCategory();
        return sortMapByValueDescending(counts);
    }

//    Second report


    private String getMonthFromOrder(Order order) {
        if (order.getDelivary_date() == null) {
            return "UNKNOWN";
        }

        Date date = order.getDelivary_date();

        if (date instanceof java.sql.Date) {
            return ((java.sql.Date) date).toLocalDate().getMonth().toString();
        }

        return date.toInstant()
                .atZone(ZoneId.systemDefault())
                .getMonth().toString();
    }

    private Map<String, List<Order>> groupOrdersByMonth() {
        return getAll().stream()
                .collect(Collectors.groupingBy(this::getMonthFromOrder));
    }

    private double calculateTotalRevenue(List<Order> orders) {
        return orders.stream()
                .flatMap(o -> o.getProducts().stream())
                .mapToDouble(Product::getPrice)
                .sum();
    }

    private String formatMonthLine(String month, List<Order> orders) {
        long count = orders.size();
        double revenue = calculateTotalRevenue(orders);
        return String.format("%-10s | Orders: %d | Total: %.2f", month, count, revenue);
    }

    public List<String> getMonthsReport() {
        Map<String, List<Order>> ordersByMonth = groupOrdersByMonth();

        return ordersByMonth.entrySet().stream()
                .sorted((entry1, entry2) -> Double.compare(
                        calculateTotalRevenue(entry2.getValue()),
                        calculateTotalRevenue(entry1.getValue())
                ))
                .map(entry -> formatMonthLine(entry.getKey(), entry.getValue()))
                .collect(Collectors.toList());
    }

//    Third Report

    private Map<String, Double> calculateRevenuePerProduct() {
        return getAll().stream()
                .flatMap(order -> order.getProducts().stream())
                .collect(Collectors.groupingBy(
                        Product::getName,
                        Collectors.summingDouble(Product::getPrice)
                ));
    }

    private String formatProfitLine(String productName, Double totalRevenue) {
        return String.format("Product: %-15s | Profit Generated: %.2f", productName, totalRevenue);
    }

    public List<String> getProductProfitReport() {
        Map<String, Double> productRevenue = calculateRevenuePerProduct();

        return productRevenue.entrySet().stream()
                .sorted((e1, e2) -> Double.compare(e2.getValue(), e1.getValue()))
                .map(entry -> formatProfitLine(entry.getKey(), entry.getValue()))
                .collect(Collectors.toList());
    }
}
