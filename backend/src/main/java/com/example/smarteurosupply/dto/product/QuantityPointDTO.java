package com.example.smarteurosupply.dto.product;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class QuantityPointDTO {
    private OffsetDateTime time;
    private Integer value;
}

