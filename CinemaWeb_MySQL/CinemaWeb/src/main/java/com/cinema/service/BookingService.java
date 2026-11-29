package com.cinema.service;

import com.cinema.exception.BusinessException;
import com.cinema.exception.InvalidBookingException;
import com.cinema.exception.InvalidPriceException;
import com.cinema.exception.NotFoundException;
import com.cinema.model.Booking;
import com.cinema.model.Customer;
import com.cinema.model.Movie;
import com.cinema.model.PaymentStatus;
import com.cinema.model.Seat;
import com.cinema.model.Showtime;
import com.cinema.model.Ticket;
import com.cinema.repository.TicketRepository;
import com.cinema.service.pricing.PricePolicyFactory;
import com.cinema.service.pricing.TicketPricePolicy;
import com.cinema.utils.IdGenerator;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Nghiệp vụ đặt vé, tính giá và hủy vé.
 * Mỗi phương thức là một transaction: nếu ném BusinessException thì toàn bộ thay đổi được hoàn tác
 * (đặt nhiều ghế là "được tất cả hoặc không được ghế nào").
 */
@Service
@Transactional(rollbackFor = BusinessException.class)
public class BookingService {
    private final TicketRepository ticketRepository;
    private final CustomerService customerService;
    private final ShowtimeService showtimeService;

    public BookingService(TicketRepository ticketRepository, CustomerService customerService,
                          ShowtimeService showtimeService) {
        this.ticketRepository = ticketRepository;
        this.customerService = customerService;
        this.showtimeService = showtimeService;
    }

    /** Đặt một ghế. */
    public Ticket bookTicket(String customerId, String showtimeId, String seatNumber) throws BusinessException {
        return bookTickets(customerId, showtimeId, Collections.singletonList(seatNumber)).getTickets().get(0);
    }

    /** Đặt nhiều ghế trong một lần. */
    public Booking bookTickets(String customerId, String showtimeId, List<String> seatNumbers) throws BusinessException {
        if (seatNumbers == null || seatNumbers.isEmpty()) {
            throw new InvalidBookingException("Chưa chọn ghế nào");
        }
        List<Ticket> created = new ArrayList<>();
        for (String seat : seatNumbers) {
            created.add(createTicket(customerId, showtimeId, seat));
        }
        return new Booking(created.get(0).getCustomer(), created.get(0).getShowtime(), created);
    }

    /** Kiểm tra các điều kiện, tính giá, sinh mã vé và cập nhật ghế. */
    private Ticket createTicket(String customerId, String showtimeId, String seatNumber) throws BusinessException {
        Customer customer = customerService.findById(customerId);              // KH tồn tại?
        Showtime showtime = showtimeService.findById(showtimeId);              // Suất chiếu tồn tại?
        Movie movie = showtime.getMovie();
        if (!movie.isShowing()) {                                              // Phim đang chiếu?
            throw new InvalidBookingException("Phim '" + movie.getTitle() + "' đã ngừng chiếu, không thể đặt vé");
        }
        if (!showtime.hasAvailableSeat()) {
            throw new InvalidBookingException("Suất chiếu " + showtime.getId() + " đã hết chỗ");
        }
        Seat seat = showtime.findSeat(seatNumber);                             // Ghế tồn tại?
        if (seat == null) {
            throw new NotFoundException("Ghế '" + seatNumber + "' không tồn tại trong " + showtime.getRoom().getName());
        }
        if (!seat.isAvailable()) {                                             // Ghế còn trống?
            throw new InvalidBookingException("Ghế " + seat.getNumber() + " đã có người đặt");
        }

        double price = calculatePrice(customer, showtime, seat);
        String id = IdGenerator.next("VE", ticketRepository.findAllIds(), 4);
        seat.book();                                                           // Cập nhật ghế -> Đã đặt
        return ticketRepository.save(new Ticket(id, customer, movie, showtime, seat, price, PaymentStatus.UNPAID));
    }

    /** Giá cuối = (giá cơ bản + phụ phí loại ghế) x (1 - tỉ lệ giảm theo loại khách). */
    public double calculatePrice(Customer customer, Showtime showtime, Seat seat) throws InvalidPriceException {
        if (showtime.getBasePrice() <= 0) {
            throw new InvalidPriceException("Giá vé cơ bản của suất " + showtime.getId() + " phải lớn hơn 0");
        }
        TicketPricePolicy policy = PricePolicyFactory.getPolicy(customer.getType());
        double price = policy.apply(showtime.getBasePrice() + seat.getType().getSurcharge());
        if (price <= 0) {
            throw new InvalidPriceException("Giá vé sau khi tính phải lớn hơn 0");
        }
        return price;
    }

    public Ticket findTicket(String ticketId) throws NotFoundException {
        return ticketRepository.findById(ticketId == null ? "" : ticketId.trim())
                .orElseThrow(() -> new NotFoundException("Vé '" + ticketId + "' không tồn tại"));
    }

    public List<Ticket> findAllTickets() { return ticketRepository.findAllByOrderByIdDesc(); }

    public List<Ticket> findTicketsByCustomer(String customerId) {
        return ticketRepository.findByCustomerIdOrderByIdDesc(customerId);
    }

    /** Hủy vé chưa thanh toán: trả ghế về trạng thái còn trống. */
    public void cancelTicket(String ticketId) throws BusinessException {
        Ticket t = findTicket(ticketId);
        if (t.getPaymentStatus() == PaymentStatus.PAID) {
            throw new InvalidBookingException("Vé " + ticketId + " đã thanh toán nên không thể hủy");
        }
        t.getSeat().release();
        ticketRepository.delete(t);
    }
}
