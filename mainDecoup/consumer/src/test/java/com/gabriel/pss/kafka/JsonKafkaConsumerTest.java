package com.gabriel.pss.kafka;

import com.gabriel.pss.payload.Order;
import com.gabriel.pss.repository.OrderRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.times;

@ExtendWith(MockitoExtension.class)
public class JsonKafkaConsumerTest {

    @Mock
    private OrderRepository orderRepository;

    @InjectMocks
    private JsonKafkaConsumer jsonKafkaConsumer;

    @Test
    public void testConsume() {
        // Arrange
        Order order = new Order();
        order.setId(1);
        order.setCustomerName("Test Customer");

        // Act
        jsonKafkaConsumer.consume(order);

        // Assert
        verify(orderRepository, times(1)).save(order);
    }
}
