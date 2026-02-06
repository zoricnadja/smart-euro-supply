package com.example.smarteurosupply.service;

import com.example.smarteurosupply.dto.product.CreateOrderRequest;
import com.example.smarteurosupply.dto.product.OrderItemRequest;
import com.example.smarteurosupply.dto.product.OrderResponse;
import com.example.smarteurosupply.mapper.OrderMapper;
import com.example.smarteurosupply.model.Company;
import com.example.smarteurosupply.model.CompanyStatus;
import com.example.smarteurosupply.model.user.User;
import com.example.smarteurosupply.model.product.Order;
import com.example.smarteurosupply.model.product.OrderItem;
import com.example.smarteurosupply.model.product.Product;
import com.example.smarteurosupply.repository.CompanyRepository;
import com.example.smarteurosupply.repository.product.OrderRepository;
import com.example.smarteurosupply.repository.product.ProductRepository;
import com.example.smarteurosupply.util.PdfUtils;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final TransactionTemplate transactionTemplate;
    private final ProductRepository productRepository;
    private final CompanyRepository companyRepository;
    private final EmailService emailService;
    private final PdfUtils pdfUtils;
    private final OrderMapper orderMapper;

    public OrderResponse create(CreateOrderRequest request, User user) {

        Order createdOrder =  transactionTemplate.execute(status -> {
            Order order = new Order();
            if (request.getCompanyId() != null) {
                Company comp = companyRepository.findById(request.getCompanyId()).orElseThrow(() -> new EntityNotFoundException("Company not found"));
                order.setCompany(comp);
                if (comp.getStatus() != CompanyStatus.ACTIVE)
                    throw new IllegalArgumentException("Company status not active");
            }
            order.setUser(user);
            order.setOrderItems(new ArrayList<>());
            List<OrderItemRequest> sortedItems = request.getItems().stream()
                    .sorted(Comparator.comparingInt(OrderItemRequest::getProductId))
                    .toList();

            double total = 0.0;
            for (OrderItemRequest orderItem : sortedItems) {
                Product product = productRepository.findByIdWithLock(
                        orderItem.getProductId()
                ).orElseThrow(() -> new EntityNotFoundException("Product not found"));

                if (product.getQuantity().getValue() < orderItem.getQuantity()) {
                    throw new IllegalArgumentException("Product quantity less than order quantity");
                }

                product.getQuantity().setValue(
                        product.getQuantity().getValue() - orderItem.getQuantity()
                );

                productRepository.save(product);
                OrderItem oi = new OrderItem();
                oi.setProduct(product);
                oi.setQuantity(orderItem.getQuantity());
                oi.setPrice(product.getPrice());
                total += product.getPrice() * orderItem.getQuantity();
                order.getOrderItems().add(oi);
            }
            order.setDate(LocalDateTime.now());
            order.setTotal(total);
            return orderRepository.save(order);
        });
        if (createdOrder != null && createdOrder.getUser() != null && createdOrder.getUser().getEmail() != null) {
            try {
                byte[] pdfBytes = pdfUtils.generateInvoice(createdOrder);
                emailService.sendOrderCreatedEmailWithInvoice(
                        createdOrder.getUser().getEmail(),
                        createdOrder,
                        pdfBytes
                );
            } catch (Exception e) {
                log.error("Failed to send invoice email for order: {}",
                        createdOrder.getId(), e);
            }
        }
        if (createdOrder == null) {
            throw new IllegalStateException("Order creation failed");
        }
        return orderMapper.toDto(createdOrder);
    }

    public List<OrderResponse> getOrdersForUserResponses(User user) {
        if (user == null) return List.of();
        List<Order> orders = orderRepository.findAllByUserIdWithItems(user.getId());
        return orderMapper.toDtoList(orders);
    }
}
