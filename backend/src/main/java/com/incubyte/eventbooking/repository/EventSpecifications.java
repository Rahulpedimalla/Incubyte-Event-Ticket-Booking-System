
package com.incubyte.eventbooking.repository;

import com.incubyte.eventbooking.entity.Event;

import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class EventSpecifications {

    public static Specification<Event> search(
            LocalDateTime now,
            String q,
            LocalDateTime fromDate,
            LocalDateTime toDate,
            BigDecimal minPrice,
            BigDecimal maxPrice) {

        return (root, query, cb) -> {

            var predicates = cb.conjunction();

            predicates.getExpressions().add(
                    cb.greaterThan(root.get("eventDateTime"), now)
            );

            if (q != null && !q.isBlank()) {
                String keyword = "%" + q.toLowerCase() + "%";

                predicates.getExpressions().add(
                        cb.or(
                                cb.like(cb.lower(root.get("name")), keyword),
                                cb.like(cb.lower(root.get("venue")), keyword),
                                cb.like(cb.lower(root.get("category")), keyword)
                        )
                );
            }

            if (fromDate != null) {
                predicates.getExpressions().add(
                        cb.greaterThanOrEqualTo(
                                root.get("eventDateTime"), fromDate)
                );
            }

            if (toDate != null) {
                predicates.getExpressions().add(
                        cb.lessThanOrEqualTo(
                                root.get("eventDateTime"), toDate)
                );
            }

            if (minPrice != null) {
                predicates.getExpressions().add(
                        cb.greaterThanOrEqualTo(
                                root.get("ticketPrice"), minPrice)
                );
            }

            if (maxPrice != null) {
                predicates.getExpressions().add(
                        cb.lessThanOrEqualTo(
                                root.get("ticketPrice"), maxPrice)
                );
            }

            query.orderBy(cb.asc(root.get("eventDateTime")));

            return predicates;
        };
    }
}
