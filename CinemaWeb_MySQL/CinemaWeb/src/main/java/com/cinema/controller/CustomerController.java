package com.cinema.controller;

import com.cinema.exception.BusinessException;
import com.cinema.model.CustomerType;
import com.cinema.service.CustomerService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Quản lý khách hàng: xem danh sách và đăng ký mới. */
@Controller
public class CustomerController {
    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @GetMapping("/customers")
    public String list(Model model) {
        model.addAttribute("customers", customerService.findAll());
        model.addAttribute("types", CustomerType.values());
        return "customers";
    }

    @PostMapping("/customers")
    public String register(@RequestParam String fullName, @RequestParam String phone,
                           @RequestParam String email, @RequestParam CustomerType type,
                           RedirectAttributes ra) {
        try {
            var c = customerService.register(fullName, phone, email, type);
            ra.addFlashAttribute("success", "Đăng ký thành công khách hàng " + c.getId() + " - " + c.getFullName());
        } catch (BusinessException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/customers";
    }
}
