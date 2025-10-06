package com.skillhub.skillhub.service;

import com.skillhub.skillhub.service.dto.ServiceRequestDTO;
import com.skillhub.skillhub.service.dto.ServiceResponseDTO;

public class ServiceMapper {
    public static ServiceEntity toEntity (ServiceRequestDTO dto){
        if (dto == null) return null;

        ServiceEntity entity = new ServiceEntity();
        entity.setName(dto.getName());
        entity.setDescription(dto.getDescription());
        entity.setPrice(dto.getPrice());
        entity.setDuration(dto.getDuration());
        entity.setStatus(dto.getStatus());

        return entity;
    }

    public static ServiceResponseDTO toDTO (ServiceEntity entity){
        if (entity == null) return null;

        ServiceResponseDTO dto = new ServiceResponseDTO();
        dto.setId(entity.getId());
        dto.setName(entity.getName());
        dto.setDescription(entity.getDescription());
        dto.setPrice(entity.getPrice());
        dto.setDuration(entity.getDuration());
        dto.setStatus(entity.getStatus());

        return dto;
    }
}
