package com.example.smarteurosupply.dto.product;

import com.example.smarteurosupply.dto.company.CompanyResponse;
import com.example.smarteurosupply.dto.user.UserResponse;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderResponse {

    private Long id;
    private List<OrderItemResponse> orderItems;
    private CompanyResponse company;
    private UserResponse user;
    private LocalDateTime date;
    private Double total;
}
