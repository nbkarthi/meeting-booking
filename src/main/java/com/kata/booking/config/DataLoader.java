package com.kata.booking.config;

import com.kata.booking.dto.BookingRequest;
import com.kata.booking.dto.SmartBookingRequest;
import com.kata.booking.entity.Room;
import com.kata.booking.repository.RoomRepository;
import com.kata.booking.service.BookingService;
import com.kata.booking.service.ConflictException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataLoader implements CommandLineRunner {

    private final RoomRepository roomRepository;
    private final BookingService bookingService;

    @Override
    public void run(String... args) throws Exception {
        if (roomRepository.count() > 0) {
            log.info("Data already loaded, skipping CSV import");
            return;
        }

        loadRooms();
        loadBookings("data/phase2/bookings.csv", "seed bookings");
        loadSmartBookings("data/phase2/booking_requests.csv", "smart booking requests");
    }

    private void loadRooms() throws Exception {
        Path path = Path.of("data/phase2/rooms.csv");
        try (BufferedReader reader = Files.newBufferedReader(path)) {
            String header = reader.readLine(); // skip: name,capacity,equipment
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
            reader.readLine(); // skip header: room,start,end,title
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",", 4);
                if (parts.length < 4) continue;

                BookingRequest request = new BookingRequest();
                request.setRoom(parts[0].trim());
                request.setStart(parts[1].trim());
                request.setEnd(parts[2].trim());
                request.setTitle(parts[3].trim());

                try {
                    bookingService.createBooking(request);
                    log.info("[{}] Booked '{}' in {} ({} - {})",
                            label, request.getTitle(), request.getRoom(),
                            request.getStart(), request.getEnd());
                } catch (ConflictException e) {
                    log.warn("[{}] CONFLICT: '{}' in {} ({} - {}): {}",
                            label, request.getTitle(), request.getRoom(),
                            request.getStart(), request.getEnd(), e.getMessage());
                } catch (IllegalArgumentException e) {
                    log.warn("[{}] REJECTED: '{}': {}", label, request.getTitle(), e.getMessage());
                }
            }
        }
    }

    private void loadSmartBookings(String filePath, String label) throws Exception {
        Path path = Path.of(filePath);
        if (!Files.exists(path)) {
            log.warn("File not found: {}", filePath);
            return;
        }

        try (BufferedReader reader = Files.newBufferedReader(path)) {
            String header = reader.readLine(); // start,end,min_capacity,required_equipment,title
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                String[] parts = line.split(",", 5);
                if (parts.length < 5) continue;

                SmartBookingRequest request = new SmartBookingRequest();
                request.setStart(parts[0].trim());
                request.setEnd(parts[1].trim());
                request.setMinCapacity(Integer.parseInt(parts[2].trim()));

                String eqStr = parts[3].trim();
                List<String> equipment = eqStr.isEmpty()
                        ? Collections.emptyList()
                        : Arrays.asList(eqStr.split(";"));
                request.setRequiredEquipment(equipment);
                request.setTitle(parts[4].trim());

                try {
                    var response = bookingService.smartBook(request);
                    log.info("[{}] '{}' -> assigned to {} ({} - {})",
                            label, request.getTitle(), response.getRoom(),
                            request.getStart(), request.getEnd());
                } catch (ConflictException e) {
                    log.warn("[{}] NO AVAILABILITY: '{}': {}",
                            label, request.getTitle(), e.getMessage());
                } catch (IllegalArgumentException e) {
                    log.warn("[{}] NO MATCH: '{}': {}",
                            label, request.getTitle(), e.getMessage());
                }
            }
        }
    }
}
