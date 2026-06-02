package com.example.it211ss8bt2lan2.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "tickets")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Ticket {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private String passengerName;
    
    @Column(nullable = false)
    private Long flightId;
    
    @Column(nullable = false)
    private String status; // BOOKED, CANCELED
}
