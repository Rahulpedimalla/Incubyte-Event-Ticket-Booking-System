
package com.incubyte.eventbooking.service;

import com.incubyte.eventbooking.dto.Requests.EventInput;
import com.incubyte.eventbooking.dto.Responses.EventView;
import com.incubyte.eventbooking.entity.Event;
import com.incubyte.eventbooking.exception.ApiExceptions.*;
import com.incubyte.eventbooking.repository.EventRepository;
import com.incubyte.eventbooking.repository.EventSpecifications;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class EventService {

    private final EventRepository repo;

    public EventService(EventRepository r) {
        this.repo = r;
    }

    @Transactional
    public EventView create(EventInput r) {

        String code = r.eventCode().trim().toUpperCase();

        if (repo.existsByEventCode(code)) {
            throw new BadRequest("Event code already exists.");
        }

        Event e = new Event();

        e.setEventCode(code);
        apply(e, r);

        return view(repo.save(e));
    }

    @Transactional
    public EventView update(Long id, EventInput r) {

        Event e = repo.findById(id)
                .orElseThrow(() -> new Missing("Event not found."));

        String code = r.eventCode().trim().toUpperCase();

        if (!e.getEventCode().equals(code)
                && repo.existsByEventCode(code)) {
            throw new BadRequest("Event code already exists.");
        }

        e.setEventCode(code);
        apply(e, r);

        return view(repo.save(e));
    }

    @Transactional
    public void delete(Long id) {

        Event e = repo.findById(id)
                .orElseThrow(() -> new Missing("Event not found."));

        repo.delete(e);
    }

    @Transactional
    public EventView addSeats(Long id, int seats) {

        if (seats < 1) {
            throw new BadRequest("Seats must be at least 1.");
        }

        Event e = repo.findByIdForUpdate(id)
                .orElseThrow(() -> new Missing("Event not found."));

        e.setSeatsAvailable(
                Math.addExact(e.getSeatsAvailable(), seats)
        );

        return view(repo.save(e));
    }

    @Transactional(readOnly = true)
    public List<EventView> search(
            String q,
            LocalDateTime from,
            LocalDateTime to,
            BigDecimal min,
            BigDecimal max) {

        if (min != null && max != null
                && min.compareTo(max) > 0) {
            throw new BadRequest(
                    "Minimum price cannot exceed maximum price."
            );
        }

        return repo.findAll(
                EventSpecifications.search(
                        LocalDateTime.now(),
                        q == null || q.isBlank() ? null : q.trim(),
                        from,
                        to,
                        min,
                        max
                )
        ).stream()
         .map(this::view)
         .toList();
    }

    private void apply(Event e, EventInput r) {

        if (r.ticketPrice().signum() <= 0) {
            throw new BadRequest("Ticket price must be positive.");
        }

        e.setName(r.name().trim());
        e.setVenue(r.venue().trim());
        e.setCategory(r.category().trim());
        e.setEventDateTime(r.eventDateTime());
        e.setTicketPrice(r.ticketPrice());
        e.setSeatsAvailable(r.seatsAvailable());
    }

    private EventView view(Event e) {

        return new EventView(
                e.getId(),
                e.getEventCode(),
                e.getName(),
                e.getVenue(),
                e.getCategory(),
                e.getEventDateTime(),
                e.getTicketPrice(),
                e.getSeatsAvailable()
        );
    }
}
