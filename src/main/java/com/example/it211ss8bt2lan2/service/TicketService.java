package com.example.it211ss8bt2lan2.service;

import com.example.it211ss8bt2lan2.entity.Flight;
import com.example.it211ss8bt2lan2.entity.Ticket;
import com.example.it211ss8bt2lan2.repository.FlightRepository;
import com.example.it211ss8bt2lan2.repository.TicketRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class TicketService {

    @Autowired
    private FlightRepository flightRepository;

    @Autowired
    private TicketRepository ticketRepository;

    @Transactional
    public Ticket bookTicket(String flightNumber, String passengerName) {
        Flight flight = flightRepository.findByFlightNumber(flightNumber)
                .orElseThrow(() -> new RuntimeException("Flight not found: " + flightNumber));

        if (flight.getAvailableSeats() <= 0) {
            throw new RuntimeException("No available seats for flight: " + flightNumber);
        }

        flight.setAvailableSeats(flight.getAvailableSeats() - 1);
        flightRepository.save(flight);

        Ticket ticket = new Ticket();
        ticket.setFlightId(flight.getId());
        ticket.setPassengerName(passengerName);
        ticket.setStatus("BOOKED");
        return ticketRepository.save(ticket);
    }

    @Transactional
    public Ticket cancelTicket(Long ticketId) {
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new RuntimeException("Ticket not found: " + ticketId));

        if ("CANCELED".equals(ticket.getStatus())) {
            throw new RuntimeException("Ticket already canceled: " + ticketId);
        }

        Flight flight = flightRepository.findById(ticket.getFlightId())
                .orElseThrow(() -> new RuntimeException("Flight not found for ticket: " + ticketId));

        // This business rule enforcement will be handled by AOP @Before aspect
        // if (flight.getDepartureTime().minusHours(24).isBefore(LocalDateTime.now())) {
        //     throw new RuntimeException("Cannot cancel ticket within 24 hours of departure.");
        // }

        flight.setAvailableSeats(flight.getAvailableSeats() + 1);
        flightRepository.save(flight);

        ticket.setStatus("CANCELED");
        return ticketRepository.save(ticket);
    }
}
