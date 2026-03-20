package com.gabriel.pss.kafka;

import com.gabriel.pss.payload.Item;
import com.gabriel.pss.payload.Order;
import com.gabriel.pss.payload.Product;
import com.gabriel.pss.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class InventoryConsumerTest {

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private InventoryConsumer inventoryConsumer;

    private Order testOrder;
    private Item testItem1;
    private Item testItem2;
    private Product testProduct1;
    private Product testProduct2;

    @BeforeEach
    void setUp() {
        testItem1 = new Item();
        testItem1.setProductId(101);
        testItem1.setQuantity(5);

        testItem2 = new Item();
        testItem2.setProductId(102);
        testItem2.setQuantity(2);

        testOrder = new Order();
        testOrder.setId(1);
        testOrder.setItems(Arrays.asList(testItem1, testItem2));

        testProduct1 = new Product();
        testProduct1.setId(101);
        testProduct1.setName("Laptop");
        testProduct1.setStockQuantity(20);

        testProduct2 = new Product();
        testProduct2.setId(102);
        testProduct2.setName("Mouse");
        testProduct2.setStockQuantity(10);
    }

    @Test
    void testUpdateInventory_ProductsFound() {
        when(productRepository.findById(101)).thenReturn(Optional.of(testProduct1));
        when(productRepository.findById(102)).thenReturn(Optional.of(testProduct2));

        inventoryConsumer.updateInventory(testOrder);

        verify(productRepository, times(1)).findById(101);
        verify(productRepository, times(1)).findById(102);

        verify(productRepository, times(1)).save(testProduct1);
        verify(productRepository, times(1)).save(testProduct2);

        assertEquals(15, testProduct1.getStockQuantity());
        assertEquals(8, testProduct2.getStockQuantity());
    }

    @Test
    void testUpdateInventory_ProductNotFound() {
        when(productRepository.findById(101)).thenReturn(Optional.empty());
        when(productRepository.findById(102)).thenReturn(Optional.of(testProduct2));

        inventoryConsumer.updateInventory(testOrder);

        verify(productRepository, times(1)).findById(101);
        verify(productRepository, times(1)).findById(102);

        verify(productRepository, never()).save(testProduct1); // Not saved because not found
        verify(productRepository, times(1)).save(testProduct2);

        assertEquals(8, testProduct2.getStockQuantity());
    }

    @Test
    void testUpdateInventory_EmptyItemsList() {
        testOrder.setItems(Collections.emptyList());

        inventoryConsumer.updateInventory(testOrder);

        verify(productRepository, never()).findById(anyInt());
        verify(productRepository, never()).save(any());
    }
}
