package com.skillhub.skillhub.service.dto;

import com.skillhub.skillhub.enums.ServiceStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ServiceRequestDTO {

    @NotBlank
    private String name;

    @NotBlank
    private String description;

    @NotNull
    private Double price;

    @NotBlank
    private String duration;

    @NotNull
    private ServiceStatus status;
}
