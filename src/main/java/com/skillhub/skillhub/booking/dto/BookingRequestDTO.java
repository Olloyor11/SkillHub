package com.skillhub.skillhub.booking.dto;

import com.skillhub.skillhub.enums.BookingStatus;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class BookingRequestDTO {

    @NotNull
    private LocalDateTime bookingDate;

    @NotNull
    private BookingStatus status;

    @NotNull
    private Long userId;

    @NotNull
    private Long serviceId;
}
