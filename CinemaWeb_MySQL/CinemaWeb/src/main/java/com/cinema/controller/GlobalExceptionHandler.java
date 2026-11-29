package com.cinema.controller;

import org.springframework.dao.ConcurrencyFailureException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

/** Xử lý các lỗi ở tầng CSDL, ví dụ hai người cùng đặt một ghế một lúc. */
@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler({ConcurrencyFailureException.class, DataIntegrityViolationException.class})
    public String handleConflict(Exception e, Model model) {
        model.addAttribute("message",
                "Ghế vừa được người khác đặt trước bạn (hoặc dữ liệu vừa thay đổi). Vui lòng quay lại và chọn ghế khác.");
        return "error";
    }
}
