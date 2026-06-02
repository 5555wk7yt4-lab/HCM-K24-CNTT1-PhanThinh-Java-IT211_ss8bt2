package com.example.it211ss8bt2lan2.aspect;

import com.example.it211ss8bt2lan2.entity.ErrorLog;
import com.example.it211ss8bt2lan2.entity.Flight;
import com.example.it211ss8bt2lan2.entity.Ticket;
import com.example.it211ss8bt2lan2.repository.ErrorLogRepository;
import com.example.it211ss8bt2lan2.repository.FlightRepository;
import com.example.it211ss8bt2lan2.repository.TicketRepository;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Aspect
@Component
public class TicketAspect {

    @Autowired
    private ErrorLogRepository errorLogRepository;

    @Autowired
    private TicketRepository ticketRepository;

    @Autowired
    private FlightRepository flightRepository;

    @Around("execution(* com.example.it211ss8bt2lan2.service.TicketService.bookTicket(..))")
    public Object sanitizePassengerName(ProceedingJoinPoint joinPoint) throws Throwable {
        Object[] args = joinPoint.getArgs();
        if (args.length >= 2 && args[1] instanceof String) {
            String passengerName = (String) args[1];
            if (passengerName != null) {
                args[1] = passengerName.trim().toUpperCase();
            }
        }
        return joinPoint.proceed(args);
    }

    @Before("execution(* com.example.it211ss8bt2lan2.service.TicketService.cancelTicket(..)) && args(ticketId)")
    public void checkCancellationTime(Long ticketId) {
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new RuntimeException("Ticket not found: " + ticketId));
        
        Flight flight = flightRepository.findById(ticket.getFlightId())
                .orElseThrow(() -> new RuntimeException("Flight not found for ticket: " + ticketId));

        if (LocalDateTime.now().plusHours(24).isAfter(flight.getDepartureTime())) {
            throw new RuntimeException("Cannot cancel ticket within 24 hours of departure.");
        }
    }

    @AfterThrowing(pointcut = "execution(* com.example.it211ss8bt2lan2.service.TicketService.*(..))", throwing = "ex")
    public void logError(JoinPoint joinPoint, Exception ex) {
        ErrorLog errorLog = ErrorLog.builder()
                .timestamp(LocalDateTime.now())
                .methodName(joinPoint.getSignature().getName())
                .exceptionMessage(ex.getMessage())
                .build();
        errorLogRepository.save(errorLog);
    }
}
