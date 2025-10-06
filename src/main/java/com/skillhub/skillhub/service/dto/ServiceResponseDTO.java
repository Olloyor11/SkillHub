package com.skillhub.skillhub.service.dto;

import com.skillhub.skillhub.enums.ServiceStatus;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ServiceResponseDTO {

    private Long id;
    private String name;
    private String description;
    private Double price;
    private String duration;
    private ServiceStatus status;
}
