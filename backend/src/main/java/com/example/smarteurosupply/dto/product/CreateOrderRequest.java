package com.example.smarteurosupply.dto.product;

import com.example.smarteurosupply.dto.company.CompanyResponse;
import com.example.smarteurosupply.dto.user.UserResponse;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CreateOrderRequest {
    @NotNull
    private List<OrderItemDTO> orderItems;
    @NotNull
    private Long companyId;
    @NotNull
    private Long userId;
    @NotNull
    private LocalDateTime date;
}
