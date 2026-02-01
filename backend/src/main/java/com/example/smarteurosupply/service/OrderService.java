package com.example.smarteurosupply.service;

import com.example.smarteurosupply.model.product.Order;
import com.example.smarteurosupply.model.product.OrderItem;
import com.example.smarteurosupply.model.product.Product;
import com.example.smarteurosupply.repository.product.OrderRepository;
import com.example.smarteurosupply.repository.product.ProductRepository;
import com.example.smarteurosupply.util.PdfUtils;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.LocalDateTime;

@Service
@Slf4j
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final TransactionTemplate transactionTemplate;
    private final ProductRepository productRepository;
    private final EmailService emailService;
    private final PdfUtils pdfUtils;

    public Order create(Order order, String baseUrl) {

        Order createdOrder =  transactionTemplate.execute(status -> {

            for (OrderItem orderItem : order.getOrderItems()) {
                Product product = productRepository.findByIdWithLock(
                        orderItem.getProduct().getId()
                ).orElseThrow(() -> new EntityNotFoundException("Product not found"));

                if (product.getQuantity().getValue() < orderItem.getQuantity()) {
                    throw new IllegalArgumentException("Product quantity less than order quantity");
                }

                product.getQuantity().setValue(
                        product.getQuantity().getValue() - orderItem.getQuantity()
                );

                productRepository.save(product);
            }
            order.setDate(LocalDateTime.now());
            return orderRepository.save(order);
        });
        if (createdOrder != null && createdOrder.getUser() != null && createdOrder.getUser().getEmail() != null) {
            try {
                byte[] pdfBytes = pdfUtils.generateInvoice(createdOrder);
                emailService.sendOrderCreatedEmailWithInvoice(
                        createdOrder.getUser().getEmail(),
                        createdOrder,
                        pdfBytes,
                        baseUrl
                );
            } catch (Exception e) {
                log.error("Failed to send invoice email for order: {}",
                        createdOrder.getId(), e);
            }
        }
        return createdOrder;
    }
}
