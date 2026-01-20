package com.example.smarteurosupply.mapper;

import com.example.smarteurosupply.dto.warehouse.CreateWarehouseRequest;
import com.example.smarteurosupply.dto.warehouse.UpdateWarehouseRequest;
import com.example.smarteurosupply.dto.warehouse.WarehouseResponse;
import com.example.smarteurosupply.model.Warehouse;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class WarehouseMapper {
    private final ModelMapper modelMapper;

    public WarehouseResponse toDto(Warehouse warehouse) {
        return modelMapper.map(warehouse, WarehouseResponse.class);
    }

    public Warehouse toWarehouse(CreateWarehouseRequest dto){
        return modelMapper.map(dto, Warehouse.class);
    }

    public Warehouse toWarehouse(UpdateWarehouseRequest dto){
        return modelMapper.map(dto, Warehouse.class);
    }
}