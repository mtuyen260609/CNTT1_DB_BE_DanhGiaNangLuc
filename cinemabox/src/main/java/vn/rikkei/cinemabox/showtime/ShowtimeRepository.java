package vn.rikkei.cinemabox.showtime;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ShowtimeRepository extends JpaRepository<Showtime, Long> {
    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @org.springframework.data.jpa.repository.Query("select e from Showtime e where e.id = :id")
    java.util.Optional<Showtime> findByIdForUpdate(@org.springframework.data.repository.query.Param("id") Long id);
}
