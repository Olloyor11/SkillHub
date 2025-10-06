package com.skillhub.skillhub.booking;

import com.skillhub.skillhub.booking.dto.BookingRequestDTO;
import com.skillhub.skillhub.booking.dto.BookingResponseDTO;
import com.skillhub.skillhub.user.UserEntity;
import com.skillhub.skillhub.service.ServiceEntity;

public class BookingMapper {

    public static BookingEntity toEntity(BookingRequestDTO dto, UserEntity user, ServiceEntity service) {
        if (dto == null) return null;

        BookingEntity booking = new BookingEntity();
        booking.setBookingDate(dto.getBookingDate());
        booking.setStatus(dto.getStatus());
        booking.setUser(user);
        booking.setService(service);

        return booking;
    }

    public static BookingResponseDTO toDTO(BookingEntity booking) {
        if (booking == null) return null;

        BookingResponseDTO dto = new BookingResponseDTO();
        dto.setId(booking.getId());
        dto.setBookingDate(booking.getBookingDate());
        dto.setStatus(booking.getStatus());
        dto.setUserId(booking.getUser().getId());
        dto.setServiceId(booking.getService().getId());

        return dto;
    }
}
