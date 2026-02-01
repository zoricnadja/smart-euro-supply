package com.example.smarteurosupply.mapper;

import com.example.smarteurosupply.dto.product.CreateOrderRequest;
import com.example.smarteurosupply.dto.product.OrderResponse;
import com.example.smarteurosupply.model.product.Order;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class OrderMapper {
    private final ModelMapper modelMapper;

    public Order toOrder(CreateOrderRequest dto){
        return modelMapper.map(dto, Order.class);
    }
    public OrderResponse toDto(Order order){
        return modelMapper.map(order, OrderResponse.class);
    }
}
