package vn.rikkei.cinemabox;

import static org.junit.jupiter.api.Assertions.*;
import java.util.ArrayList;
import java.util.concurrent.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import vn.rikkei.cinemabox.booking.*;
import vn.rikkei.cinemabox.common.BusinessException;
import vn.rikkei.cinemabox.payment.PaymentFailedException;

@SpringBootTest
class BookingServiceTest {
    @Autowired BookingService service;
    @Autowired JdbcTemplate jdbc;

    private long showtime(long price, int seats) {
        var keys = new org.springframework.jdbc.support.GeneratedKeyHolder();
        jdbc.update(connection -> {
            var statement = connection.prepareStatement(
                    "INSERT INTO showtimes (movie_id, room_id, start_time, price, available_seats) "
                    + "VALUES (1, 1, CURRENT_TIMESTAMP, ?, ?)", java.sql.Statement.RETURN_GENERATED_KEYS);
            statement.setLong(1, price);
            statement.setInt(2, seats);
            return statement;
        }, keys);
        return keys.getKey().longValue();
    }

    private int seats(long id) {
        return jdbc.queryForObject("SELECT available_seats FROM showtimes WHERE id = ?", Integer.class, id);
    }

    @Test
    void paymentFailureRollsBack() {
        long id = showtime(250000, 8);
        long count = jdbc.queryForObject("SELECT COUNT(*) FROM bookings", Long.class);
        assertThrows(PaymentFailedException.class,
                () -> service.create(new CreateBookingRequest(2L, id, 8)));
        assertEquals(8, seats(id));
        assertEquals(count, jdbc.queryForObject("SELECT COUNT(*) FROM bookings", Long.class));
    }

    @Test
    void goldDiscountAndCancel() {
        long id = showtime(100001, 3);
        BookingResponse booking = service.create(new CreateBookingRequest(1L, id, 2));
        assertEquals(170001L, booking.totalAmount());
        assertNotNull(booking.paymentRef());
        assertEquals(1, seats(id));
        assertEquals("CANCELLED", service.cancel(booking.id()).status());
        assertEquals(3, seats(id));
        assertThrows(BusinessException.class, () -> service.cancel(booking.id()));
    }

    @Test
    void concurrentBookingsDoNotOversell() throws Exception {
        long id = showtime(100000, 5);
        var pool = Executors.newFixedThreadPool(10);
        var start = new CountDownLatch(1);
        var results = new ArrayList<Future<Boolean>>();
        try {
            for (int i = 0; i < 10; i++) {
                results.add(pool.submit(() -> {
                    start.await();
                    try {
                        service.create(new CreateBookingRequest(2L, id, 1));
                        return true;
                    } catch (BusinessException ex) {
                        assertEquals("NOT_ENOUGH_SEATS", ex.getError());
                        return false;
                    }
                }));
            }
            start.countDown();
            int success = 0;
            for (var result : results) if (result.get(20, TimeUnit.SECONDS)) success++;
            assertEquals(5, success);
            assertEquals(0, seats(id));
        } finally {
            pool.shutdownNow();
        }
    }
}
