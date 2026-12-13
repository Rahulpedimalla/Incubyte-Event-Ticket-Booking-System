package com.incubyte.eventbooking.controller;
import com.incubyte.eventbooking.dto.Requests.Tickets;
import com.incubyte.eventbooking.dto.Responses.BookingView;
import com.incubyte.eventbooking.service.BookingService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController @RequestMapping("/api")
public class BookingController {
 private final BookingService service;public BookingController(BookingService s){service=s;}
 @PostMapping("/events/{id}/book") @ResponseStatus(HttpStatus.CREATED)
 public BookingView book(@PathVariable Long id,@Valid @RequestBody Tickets r,Authentication a){return service.book(id,a.getName(),r.tickets());}
 @GetMapping("/bookings/me") public List<BookingView> mine(Authentication a){return service.mine(a.getName());}
 @PostMapping("/bookings/{id}/cancel") public BookingView cancel(@PathVariable Long id,Authentication a){return service.cancel(id,a.getName());}
}
