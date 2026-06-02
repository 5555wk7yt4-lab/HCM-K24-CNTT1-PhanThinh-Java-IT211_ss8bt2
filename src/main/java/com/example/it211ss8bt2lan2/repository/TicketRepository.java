package com.example.it211ss8bt2lan2.repository;

import com.example.it211ss8bt2lan2.entity.Ticket;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TicketRepository extends JpaRepository<Ticket, Long> {
}
