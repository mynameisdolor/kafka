package com.gabriel.pss.kafka;

import com.gabriel.pss.payload.Item;
import com.gabriel.pss.payload.Order;
import com.gabriel.pss.payload.Product;
import com.gabriel.pss.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anySet;
import static org.mockito.Mockito.*;

public class InventoryConsumerTest {

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private InventoryConsumer inventoryConsumer;

    @BeforeEach
    public void setup() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    public void testUpdateInventory_BatchProcessing() {
        // Given
        Order order = new Order();
        order.setId(1);

        Item item1 = new Item();
        item1.setProductId(101);
        item1.setQuantity(2);

        Item item2 = new Item();
        item2.setProductId(102);
        item2.setQuantity(5);

        order.setItems(Arrays.asList(item1, item2));

        Product product1 = new Product();
        product1.setId(101);
        product1.setName("Product 1");
        product1.setStockQuantity(10);

        Product product2 = new Product();
        product2.setId(102);
        product2.setName("Product 2");
        product2.setStockQuantity(20);

        when(productRepository.findAllById(anySet())).thenReturn(Arrays.asList(product1, product2));

        // When
        inventoryConsumer.updateInventory(order);

        // Then
        // Verify findAllById was called once with the correct IDs
        ArgumentCaptor<Set<Integer>> idCaptor = ArgumentCaptor.forClass(Set.class);
        verify(productRepository, times(1)).findAllById(idCaptor.capture());
        Set<Integer> capturedIds = idCaptor.getValue();
        assertEquals(2, capturedIds.size());
        assert(capturedIds.contains(101));
        assert(capturedIds.contains(102));

        // Verify saveAll was called once
        ArgumentCaptor<List<Product>> productsCaptor = ArgumentCaptor.forClass(List.class);
        verify(productRepository, times(1)).saveAll(productsCaptor.capture());
        List<Product> savedProducts = productsCaptor.getValue();
        assertEquals(2, savedProducts.size());

        // Verify stock levels were updated correctly
        assertEquals(8, product1.getStockQuantity());
        assertEquals(15, product2.getStockQuantity());

        // Ensure legacy methods are NOT called
        verify(productRepository, never()).findById(anyInt());
        verify(productRepository, never()).save(any(Product.class));
    }
}
