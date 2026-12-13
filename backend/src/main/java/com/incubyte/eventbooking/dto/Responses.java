package com.incubyte.eventbooking.dto;
import java.math.BigDecimal;
import java.time.LocalDateTime;
public final class Responses {
 private Responses(){}
 public record Auth(String token,String tokenType,Long userId,String name,String email,String role){}
 public record EventView(Long id,String eventCode,String name,String venue,String category,LocalDateTime eventDateTime,BigDecimal ticketPrice,Integer seatsAvailable){}
 public record BookingView(Long id,Long eventId,String eventName,Integer tickets,BigDecimal totalPrice,LocalDateTime bookedAt,String status){}
}
