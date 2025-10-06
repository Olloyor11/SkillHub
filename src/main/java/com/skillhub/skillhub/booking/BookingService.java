package com.skillhub.skillhub.booking;


import com.skillhub.skillhub.booking.dto.BookingRequestDTO;
import com.skillhub.skillhub.booking.dto.BookingResponseDTO;

import java.util.List;

public interface BookingService {


    BookingResponseDTO createBooking(BookingRequestDTO request);

    List<BookingResponseDTO> getAllBookings();


    BookingResponseDTO getBookingById(Long id);

    void deleteBooking(Long id);

    void updateBooking(BookingRequestDTO requestDto, Long id);
    }



