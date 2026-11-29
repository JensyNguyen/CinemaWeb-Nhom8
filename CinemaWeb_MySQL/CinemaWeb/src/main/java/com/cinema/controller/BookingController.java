package com.cinema.controller;

import com.cinema.exception.BusinessException;
import com.cinema.exception.NotFoundException;
import com.cinema.model.Booking;
import com.cinema.model.Payment;
import com.cinema.model.Seat;
import com.cinema.model.SeatType;
import com.cinema.model.Showtime;
import com.cinema.model.Ticket;
import com.cinema.service.BookingService;
import com.cinema.service.CustomerService;
import com.cinema.service.PaymentService;
import com.cinema.service.ShowtimeService;
import com.cinema.service.payment.BankTransferPayment;
import com.cinema.service.payment.CashPayment;
import com.cinema.service.payment.EWalletPayment;
import com.cinema.service.payment.PaymentMethod;
import com.cinema.utils.TextUtils;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Sơ đồ ghế, đặt vé, danh sách vé, thanh toán và hủy vé. */
@Controller
public class BookingController {
    private final ShowtimeService showtimeService;
    private final CustomerService customerService;
    private final BookingService bookingService;
    private final PaymentService paymentService;

    public BookingController(ShowtimeService showtimeService, CustomerService customerService,
                             BookingService bookingService, PaymentService paymentService) {
        this.showtimeService = showtimeService;
        this.customerService = customerService;
        this.bookingService = bookingService;
        this.paymentService = paymentService;
    }

    /** Sơ đồ ghế của một suất chiếu. */
    @GetMapping("/showtimes/{id}")
    public String seatMap(@PathVariable String id, Model model, RedirectAttributes ra) {
        try {
            Showtime st = showtimeService.findById(id);
            Map<String, List<Seat>> rows = new LinkedHashMap<>();
            for (Seat s : st.getSeats()) {
                rows.computeIfAbsent(s.getNumber().substring(0, 1), k -> new ArrayList<>()).add(s);
            }
            model.addAttribute("showtime", st);
            model.addAttribute("rows", rows);
            model.addAttribute("customers", customerService.findAll());
            model.addAttribute("vipSurcharge", SeatType.VIP.getSurcharge());
            model.addAttribute("doubleSurcharge", SeatType.DOUBLE.getSurcharge());
            return "seats";
        } catch (NotFoundException e) {
            ra.addFlashAttribute("error", e.getMessage());
            return "redirect:/";
        }
    }

    /** Đặt vé cho các ghế đã chọn. */
    @PostMapping("/bookings")
    public String book(@RequestParam String customerId, @RequestParam String showtimeId,
                       @RequestParam(required = false) List<String> seats, RedirectAttributes ra) {
        try {
            Booking booking = bookingService.bookTickets(customerId, showtimeId, seats);
            ra.addFlashAttribute("success", "Đặt vé thành công " + booking.getTickets().size() + " ghế. Tổng tiền: "
                    + TextUtils.money(booking.getTotalPrice()) + ". Vui lòng thanh toán để hoàn tất.");
            ra.addAttribute("customerId", customerId);
            return "redirect:/tickets";
        } catch (BusinessException e) {
            ra.addFlashAttribute("error", e.getMessage());
            return "redirect:/showtimes/" + showtimeId;
        }
    }

    /** Danh sách vé (lọc theo khách hàng nếu có chọn). */
    @GetMapping("/tickets")
    public String tickets(@RequestParam(required = false) String customerId, Model model) {
        boolean filtered = customerId != null && !customerId.trim().isEmpty();
        List<Ticket> tickets = filtered ? bookingService.findTicketsByCustomer(customerId.trim())
                : bookingService.findAllTickets();
        model.addAttribute("tickets", tickets);
        model.addAttribute("customers", customerService.findAll());
        model.addAttribute("selectedCustomerId", filtered ? customerId.trim() : "");
        return "tickets";
    }

    @GetMapping("/tickets/{id}/pay")
    public String payForm(@PathVariable String id, Model model, RedirectAttributes ra) {
        try {
            model.addAttribute("ticket", bookingService.findTicket(id));
            return "payment";
        } catch (NotFoundException e) {
            ra.addFlashAttribute("error", e.getMessage());
            return "redirect:/tickets";
        }
    }

    @PostMapping("/tickets/{id}/pay")
    public String pay(@PathVariable String id, @RequestParam String method,
                      @RequestParam(required = false) Double cashGiven,
                      @RequestParam(required = false) String account,
                      @RequestParam(required = false) String walletName,
                      @RequestParam(required = false) Double walletBalance,
                      RedirectAttributes ra) {
        try {
            PaymentMethod paymentMethod = buildMethod(method, cashGiven, account, walletName, walletBalance);
            Payment p = paymentService.pay(id, paymentMethod);
            Ticket ticket = bookingService.findTicket(id);
            ra.addFlashAttribute("success", "Thanh toán thành công vé " + id + " ("
                    + p.getMethodName() + ", " + TextUtils.money(p.getAmount()) + ")");
            ra.addAttribute("customerId", ticket.getCustomer().getId());
            return "redirect:/tickets";
        } catch (BusinessException e) {
            ra.addFlashAttribute("error", e.getMessage()
                    + ". Vé vẫn ở trạng thái chưa thanh toán và ghế vẫn được giữ cho bạn.");
            return "redirect:/tickets/" + id + "/pay";
        }
    }

    @PostMapping("/tickets/{id}/cancel")
    public String cancel(@PathVariable String id, @RequestParam(required = false) String customerId,
                         RedirectAttributes ra) {
        try {
            bookingService.cancelTicket(id);
            ra.addFlashAttribute("success", "Đã hủy vé " + id + ", ghế được trả về trạng thái còn trống.");
        } catch (BusinessException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        if (customerId != null && !customerId.isEmpty()) ra.addAttribute("customerId", customerId);
        return "redirect:/tickets";
    }

    /** Tạo đối tượng PaymentMethod phù hợp với lựa chọn của người dùng (đa hình). */
    private PaymentMethod buildMethod(String method, Double cashGiven, String account,
                                      String walletName, Double walletBalance) throws BusinessException {
        switch (method) {
            case "cash":
                return new CashPayment(cashGiven == null ? 0 : cashGiven);
            case "bank":
                return new BankTransferPayment(account);
            case "ewallet":
                return new EWalletPayment(walletName, walletBalance == null ? 0 : walletBalance);
            default:
                throw new BusinessException("Hình thức thanh toán không hợp lệ");
        }
    }
}
