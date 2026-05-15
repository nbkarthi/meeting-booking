package com.kata.booking.service;

import com.kata.booking.dto.BookingRequest;
import com.kata.booking.dto.BookingResponse;
import com.kata.booking.dto.SmartBookingRequest;
import com.kata.booking.entity.Booking;
import com.kata.booking.entity.Room;
import com.kata.booking.repository.BookingRepository;
import com.kata.booking.repository.RoomRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BookingService {

    private final BookingRepository bookingRepository;
    private final RoomRepository roomRepository;

    @Transactional(readOnly = true)
    public List<BookingResponse> getBookingsForRoom(String roomName) {
        Room room = roomRepository.findByName(roomName)
                .orElseThrow(() -> new IllegalArgumentException("Room not found: " + roomName));
        return bookingRepository.findByRoomIdOrderByStartTime(room.getId())
                .stream()
                .map(BookingResponse::new)
                .toList();
    }

    @Transactional
    public BookingResponse createBooking(BookingRequest request) {
        Room room = roomRepository.findByName(request.getRoom())
                .orElseThrow(() -> new IllegalArgumentException("Room not found: " + request.getRoom()));

        if (request.getEnd().compareTo(request.getStart()) <= 0) {
            throw new IllegalArgumentException("End time must be after start time");
        }

        long conflicts = bookingRepository.countConflicts(
                room.getId(), request.getStart(), request.getEnd());

        if (conflicts > 0) {
            throw new ConflictException(
                    "Booking conflicts with an existing reservation for room: " + room.getName());
        }

        Booking booking = new Booking(room, request.getTitle(), request.getStart(), request.getEnd());
        bookingRepository.save(booking);
        return new BookingResponse(booking);
    }

    @Transactional
    public BookingResponse smartBook(SmartBookingRequest request) {
        if (request.getEnd().compareTo(request.getStart()) <= 0) {
            throw new IllegalArgumentException("End time must be after start time");
        }

        List<String> required = request.getRequiredEquipment() != null
                ? request.getRequiredEquipment() : Collections.emptyList();

        List<Room> candidates = roomRepository
                .findByCapacityGreaterThanEqualOrderByCapacityAsc(request.getMinCapacity());

        // filter by equipment
        candidates = candidates.stream()
                .filter(r -> r.getEquipmentList().containsAll(required))
                .toList();

        if (candidates.isEmpty()) {
            throw new IllegalArgumentException(
                    "No rooms match the requirements (capacity >= " + request.getMinCapacity()
                    + ", equipment: " + required + ")");
        }

        // pick first available (smallest fitting room)
        for (Room room : candidates) {
            long conflicts = bookingRepository.countConflicts(
                    room.getId(), request.getStart(), request.getEnd());
            if (conflicts == 0) {
                Booking booking = new Booking(room, request.getTitle(),
                        request.getStart(), request.getEnd());
                bookingRepository.save(booking);
                return new BookingResponse(booking);
            }
        }

        throw new ConflictException(
                "All suitable rooms are occupied for the requested time slot");
    }

    @Transactional(readOnly = true)
    public List<BookingResponse> getAllBookings() {
        return bookingRepository.findAll()
                .stream()
                .map(BookingResponse::new)
                .toList();
    }
}
