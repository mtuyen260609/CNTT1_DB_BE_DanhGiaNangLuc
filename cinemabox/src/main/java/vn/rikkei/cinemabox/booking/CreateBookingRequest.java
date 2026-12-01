package vn.rikkei.cinemabox.booking;

import jakarta.validation.constraints.*;

public record CreateBookingRequest(@NotNull Long customerId, @NotNull Long showtimeId,
                                   @NotNull @Min(1) @Max(8) Integer quantity) {
}
