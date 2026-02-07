package com.example.smarteurosupply.mapper;

import com.example.smarteurosupply.dto.factory.FactoryStatusResponse;
import com.example.smarteurosupply.model.FactoryStatus;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class FactoryStatusMapper {
    private final ModelMapper modelMapper;

    public FactoryStatusResponse toDto(FactoryStatus status) {
        return modelMapper.map(status, FactoryStatusResponse.class);
    }
}
