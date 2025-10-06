package com.skillhub.skillhub.service;

import com.skillhub.skillhub.enums.ServiceStatus;
import com.skillhub.skillhub.service.dto.ServiceRequestDTO;
import com.skillhub.skillhub.service.dto.ServiceResponseDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ServiceOfServiceImpl implements ServiceOfService {

    private final ServiceRepository serviceRepository;

    @Override
    public ServiceResponseDTO createService(ServiceRequestDTO request) {
        ServiceEntity serviceEntity = new ServiceEntity();
        serviceEntity.setName(request.getName());
        serviceEntity.setDescription(request.getDescription());
        serviceEntity.setPrice(request.getPrice());
        serviceEntity.setDuration(request.getDuration());
        serviceEntity.setStatus(ServiceStatus.AVAILABLE);

        ServiceEntity saved = serviceRepository.save(serviceEntity);
        return mapToResponse(saved);
    }


    @Override
    public List<ServiceResponseDTO> getAllService() {
        return serviceRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }


    @Override
    public ServiceResponseDTO getServiceById(Long id) {
        ServiceEntity service = serviceRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Service not found with id: " + id));
        return mapToResponse(service);
    }


    @Override
    public ServiceResponseDTO updateService(ServiceRequestDTO request, Long id) {
        ServiceEntity service = serviceRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Service not found with id: " + id));

        service.setName(request.getName());
        service.setDescription(request.getDescription());
        service.setPrice(request.getPrice());
        service.setDuration(request.getDuration());
        service.setStatus(request.getStatus());

        ServiceEntity updated = serviceRepository.save(service);
        return mapToResponse(updated);
    }

    @Override
    public void deleteService(Long id) {
        if (!serviceRepository.existsById(id)) {
            throw new RuntimeException("Service not found with id: " + id);
        }
        serviceRepository.deleteById(id);
    }

    private ServiceResponseDTO mapToResponse(ServiceEntity serviceEntity) {
        ServiceResponseDTO dto = new ServiceResponseDTO();
        dto.setId(serviceEntity.getId());
        dto.setName(serviceEntity.getName());
        dto.setDescription(serviceEntity.getDescription());
        dto.setPrice(serviceEntity.getPrice());
        dto.setDuration(serviceEntity.getDuration());
        dto.setStatus(serviceEntity.getStatus());
        return dto;
    }
}