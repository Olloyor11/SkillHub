package com.skillhub.skillhub.booking.dto;

import com.skillhub.skillhub.enums.BookingStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@RequiredArgsConstructor
public class BookingResponseDTO {

    private Long id;
    private LocalDateTime bookingDate;
    private BookingStatus status;
    private Long userId;
    private Long serviceId;


}
