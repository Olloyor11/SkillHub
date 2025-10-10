package com.skillhub.skillhub.service;

import com.skillhub.skillhub.service.dto.ServiceRequestDTO;
import com.skillhub.skillhub.service.dto.ServiceResponseDTO;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/services")
public class ServiceController {

    private final ServiceOfService service;


    @GetMapping("/list")
    @Operation(summary = "get list of services")
    @PreAuthorize("hasRole('STAFF') or hasRole('MANAGER') or hasRole('SUPER_ADMIN')")
    public ResponseEntity<List<ServiceResponseDTO>> getAllService() {
        List<ServiceResponseDTO> users = service.getAllService();
        if (users.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(users);
    }

    @GetMapping("/{id}")
    @Operation(summary = "get a service by id")
    @PreAuthorize("hasRole('STAFF') or hasRole('MANAGER') or hasRole('SUPER_ADMIN')")
    public ResponseEntity<ServiceResponseDTO> getServiceById(@PathVariable Long id) {
        return ResponseEntity.ok(service.getServiceById(id));
    }


    @PostMapping("/create")
    @Operation(summary = "create service")
    @PreAuthorize("hasRole('MANAGER') or hasRole('SUPER_ADMIN')")
    public ResponseEntity<ServiceResponseDTO> createService(@Valid @RequestBody ServiceRequestDTO request) {
        ServiceResponseDTO createdService = service.createService(request);
        URI location = URI.create("/services/" + createdService.getId());
        return ResponseEntity
                .created(location)
                .body(createdService);
    }


    @PutMapping("/{id}")
    @Operation(summary = "update Service by Id")
    @PreAuthorize("hasRole('MANAGER') or hasRole('SUPER_ADMIN')")
    public ResponseEntity<Void> updateService(@Valid @RequestBody ServiceRequestDTO requestDto, @PathVariable Long id){
        service.updateService(requestDto, id);
        return ResponseEntity.status(HttpStatus.OK).build();
    }


    @DeleteMapping("/{id}")
    @Operation(summary ="delete Service")
    @PreAuthorize("hasRole('MANAGER') or hasRole('SUPER_ADMIN')")
    public ResponseEntity<Void> deleteService(@PathVariable Long id) {
        service.deleteService(id);
        return ResponseEntity.status(HttpStatus.OK).build();
    }
}



