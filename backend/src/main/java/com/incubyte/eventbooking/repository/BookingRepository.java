package com.incubyte.eventbooking.repository;
import com.incubyte.eventbooking.entity.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface BookingRepository extends JpaRepository<Booking,Long> {
 List<Booking> findByUserIdOrderByBookedAtDesc(Long userId);
 Optional<Booking> findByIdAndUserId(Long id,Long userId);
}
