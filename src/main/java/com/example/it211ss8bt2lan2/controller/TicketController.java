package com.example.it211ss8bt2lan2.controller;

import com.example.it211ss8bt2lan2.dto.BookingRequest;
import com.example.it211ss8bt2lan2.entity.Ticket;
import com.example.it211ss8bt2lan2.service.TicketService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tickets")
public class TicketController {

    @Autowired
    private TicketService ticketService;

    @PostMapping("/book")
    public ResponseEntity<?> bookTicket(@RequestBody BookingRequest request) {
        if (request.getPassengerName() == null || request.getPassengerName().trim().isEmpty()) {
            return ResponseEntity.badRequest().body("Passenger name is required.");
        }
        Ticket ticket = ticketService.bookTicket(request.getFlightNumber(), request.getPassengerName());
        return ResponseEntity.ok(ticket);
    }

    @PostMapping("/cancel/{ticketId}")
    public ResponseEntity<?> cancelTicket(@PathVariable Long ticketId) {
        Ticket ticket = ticketService.cancelTicket(ticketId);
        return ResponseEntity.ok(ticket);
    }
}
