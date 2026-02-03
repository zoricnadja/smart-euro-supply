package com.example.smarteurosupply.controller;

import com.example.smarteurosupply.dto.product.CreateOrderRequest;
import com.example.smarteurosupply.dto.product.OrderResponse;
import com.example.smarteurosupply.model.user.User;
import com.example.smarteurosupply.service.OrderService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.Authentication;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import jakarta.validation.Valid;

import java.util.Objects;


@Controller
@RequestMapping(value = "/api/v1/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    @PreAuthorize("hasAuthority('BUYER')")
    public ResponseEntity<OrderResponse> createOrder(
            @RequestBody @Valid CreateOrderRequest dto
    ) {
        User user = (User) Objects.requireNonNull(SecurityContextHolder.getContext().getAuthentication()).getPrincipal();

        OrderResponse response = orderService.create(dto, user);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping("/my")
    @PreAuthorize("hasAuthority('BUYER')")
    @ResponseBody
    public ResponseEntity<java.util.List<OrderResponse>> myOrders() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        User principal = (auth != null && auth.getPrincipal() instanceof User) ? (User) auth.getPrincipal() : null;
        java.util.List<OrderResponse> dto = orderService.getOrdersForUserResponses(principal);
        return new ResponseEntity<>(dto, HttpStatus.OK);
    }
}
