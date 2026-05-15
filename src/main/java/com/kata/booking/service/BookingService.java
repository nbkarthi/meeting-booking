package com.kata.booking.service;

import com.kata.booking.dto.*;
import com.kata.booking.entity.Booking;
import com.kata.booking.entity.Room;
import com.kata.booking.repository.BookingRepository;
import com.kata.booking.repository.RoomRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;;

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

    @Transactional(readOnly = true)
    public List<BookingResponse> getBookingsInRange(String from, String to) {
        return bookingRepository.findByDateRange(from, to)
                .stream()
                .map(BookingResponse::new)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<BookingResponse> getBookingsForRoomOnDate(String roomName, String date) {
        Room room = roomRepository.findByName(roomName)
                .orElseThrow(() -> new IllegalArgumentException("Room not found: " + roomName));
        String dayStart = date + " 00:00";
        String dayEnd = date + " 23:59";
        return bookingRepository.findByRoomAndDate(room.getId(), dayStart, dayEnd)
                .stream()
                .map(BookingResponse::new)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> getAvailableRooms(String start, String end, int minCapacity, List<String> requiredEquipment) {
        List<String> required = requiredEquipment != null ? requiredEquipment : Collections.emptyList();

        List<Room> candidates = roomRepository
                .findByCapacityGreaterThanEqualOrderByCapacityAsc(minCapacity);

        candidates = candidates.stream()
                .filter(r -> r.getEquipmentList().containsAll(required))
                .toList();

        List<Map<String, Object>> result = new ArrayList<>();
        for (Room room : candidates) {
            long conflicts = bookingRepository.countConflicts(room.getId(), start, end);
            Map<String, Object> entry = new LinkedHashMap<>();
            entry.put("id", room.getId());
            entry.put("name", room.getName());
            entry.put("capacity", room.getCapacity());
            entry.put("equipment", room.getEquipmentList());
            entry.put("available", conflicts == 0);
            result.add(entry);
        }
        return result;
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> previewRecurringSlots(String roomName, String startTime, String endTime,
                                                            String startDate, String dayOfWeek, int weeks) {
        Room room = roomRepository.findByName(roomName)
                .orElseThrow(() -> new IllegalArgumentException("Room not found: " + roomName));

        java.time.LocalDate date = java.time.LocalDate.parse(startDate);
        List<Map<String, Object>> slots = new ArrayList<>();

        for (int i = 0; i < weeks; i++) {
            java.time.LocalDate occDate = date.plusWeeks(i);
            String dateStr = occDate.toString();
            String startDT = dateStr + " " + startTime;
            String endDT = dateStr + " " + endTime;

            long conflicts = bookingRepository.countConflicts(room.getId(), startDT, endDT);

            // Get existing bookings for this day
            List<BookingResponse> dayBookings = bookingRepository
                    .findByRoomAndDate(room.getId(), dateStr + " 00:00", dateStr + " 23:59")
                    .stream().map(BookingResponse::new).toList();

            Map<String, Object> slot = new LinkedHashMap<>();
            slot.put("date", dateStr);
            slot.put("dayOfWeek", occDate.getDayOfWeek().toString());
            slot.put("startTime", startTime);
            slot.put("endTime", endTime);
            slot.put("available", conflicts == 0);
            slot.put("existingBookings", dayBookings);
            slots.add(slot);
        }
        return slots;
    }

    @Transactional
    public BookingResponse cancelBooking(Long id) {
        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Booking not found: " + id));
        if ("cancelled".equals(booking.getStatus())) {
            throw new IllegalArgumentException("Booking is already cancelled");
        }
        booking.setStatus("cancelled");
        bookingRepository.save(booking);
        return new BookingResponse(booking);
    }
}
