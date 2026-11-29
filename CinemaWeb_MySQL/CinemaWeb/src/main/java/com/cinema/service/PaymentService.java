package com.cinema.service;

import com.cinema.exception.BusinessException;
import com.cinema.exception.InvalidBookingException;
import com.cinema.exception.NotFoundException;
import com.cinema.exception.PaymentException;
import com.cinema.model.Payment;
import com.cinema.model.PaymentStatus;
import com.cinema.model.Ticket;
import com.cinema.repository.PaymentRepository;
import com.cinema.repository.TicketRepository;
import com.cinema.service.payment.PaymentMethod;
import com.cinema.utils.IdGenerator;
import java.time.LocalDateTime;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Nghiệp vụ thanh toán.
 * Thiết kế khi thanh toán thất bại: vé vẫn "Chưa thanh toán" và GHẾ ĐƯỢC GIỮ,
 * khách có thể thanh toán lại hoặc hủy vé (BookingService.cancelTicket) để nhả ghế.
 * Lần thanh toán thất bại vẫn được ghi lại (noRollbackFor PaymentException).
 */
@Service
public class PaymentService {
    private final TicketRepository ticketRepository;
    private final PaymentRepository paymentRepository;

    public PaymentService(TicketRepository ticketRepository, PaymentRepository paymentRepository) {
        this.ticketRepository = ticketRepository;
        this.paymentRepository = paymentRepository;
    }

    @Transactional(rollbackFor = BusinessException.class, noRollbackFor = PaymentException.class)
    public Payment pay(String ticketId, PaymentMethod method) throws BusinessException {
        Ticket ticket = ticketRepository.findById(ticketId == null ? "" : ticketId.trim()).orElse(null);
        if (ticket == null) {
            throw new NotFoundException("Không thể thanh toán: vé '" + ticketId + "' không tồn tại");
        }
        if (ticket.getPaymentStatus() == PaymentStatus.PAID) {
            throw new InvalidBookingException("Vé " + ticketId + " đã được thanh toán trước đó");
        }
        double amount = ticket.getFinalPrice();
        try {
            method.pay(amount);
        } catch (PaymentException e) {
            record(ticket.getId(), method, amount, false);   // ghi nhận lần thanh toán thất bại
            throw e;                                          // vé giữ nguyên "Chưa thanh toán"
        }
        ticket.setPaymentStatus(PaymentStatus.PAID);
        return record(ticket.getId(), method, amount, true);
    }

    private Payment record(String ticketId, PaymentMethod method, double amount, boolean success) {
        String id = IdGenerator.next("PAY", paymentRepository.findAllIds(), 4);
        return paymentRepository.save(new Payment(id, ticketId, method.getName(), amount, LocalDateTime.now(), success));
    }
}
