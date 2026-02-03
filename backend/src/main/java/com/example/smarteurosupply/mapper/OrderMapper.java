package com.example.smarteurosupply.mapper;

import com.example.smarteurosupply.dto.company.CompanyResponse;
import com.example.smarteurosupply.dto.product.OrderItemResponse;
import com.example.smarteurosupply.dto.product.OrderResponse;
import com.example.smarteurosupply.dto.product.ProductResponse;
import com.example.smarteurosupply.dto.user.UserResponse;
import com.example.smarteurosupply.model.product.Order;
import com.example.smarteurosupply.model.product.OrderItem;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class OrderMapper {

    private final ProductMapper productMapper;
    private final UserMapper userMapper;

    public OrderResponse toDto(Order order) {
        OrderResponse dto = new OrderResponse();
        dto.setId(order.getId());
        dto.setDate(order.getDate());
        dto.setTotal(order.getTotal());
        if (order.getOrderItems() != null) {
            List<OrderItemResponse> orderItemResponses = order.getOrderItems().stream()
                    .map(this::toOrderItemDto)
                    .collect(Collectors.toList());
            dto.setOrderItems(orderItemResponses);
        }

        if (order.getCompany() != null) {
            CompanyResponse companyResponse = new CompanyResponse();
            companyResponse.setId(order.getCompany().getId());
            companyResponse.setName(order.getCompany().getName());
            dto.setCompany(companyResponse);
        }

        if (order.getUser() != null) {
            dto.setUser(userMapper.toDto(order.getUser()));
        }

        return dto;
    }

    private OrderItemResponse toOrderItemDto(OrderItem orderItem) {
        OrderItemResponse dto = new OrderItemResponse();
        dto.setQuantity(orderItem.getQuantity());

        if (orderItem.getProduct() != null) {
            ProductResponse productResponse = productMapper.toDto(orderItem.getProduct());
            dto.setProduct(productResponse);
        }

        return dto;
    }

    public List<OrderResponse> toDtoList(List<Order> orders) {
        return orders.stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }
}