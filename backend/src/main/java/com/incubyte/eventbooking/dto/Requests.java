package com.incubyte.eventbooking.dto;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
public final class Requests {
 private Requests(){}
 public record Register(@NotBlank String name,@NotBlank @Email String email,@NotBlank @Size(min=8,max=100) String password){}
 public record Login(@NotBlank @Email String email,@NotBlank String password){}
 public record EventInput(@NotBlank String eventCode,@NotBlank String name,@NotBlank String venue,@NotBlank String category,
   @NotNull @Future LocalDateTime eventDateTime,@NotNull @DecimalMin("0.01") BigDecimal ticketPrice,@NotNull @Min(0) Integer seatsAvailable){}
 public record Tickets(@NotNull @Min(1) Integer tickets){}
 public record Seats(@NotNull @Min(1) Integer seats){}
}
