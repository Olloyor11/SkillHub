package com.skillhub.skillhub.booking;

import com.skillhub.skillhub.booking.dto.BookingRequestDTO;
import com.skillhub.skillhub.booking.dto.BookingResponseDTO;
import com.skillhub.skillhub.service.ServiceEntity;
import com.skillhub.skillhub.service.ServiceRepository;
import com.skillhub.skillhub.user.UserEntity;
import com.skillhub.skillhub.user.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BookingServiceImpl implements BookingService {

    private final BookingRepository bookingRepository;
    private final ServiceRepository serviceRepository;
    private final UserRepository userRepository;

    @Override
    public BookingResponseDTO createBooking(BookingRequestDTO request) {
        UserEntity user = userRepository.findById(request.getUserId()).orElseThrow(() ->
                new EntityNotFoundException("User not found"));
        ServiceEntity service = serviceRepository.findById(request.getServiceId()).orElseThrow(() ->
                new EntityNotFoundException("Service not found"));

        BookingEntity booking = BookingMapper.toEntity(request, user, service);
        BookingEntity saved = bookingRepository.save(booking);

        return BookingMapper.toDTO(saved);
    }

    @Override
    public List<BookingResponseDTO> getAllBookings() {
        return bookingRepository.findAll()
                .stream()
                .map(BookingMapper::toDTO)
                .collect(Collectors.toList());

    }

    @Override
    public BookingResponseDTO getBookingById(Long id) {
        BookingEntity booking = bookingRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Booking not found"));
        return BookingMapper.toDTO(booking);
    }

    @Override
    public void updateBooking(BookingRequestDTO requestDto, Long id) {
        BookingEntity booking = bookingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Booking not found with id: " + id));

        // Update only editable fields (e.g. date/time/service)
        if (requestDto.getBookingDate() != null) {
            booking.setBookingDate(requestDto.getBookingDate());
        }

        if (requestDto.getServiceId() != null) {
            var service = serviceRepository.findById(requestDto.getServiceId())
                    .orElseThrow(() -> new RuntimeException("Service not found with id: " + requestDto.getServiceId()));
            booking.setService(service);
        }

        // Status is not updated here — it’s controlled by admin later
        bookingRepository.save(booking);
    }


    @Override
    public void deleteBooking(Long id) {
        if (!bookingRepository.existsById(id)) {
            throw new EntityNotFoundException("Booking not Found" + id);

        }
        bookingRepository.deleteById(id);

    }


}