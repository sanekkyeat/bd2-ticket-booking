package ro.ugal.ticketbooking.controller;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ro.ugal.ticketbooking.entity.Booking;
import ro.ugal.ticketbooking.repository.BookingRepository;

import java.nio.charset.StandardCharsets;
import java.util.List;

@RestController
@RequestMapping("/api/reports")
public class ReportController {

    private final BookingRepository bookingRepository;

    public ReportController(BookingRepository bookingRepository) {
        this.bookingRepository = bookingRepository;
    }

    @GetMapping(value = "/bookings.csv", produces = "text/csv")
    public ResponseEntity<byte[]> exportBookingsCsv() {
        List<Booking> bookings = bookingRepository.findAll();

        StringBuilder csv = new StringBuilder();
        csv.append('\uFEFF');
        csv.append("Booking ID,User ID,Total Amount (RON),Status,Booking Date\n");

        for (Booking b : bookings) {
            csv.append(b.getId()).append(",")
                    .append(b.getUserId()).append(",")
                    .append(b.getTotalAmount()).append(",")
                    .append(b.getStatus()).append(",")
                    .append(b.getBookingDate() != null ? b.getBookingDate() : "N/A")
                    .append("\n");
        }

        byte[] csvBytes = csv.toString().getBytes(StandardCharsets.UTF_8);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"raport_rezervari.csv\"")
                .contentType(MediaType.parseMediaType("text/csv; charset=UTF-8"))
                .body(csvBytes);
    }
}