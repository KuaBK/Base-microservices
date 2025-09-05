package com.cua.order;

import com.cua.order.event.OrderPlacedEvent;
import com.cua.order.dto.OrderResponse;
import com.cua.order.dto.UserResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OrderService {
    private final OrderRepository orderRepository;
    private final UserClient userClient;
    private final KafkaTemplate<String, OrderPlacedEvent> kafkaTemplate;

    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    public ApiResponse<OrderResponse> getOrderById(UUID id) {
        Order order = orderRepository.findById(id).orElse(null);
        if (order == null) {
            return new ApiResponse<>(400, "Order not found", null);
        }
        UserResponse userResponse = userClient.getUserById(order.getUserId()).getData();
        OrderResponse orderResponse = OrderResponse.builder()
                .id(order.getId())
                .price(order.getPrice())
                .productName(order.getProductName())
                .userResponse(userResponse)
                .build();
        return new ApiResponse<>(200, "lấy order thành công", orderResponse);
    }

    public Order createOrder(Order order) {

        String userId = SecurityContextHolder.getContext().getAuthentication().getPrincipal().toString();
        order.setUserId(UUID.fromString(userId));

        Order saved = orderRepository.save(order);

        // Gửi event Kafka
        OrderPlacedEvent event = OrderPlacedEvent.builder()
                .orderId(saved.getId())
                .userId(saved.getUserId())
                .total(saved.getPrice())
                .build();

        kafkaTemplate.send("order-topic", event);

        return saved;
    }

    public Order updateOrder(UUID id, Order order) {
        return orderRepository.findById(id)
                .map(existing -> {
                    existing.setUserId(order.getUserId());
                    existing.setProductName(order.getProductName());
                    existing.setPrice(order.getPrice());
                    return orderRepository.save(existing);
                })
                .orElseThrow(() -> new RuntimeException("Order not found with id " + id));
    }

    public void deleteOrder(UUID id) {
        orderRepository.deleteById(id);
    }
}
