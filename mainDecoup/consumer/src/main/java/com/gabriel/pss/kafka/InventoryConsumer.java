package com.gabriel.pss.kafka;

import com.gabriel.pss.payload.Order;
import com.gabriel.pss.payload.Item;
import com.gabriel.pss.payload.Product;
import com.gabriel.pss.repository.ProductRepository;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class InventoryConsumer {

    private final ProductRepository productRepository;

    // Spring injects the Repository here
    public InventoryConsumer(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Transactional
    @KafkaListener(topics = "pss_order", groupId = "inventoryGroup")
    public void updateInventory(Order order) {
        System.out.println(">>> INVENTORY UPDATE START for Order #" + order.getId());

        // 1. Collect all product IDs from the order
        Set<Integer> productIds = order.getItems().stream()
                .map(Item::getProductId)
                .collect(Collectors.toSet());

        // 2. Fetch all products in one batch
        Map<Integer, Product> productMap = productRepository.findAllById(productIds).stream()
                .collect(Collectors.toMap(Product::getId, product -> product));

        List<Product> productsToSave = new java.util.ArrayList<>();

        for (Item item : order.getItems()) {
            Product product = productMap.get(item.getProductId());
            if (product != null) {
                // 3. Calculate and set new stock
                int oldStock = product.getStockQuantity();
                int newStock = oldStock - item.getQuantity();
                product.setStockQuantity(newStock);

                productsToSave.add(product);

                // 4. Print the update
                System.out.printf("   SUCCESS: Product [%s] (ID: %d)%n", product.getName(), product.getId());
                System.out.printf("   Stock Reduced: %d -> %d%n", oldStock, newStock);
            } else {
                System.out.println("   WARNING: Product ID " + item.getProductId() + " not found in inventory!");
            }
        }

        // 5. Save all back to SQL in one batch
        if (!productsToSave.isEmpty()) {
            productRepository.saveAll(productsToSave);
        }

        System.out.println(">>> INVENTORY UPDATE COMPLETE");
    }
}
