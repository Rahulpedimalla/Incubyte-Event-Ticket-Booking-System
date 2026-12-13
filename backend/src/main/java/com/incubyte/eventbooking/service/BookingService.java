package com.incubyte.eventbooking.service;
import com.incubyte.eventbooking.dto.Responses.BookingView;
import com.incubyte.eventbooking.entity.*;
import com.incubyte.eventbooking.exception.ApiExceptions.*;
import com.incubyte.eventbooking.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
@Service
public class BookingService {
 private final BookingRepository bookings;private final EventRepository events;private final UserRepository users;
 public BookingService(BookingRepository b,EventRepository e,UserRepository u){bookings=b;events=e;users=u;}
 @Transactional public BookingView book(Long eventId,String email,int count){
  if(count<1)throw new BadRequest("Ticket count must be at least 1.");
  Event e=events.findByIdForUpdate(eventId).orElseThrow(()->new Missing("Event not found."));
  if(!e.getEventDateTime().isAfter(LocalDateTime.now()))throw new BadRequest("Past or started events cannot be booked.");
  if(count>e.getSeatsAvailable())throw new BadRequest("Not enough seats available.");
  User u=users.findByEmail(email).orElseThrow(()->new Missing("User not found."));
  e.setSeatsAvailable(e.getSeatsAvailable()-count);
  Booking b=new Booking();b.setUser(u);b.setEvent(e);b.setTickets(count);b.setTotalPrice(e.getTicketPrice().multiply(BigDecimal.valueOf(count)));
  return view(bookings.save(b));
 }
 @Transactional(readOnly=true) public List<BookingView> mine(String email){
  User u=users.findByEmail(email).orElseThrow(()->new Missing("User not found."));
  return bookings.findByUserIdOrderByBookedAtDesc(u.getId()).stream().map(this::view).toList();
 }
 @Transactional public BookingView cancel(Long id,String email){
  User u=users.findByEmail(email).orElseThrow(()->new Missing("User not found."));
  Booking b=bookings.findByIdAndUserId(id,u.getId()).orElseThrow(()->new Missing("Booking not found for this user."));
  if(b.getStatus()==BookingStatus.CANCELLED)throw new BadRequest("Booking is already cancelled.");
  Event e=events.findByIdForUpdate(b.getEvent().getId()).orElseThrow(()->new Missing("Event not found."));
  if(!e.getEventDateTime().isAfter(LocalDateTime.now()))throw new BadRequest("Cannot cancel after event starts.");
  e.setSeatsAvailable(Math.addExact(e.getSeatsAvailable(),b.getTickets()));b.setStatus(BookingStatus.CANCELLED);
  return view(bookings.save(b));
 }
 private BookingView view(Booking b){return new BookingView(b.getId(),b.getEvent().getId(),b.getEvent().getName(),b.getTickets(),b.getTotalPrice(),b.getBookedAt(),b.getStatus().name());}
}
