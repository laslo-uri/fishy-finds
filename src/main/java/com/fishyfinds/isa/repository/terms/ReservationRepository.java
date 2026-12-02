package com.fishyfinds.isa.repository.terms;

import com.fishyfinds.isa.model.beans.terms.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.NativeQuery;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    @NativeQuery("SELECT * FROM reservation WHERE reservation_type = 1 AND customer IS NULL")
    List<Reservation> findAllUnreservedActions();

    //checking out reservation status == ACTIVE -> not to show cancelled reservations
    @NativeQuery("SELECT r.* FROM reservation r LEFT OUTER JOIN users u on r.customer = u.id " +
            "LEFT OUTER JOIN offer o on r.offer = o.id WHERE r.end_date<=:dateParam AND u.email = :username AND r.reservation_status = 0")
    List<Reservation> findAllPassedReservationsForCustomer(@Param("username")String username,@Param("dateParam") LocalDateTime dateParam);

    @NativeQuery("SELECT r.*, 1 as clazz_ FROM reservation r LEFT OUTER JOIN users u on r.customer = u.id " +
            "LEFT OUTER JOIN offer o on r.offer = o.id WHERE r.start_date>=:dateParam AND u.email = :username AND r.reservation_status = 0 ")
    List<Reservation> findAllUpcomingReservationsForUser(@Param("username")String username,@Param("dateParam") LocalDateTime dateParam);

    @NativeQuery("SELECT *, 1 as clazz_ FROM reservation r WHERE r.offer = :id AND r.start_date > :dateParam")
    List<Reservation> findAllActionsForOffer(@Param("id")Long id, @Param("dateParam")LocalDateTime dateParam);
}
