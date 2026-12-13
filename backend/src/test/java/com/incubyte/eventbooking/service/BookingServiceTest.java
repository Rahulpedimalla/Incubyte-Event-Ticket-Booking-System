package com.incubyte.eventbooking.service;
import com.incubyte.eventbooking.entity.*;
import com.incubyte.eventbooking.exception.ApiExceptions.BadRequest;
import com.incubyte.eventbooking.repository.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
@ExtendWith(MockitoExtension.class)
class BookingServiceTest {
 @Mock BookingRepository bookings;@Mock EventRepository events;@Mock UserRepository users;@InjectMocks BookingService service;
 Event event;User user;
 @BeforeEach void setup(){event=new Event();event.setName("Concert");event.setEventDateTime(LocalDateTime.now().plusDays(2));event.setTicketPrice(new BigDecimal("250.00"));event.setSeatsAvailable(5);user=new User();user.setEmail("test@example.com");}
 @Test void rejectsZeroTickets(){assertThrows(BadRequest.class,()->service.book(1L,"test@example.com",0));verifyNoInteractions(events,users,bookings);}
 @Test void rejectsOverbookingWithoutChangingSeats(){when(events.findByIdForUpdate(1L)).thenReturn(Optional.of(event));assertThrows(BadRequest.class,()->service.book(1L,"test@example.com",6));assertEquals(5,event.getSeatsAvailable());verifyNoInteractions(users,bookings);}
 @Test void booksAndCalculatesTotal(){when(events.findByIdForUpdate(1L)).thenReturn(Optional.of(event));when(users.findByEmail("test@example.com")).thenReturn(Optional.of(user));when(bookings.save(any())).thenAnswer(i->i.getArgument(0));var result=service.book(1L,"test@example.com",2);assertEquals(3,event.getSeatsAvailable());assertEquals(new BigDecimal("500.00"),result.totalPrice());assertEquals("CONFIRMED",result.status());}
 @Test void rejectsPastEvent(){event.setEventDateTime(LocalDateTime.now().minusMinutes(1));when(events.findByIdForUpdate(1L)).thenReturn(Optional.of(event));assertThrows(BadRequest.class,()->service.book(1L,"test@example.com",1));assertEquals(5,event.getSeatsAvailable());}
}
