package com.example.smarteurosupply.config;

import com.example.smarteurosupply.dto.warehouse.SectorResponse;
import com.example.smarteurosupply.model.warehouse.Sector;
import org.modelmapper.ModelMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ModelMapperConfig {
    @Bean
    public ModelMapper getModelMapper() {
        ModelMapper modelMapper = new ModelMapper();
        modelMapper.typeMap(Sector.class, SectorResponse.class)
                .addMappings(mapper -> mapper.map(
                        src -> src.getLastMeasuredTemperature().getValue(),
                        SectorResponse::setLastMeasuredTemperature
                ));
        return modelMapper;
    }
}
