package com.cinema.utils;

import com.cinema.exception.BusinessException;

/** Các hàm kiểm tra dữ liệu đầu vào dùng chung. */
public final class Validator {
    private Validator() {
    }

    public static void requireNotBlank(String value, String field) throws BusinessException {
        if (value == null || value.trim().isEmpty()) {
            throw new BusinessException(field + " không được để trống");
        }
    }

    public static void requirePositive(double value, String field) throws BusinessException {
        if (value <= 0) {
            throw new BusinessException(field + " phải lớn hơn 0");
        }
    }

    public static void requirePhone(String phone) throws BusinessException {
        if (phone == null || !phone.trim().matches("0\\d{9}")) {
            throw new BusinessException("Số điện thoại phải gồm 10 chữ số và bắt đầu bằng 0");
        }
    }

    public static void requireEmail(String email) throws BusinessException {
        if (email == null || !email.trim().matches("[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+")) {
            throw new BusinessException("Email không hợp lệ");
        }
    }
}
