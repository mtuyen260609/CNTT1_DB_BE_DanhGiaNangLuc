package vn.rikkei.cinemabox.booking;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.rikkei.cinemabox.common.*;
import vn.rikkei.cinemabox.customer.*;
import vn.rikkei.cinemabox.showtime.*;
import vn.rikkei.cinemabox.payment.PaymentGateway;

@Service
@Transactional(readOnly = true)
public class  BookingService {
    private final BookingRepository bookings;
    private final CustomerRepository customers;
    private final ShowtimeRepository showtimes;
    private final PaymentGateway payment;

    public BookingService(BookingRepository bookings, CustomerRepository customers,
                          ShowtimeRepository showtimes, PaymentGateway payment) {
        this.bookings = bookings;
        this.customers = customers;
        this.showtimes = showtimes;
        this.payment = payment;
    }

    public BookingDetailResponse getById(Long id) {
        return BookingDetailResponse.from(bookings.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Kh?ng t?m th?y v? id=" + id)));
    }

    @Transactional
    public BookingResponse create(CreateBookingRequest req) {
        Customer customer = customers.findById(req.customerId())
                .orElseThrow(() -> new ResourceNotFoundException("Kh?ng t?m th?y kh?ch h?ng"));
        Showtime showtime = showtimes.findByIdForUpdate(req.showtimeId())
                .orElseThrow(() -> new ResourceNotFoundException("Kh?ng t?m th?y su?t chi?u"));
        if (showtime.getAvailableSeats() < req.quantity()) {
            throw new BusinessException(HttpStatus.CONFLICT, "NOT_ENOUGH_SEATS", "Kh?ng ?? gh? tr?ng");
        }
        long amount = showtime.getPrice() * req.quantity();
        if ("GOLD".equals(customer.getMemberLevel())) {
            amount = amount * 85 / 100;
        }
        showtime.setAvailableSeats(showtime.getAvailableSeats() - req.quantity());
        String paymentRef = payment.charge(customer.getId(), amount);
        Booking booking = new Booking();
        booking.setCustomer(customer);
        booking.setShowtime(showtime);
        booking.setQuantity(req.quantity());
        booking.setTotalAmount(amount);
        booking.setStatus("CONFIRMED");
        booking.setPaymentRef(paymentRef);
        return BookingResponse.from(bookings.saveAndFlush(booking));
    }

    @Transactional
    public BookingResponse cancel(Long id) {
        Booking booking = bookings.findByIdForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException("Kh?ng t?m th?y v? id=" + id));
        if (!"CONFIRMED".equals(booking.getStatus())) {
            throw new BusinessException(HttpStatus.CONFLICT, "INVALID_STATE", "V? kh?ng c?n ? tr?ng th?i CONFIRMED");
        }
        Showtime showtime = showtimes.findByIdForUpdate(booking.getShowtime().getId()).orElseThrow();
        showtime.setAvailableSeats(showtime.getAvailableSeats() + booking.getQuantity());
        booking.setStatus("CANCELLED");
        return BookingResponse.from(booking);
    }
}
