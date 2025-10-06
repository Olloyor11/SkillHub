package com.skillhub.skillhub.service;

import com.skillhub.skillhub.service.dto.ServiceRequestDTO;
import com.skillhub.skillhub.service.dto.ServiceResponseDTO;

import java.util.List;


public interface ServiceOfService {

    ServiceResponseDTO createService(ServiceRequestDTO request);

    ServiceResponseDTO getServiceById(Long id);

    ServiceResponseDTO updateService(ServiceRequestDTO request, Long id);

    void deleteService(Long id);

    List<ServiceResponseDTO> getAllService();
}
