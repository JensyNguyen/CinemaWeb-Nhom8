package com.cinema.service;

import com.cinema.exception.BusinessException;
import com.cinema.exception.NotFoundException;
import com.cinema.model.Customer;
import com.cinema.model.CustomerType;
import com.cinema.repository.CustomerRepository;
import com.cinema.utils.IdGenerator;
import com.cinema.utils.Validator;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Nghiệp vụ quản lý khách hàng. */
@Service
@Transactional(rollbackFor = BusinessException.class)
public class CustomerService {
    private final CustomerRepository customerRepository;

    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    public Customer register(String name, String phone, String email, CustomerType type) throws BusinessException {
        Validator.requireNotBlank(name, "Họ tên");
        Validator.requirePhone(phone);
        Validator.requireEmail(email);
        if (type == null) type = CustomerType.NORMAL;
        String id = IdGenerator.next("C", customerRepository.findAllIds(), 3);
        return customerRepository.save(new Customer(id, name.trim(), phone.trim(), email.trim(), type));
    }

    public Customer findById(String id) throws NotFoundException {
        if (id == null || id.trim().isEmpty()) {
            throw new NotFoundException("Chưa chọn khách hàng");
        }
        return customerRepository.findById(id.trim())
                .orElseThrow(() -> new NotFoundException("Khách hàng '" + id + "' không tồn tại"));
    }

    public List<Customer> findAll() { return customerRepository.findAll(); }
}
