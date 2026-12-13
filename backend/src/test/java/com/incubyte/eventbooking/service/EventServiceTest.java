package com.incubyte.eventbooking.service;
import com.incubyte.eventbooking.dto.Requests.EventInput;
import com.incubyte.eventbooking.exception.ApiExceptions.BadRequest;
import com.incubyte.eventbooking.repository.EventRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
@ExtendWith(MockitoExtension.class)
class EventServiceTest {
 @Mock EventRepository repo;@InjectMocks EventService service;
 @Test void rejectsDuplicateCode(){when(repo.existsByEventCode("MUSIC-01")).thenReturn(true);var r=new EventInput("music-01","Show","Hall","MUSIC",LocalDateTime.now().plusDays(1),new BigDecimal("100"),20);assertThrows(BadRequest.class,()->service.create(r));verify(repo,never()).save(any());}
}
