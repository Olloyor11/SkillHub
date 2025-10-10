package com.skillhub.skillhub.service;

import com.skillhub.skillhub.enums.ServiceStatus;
import com.skillhub.skillhub.exceptions.NotFoundException;
import com.skillhub.skillhub.service.dto.ServiceRequestDTO;
import com.skillhub.skillhub.service.dto.ServiceResponseDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ServiceOfServiceImpl implements ServiceOfService {

    private final ServiceRepository serviceRepository;

    @Override
    @Transactional
    public ServiceResponseDTO createService(ServiceRequestDTO request) {
        ServiceEntity serviceEntity = new ServiceEntity();
        serviceEntity.setName(request.getName());
        serviceEntity.setDescription(request.getDescription());
        serviceEntity.setPrice(request.getPrice());
        serviceEntity.setDuration(request.getDuration());
        serviceEntity.setStatus(request.getStatus() == null ? ServiceStatus.AVAILABLE : request.getStatus());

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
                .orElseThrow(() -> new NotFoundException("service.id", List.of(String.valueOf(id))));
        return mapToResponse(service);
    }

    @Override
    @Transactional
    public ServiceResponseDTO updateService(ServiceRequestDTO request, Long id) {
        ServiceEntity service = serviceRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("service.id", List.of(String.valueOf(id))));

        if (request.getName() != null) service.setName(request.getName());
        if (request.getDescription() != null) service.setDescription(request.getDescription());
        if (request.getPrice() != null) service.setPrice(request.getPrice());
        if (request.getDuration() != null) service.setDuration(request.getDuration());
        if (request.getStatus() != null) service.setStatus(request.getStatus());

        ServiceEntity updated = serviceRepository.save(service);
        return mapToResponse(updated);
    }

    @Override
    @Transactional
    public void deleteService(Long id) {
        if (!serviceRepository.existsById(id)) {
            throw new NotFoundException("service.id", List.of(String.valueOf(id)));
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
