package com.incubyte.eventbooking.entity;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
@Entity @Table(name="bookings")
public class Booking {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="user_id",nullable=false) private User user;
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="event_id",nullable=false) private Event event;
 @Column(nullable=false) private Integer tickets;
 @Column(nullable=false,precision=12,scale=2) private BigDecimal totalPrice;
 @Column(nullable=false,updatable=false) private LocalDateTime bookedAt=LocalDateTime.now();
 @Enumerated(EnumType.STRING) @Column(nullable=false) private BookingStatus status=BookingStatus.CONFIRMED;
 public Long getId(){return id;} public User getUser(){return user;} public void setUser(User v){user=v;}
 public Event getEvent(){return event;} public void setEvent(Event v){event=v;}
 public Integer getTickets(){return tickets;} public void setTickets(Integer v){tickets=v;}
 public BigDecimal getTotalPrice(){return totalPrice;} public void setTotalPrice(BigDecimal v){totalPrice=v;}
 public LocalDateTime getBookedAt(){return bookedAt;} public BookingStatus getStatus(){return status;}
 public void setStatus(BookingStatus v){status=v;}
}
