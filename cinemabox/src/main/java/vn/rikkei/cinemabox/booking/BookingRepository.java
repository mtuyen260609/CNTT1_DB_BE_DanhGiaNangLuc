package vn.rikkei.cinemabox.booking;

import org.springframework.data.jpa.repository.JpaRepository;

public interface
BookingRepository extends JpaRepository<Booking, Long> {
    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @org.springframework.data.jpa.repository.Query("select e from Booking e where e.id = :id")
    java.util.Optional<Booking> findByIdForUpdate(@org.springframework.data.repository.query.Param("id") Long id);
}
