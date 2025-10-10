package com.skillhub.skillhub.booking;

import com.skillhub.skillhub.booking.dto.BookingRequestDTO;
import com.skillhub.skillhub.booking.dto.BookingResponseDTO;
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
@RequestMapping("/api/bookings")
@RequiredArgsConstructor
public class BookingController {

    private final BookingService service;

    @GetMapping("/list")
    @Operation(summary = "get list of bookings")
    @PreAuthorize("hasRole('STAFF') or hasRole('MANAGER') or hasRole('SUPER_ADMIN')")
    public ResponseEntity<List<BookingResponseDTO>> getAllBookings() {
        List<BookingResponseDTO> users = service.getAllBookings();
        if (users.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(users);
    }

    @GetMapping("/{id}")
    @Operation(summary = "get a booking by id")
    @PreAuthorize("hasRole('STAFF') or hasRole('MANAGER') or hasRole('SUPER_ADMIN')")
    public ResponseEntity<BookingResponseDTO> getBookingById(@PathVariable Long id) {
        return ResponseEntity.ok(service.getBookingById(id));
    }

    @PostMapping("/create")
    @Operation(summary = "create booking")
    @PreAuthorize("hasRole('MANAGER') or hasRole('SUPER_ADMIN')")
    public ResponseEntity<BookingResponseDTO> createBooking(@Valid @RequestBody BookingRequestDTO request) {
        BookingResponseDTO createdBooking = service.createBooking(request);
        URI location = URI.create("/bookings/" + createdBooking.getId());
        return ResponseEntity
                .created(location)
                .body(createdBooking);
    }

    @PutMapping("/{id}")
    @Operation(summary = "update Booking by Id")
    @PreAuthorize("hasRole('MANAGER') or hasRole('SUPER_ADMIN')")
    public ResponseEntity<Void> updateBooking(@Valid @RequestBody BookingRequestDTO requestDto, @PathVariable Long id){
        service.updateBooking(requestDto, id);
        return ResponseEntity.status(HttpStatus.OK).build();
    }


    @DeleteMapping("/{id}")
    @Operation(summary ="delete Booking")
    @PreAuthorize("hasRole('MANAGER') or hasRole('SUPER_ADMIN')")
    public ResponseEntity<Void> deleteBooking(@PathVariable Long id) {
        service.deleteBooking(id);
        return ResponseEntity.status(HttpStatus.OK).build();
    }

}

