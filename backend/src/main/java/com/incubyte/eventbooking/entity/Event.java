package com.incubyte.eventbooking.entity;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
@Entity @Table(name="events", uniqueConstraints=@UniqueConstraint(name="uk_event_code",columnNames="event_code"))
public class Event {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(name="event_code",nullable=false,unique=true) private String eventCode;
 @Column(nullable=false) private String name;
 @Column(nullable=false) private String venue;
 @Column(nullable=false) private String category;
 @Column(nullable=false) private LocalDateTime eventDateTime;
 @Column(nullable=false,precision=10,scale=2) private BigDecimal ticketPrice;
 @Column(nullable=false) private Integer seatsAvailable;
 @Version private Long version;
 public Long getId(){return id;} public String getEventCode(){return eventCode;} public void setEventCode(String v){eventCode=v;}
 public String getName(){return name;} public void setName(String v){name=v;}
 public String getVenue(){return venue;} public void setVenue(String v){venue=v;}
 public String getCategory(){return category;} public void setCategory(String v){category=v;}
 public LocalDateTime getEventDateTime(){return eventDateTime;} public void setEventDateTime(LocalDateTime v){eventDateTime=v;}
 public BigDecimal getTicketPrice(){return ticketPrice;} public void setTicketPrice(BigDecimal v){ticketPrice=v;}
 public Integer getSeatsAvailable(){return seatsAvailable;} public void setSeatsAvailable(Integer v){seatsAvailable=v;}
}
