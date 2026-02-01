package com.example.smarteurosupply.controller;

import com.example.smarteurosupply.dto.product.CreateOrderRequest;
import com.example.smarteurosupply.dto.product.OrderResponse;
import com.example.smarteurosupply.mapper.OrderMapper;
import com.example.smarteurosupply.model.product.Order;
import com.example.smarteurosupply.service.OrderService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import jakarta.validation.Valid;


@Controller
@RequestMapping(value = "/api/v1/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;
    private final OrderMapper orderMapper;
    @PostMapping
    @PreAuthorize("hasAuthority('BUYER')")
    public ResponseEntity<OrderResponse> createOrder(
            @RequestBody @Valid CreateOrderRequest dto,
            HttpServletRequest request
    ) {
        Order order = orderMapper.toOrder(dto);
        String baseUrl = request.getScheme() + "://" + request.getServerName();
        orderService.create(order, baseUrl);
        return new ResponseEntity<>(orderMapper.toDto(order), HttpStatus.CREATED);
    }
}
