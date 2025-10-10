package com.skillhub.skillhub.booking;

import com.skillhub.skillhub.booking.dto.BookingRequestDTO;
import com.skillhub.skillhub.booking.dto.BookingResponseDTO;
import com.skillhub.skillhub.exceptions.NotFoundException;
import com.skillhub.skillhub.service.ServiceEntity;
import com.skillhub.skillhub.service.ServiceRepository;
import com.skillhub.skillhub.user.UserEntity;
import com.skillhub.skillhub.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BookingServiceImpl implements BookingService {

    private final BookingRepository bookingRepository;
    private final ServiceRepository serviceRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional
    public BookingResponseDTO createBooking(BookingRequestDTO request) {
        // prefer authenticated user
        UserEntity user = resolveCurrentUserOrFallback(request.getUserId());

        ServiceEntity service = serviceRepository.findById(request.getServiceId())
                .orElseThrow(() -> new NotFoundException("service.id", List.of(String.valueOf(request.getServiceId()))));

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
                .orElseThrow(() -> new NotFoundException("booking.id", List.of(String.valueOf(id))));
        return BookingMapper.toDTO(booking);
    }

    @Override
    @Transactional
    public void updateBooking(BookingRequestDTO requestDto, Long id) {
        BookingEntity booking = bookingRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("booking.id", List.of(String.valueOf(id))));

        // Only allow updating allowed fields — date and service
        if (requestDto.getBookingDate() != null) {
            booking.setBookingDate(requestDto.getBookingDate());
        }

        if (requestDto.getServiceId() != null && !requestDto.getServiceId().equals(booking.getService().getId())) {
            ServiceEntity service = serviceRepository.findById(requestDto.getServiceId())
                    .orElseThrow(() -> new NotFoundException("service.id", List.of(String.valueOf(requestDto.getServiceId()))));
            booking.setService(service);
        }

        bookingRepository.save(booking);
    }

    @Override
    @Transactional
    public void deleteBooking(Long id) {
        if (!bookingRepository.existsById(id)) {
            throw new NotFoundException("booking.id", List.of(String.valueOf(id)));
        }
        bookingRepository.deleteById(id);
    }

    /**
     * Resolve current authenticated user by SecurityContextHolder.
     * If no authenticated user or user missing, fallback to provided userId (if present).
     */
    private UserEntity resolveCurrentUserOrFallback(Long fallbackUserId) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getPrincipal())) {
            // auth.getName() should be email (we configured email-based login)
            String email = auth.getName();
            return userRepository.findByEmail(email)
                    .orElseThrow(() -> new NotFoundException("user.email", List.of(email)));
        }

        if (fallbackUserId != null) {
            return userRepository.findById(fallbackUserId)
                    .orElseThrow(() -> new NotFoundException("user.id", List.of(String.valueOf(fallbackUserId))));
        }

        throw new IllegalStateException("No authenticated user and no userId provided");
    }
}
