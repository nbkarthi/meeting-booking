package com.kata.booking.config;

import com.kata.booking.dto.BookingRequest;
import com.kata.booking.dto.ModifyOccurrenceRequest;
import com.kata.booking.dto.RecurringBookingRequest;
import com.kata.booking.entity.Room;
import com.kata.booking.repository.RecurringBookingRepository;
import com.kata.booking.repository.RoomRepository;
import com.kata.booking.service.BookingService;
import com.kata.booking.service.ConflictException;
import com.kata.booking.service.RecurringBookingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.nio.file.Files;
import java.nio.file.Path;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataLoader implements CommandLineRunner {

    private final RoomRepository roomRepository;
    private final BookingService bookingService;
    private final RecurringBookingService recurringBookingService;
    private final RecurringBookingRepository recurringBookingRepository;

    @Override
    public void run(String... args) throws Exception {
        if (roomRepository.count() > 0) {
            log.info("Data already loaded, skipping CSV import");
            return;
        }

        loadRooms("data/phase4/rooms.csv");
        loadBookings("data/phase4/bookings.csv", "seed bookings");
        loadRecurringBookings("data/phase4/recurring_bookings.csv");
        loadModifications("data/phase4/modifications.csv");
    }

    private void loadRooms(String filePath) throws Exception {
        Path path = Path.of(filePath);
        try (BufferedReader reader = Files.newBufferedReader(path)) {
            reader.readLine(); // skip header
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                String[] parts = line.split(",", 3);
                String name = parts[0].trim();
                Integer capacity = parts.length > 1 && !parts[1].trim().isEmpty()
                        ? Integer.parseInt(parts[1].trim()) : null;
                String equipment = parts.length > 2 ? parts[2].trim() : "";

                if (!roomRepository.existsByName(name)) {
                    roomRepository.save(new Room(name, capacity, equipment));
                    log.info("Loaded room: {} (capacity={}, equipment={})", name, capacity, equipment);
                }
            }
        }
    }

    private void loadBookings(String filePath, String label) throws Exception {
        Path path = Path.of(filePath);
        if (!Files.exists(path)) {
            log.warn("File not found: {}", filePath);
            return;
        }

        try (BufferedReader reader = Files.newBufferedReader(path)) {
            reader.readLine(); // skip header
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                String[] parts = line.split(",", 4);
                if (parts.length < 4) continue;

                BookingRequest request = new BookingRequest();
                request.setRoom(parts[0].trim());
                request.setStart(parts[1].trim());
                request.setEnd(parts[2].trim());
                request.setTitle(parts[3].trim());

                try {
                    bookingService.createBooking(request);
                    log.info("[{}] Booked '{}' in {}", label, request.getTitle(), request.getRoom());
                } catch (ConflictException e) {
                    log.warn("[{}] CONFLICT: '{}': {}", label, request.getTitle(), e.getMessage());
                } catch (IllegalArgumentException e) {
                    log.warn("[{}] REJECTED: '{}': {}", label, request.getTitle(), e.getMessage());
                }
            }
        }
    }

    private void loadRecurringBookings(String filePath) throws Exception {
        Path path = Path.of(filePath);
        if (!Files.exists(path)) {
            log.warn("File not found: {}", filePath);
            return;
        }

        try (BufferedReader reader = Files.newBufferedReader(path)) {
            reader.readLine(); // skip header: room,start_time,end_time,day_of_week,start_date,weeks,title
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                String[] parts = line.split(",", 7);
                if (parts.length < 7) continue;

                RecurringBookingRequest request = new RecurringBookingRequest();
                request.setRoom(parts[0].trim());
                request.setStartTime(parts[1].trim());
                request.setEndTime(parts[2].trim());
                request.setDayOfWeek(parts[3].trim());
                request.setStartDate(parts[4].trim());
                request.setWeeks(Integer.parseInt(parts[5].trim()));
                request.setTitle(parts[6].trim());

                try {
                    var response = recurringBookingService.createRecurringBooking(request);
                    log.info("[recurring] Created '{}' ({} occurrences)",
                            request.getTitle(), response.getOccurrences().size());
                } catch (Exception e) {
                    log.warn("[recurring] FAILED '{}': {}", request.getTitle(), e.getMessage());
                }
            }
        }
    }

    private void loadModifications(String filePath) throws Exception {
        Path path = Path.of(filePath);
        if (!Files.exists(path)) {
            log.warn("File not found: {}", filePath);
            return;
        }

        try (BufferedReader reader = Files.newBufferedReader(path)) {
            reader.readLine(); // skip header: recurring_title,action,occurrence_date,new_start,new_end,new_room,reason
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                String[] parts = line.split(",", 7);
                if (parts.length < 7) continue;

                String title = parts[0].trim();
                String action = parts[1].trim();
                String occurrenceDate = parts[2].trim();
                String newStart = parts[3].trim();
                String newEnd = parts[4].trim();
                String newRoom = parts[5].trim();
                String reason = parts[6].trim();

                var rb = recurringBookingRepository.findByTitle(title);
                if (rb.isEmpty()) {
                    log.warn("[modification] Recurring booking not found: '{}'", title);
                    continue;
                }

                ModifyOccurrenceRequest request = new ModifyOccurrenceRequest();
                request.setAction(action);
                request.setOccurrenceDate(occurrenceDate);
                if (!newStart.isEmpty()) request.setNewStart(newStart);
                if (!newEnd.isEmpty()) request.setNewEnd(newEnd);
                if (!newRoom.isEmpty()) request.setNewRoom(newRoom);
                request.setReason(reason);

                try {
                    recurringBookingService.modifyOccurrence(rb.get().getId(), request);
                    log.info("[modification] {} '{}' on {}", action, title, occurrenceDate);
                } catch (Exception e) {
                    log.warn("[modification] FAILED {} '{}' on {}: {}", action, title, occurrenceDate, e.getMessage());
                }
            }
        }
    }
}
