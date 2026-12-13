package com.incubyte.eventbooking.controller;
import com.incubyte.eventbooking.dto.Requests.*;
import com.incubyte.eventbooking.dto.Responses.EventView;
import com.incubyte.eventbooking.service.EventService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
@RestController @RequestMapping("/api/events")
public class EventController {
 private final EventService service;public EventController(EventService s){service=s;}
 @GetMapping public List<EventView> list(){return service.search(null,null,null,null,null);}
 @GetMapping("/search") public List<EventView> search(@RequestParam(required=false) String q,
  @RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE_TIME) LocalDateTime fromDate,
  @RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE_TIME) LocalDateTime toDate,
  @RequestParam(required=false) BigDecimal minPrice,@RequestParam(required=false) BigDecimal maxPrice){
  return service.search(q,fromDate,toDate,minPrice,maxPrice);
 }
 @PostMapping @ResponseStatus(HttpStatus.CREATED) @PreAuthorize("hasRole('ADMIN')") public EventView create(@Valid @RequestBody EventInput r){return service.create(r);}
 @PutMapping("/{id}") @PreAuthorize("hasRole('ADMIN')") public EventView update(@PathVariable Long id,@Valid @RequestBody EventInput r){return service.update(id,r);}
 @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) @PreAuthorize("hasRole('ADMIN')") public void delete(@PathVariable Long id){service.delete(id);}
 @PostMapping("/{id}/add-seats") @PreAuthorize("hasRole('ADMIN')") public EventView seats(@PathVariable Long id,@Valid @RequestBody Seats r){return service.addSeats(id,r.seats());}
}
