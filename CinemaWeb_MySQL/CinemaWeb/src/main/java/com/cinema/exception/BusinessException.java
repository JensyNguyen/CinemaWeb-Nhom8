package com.cinema.exception;

/** Lỗi nghiệp vụ chung: luôn mang thông báo nêu rõ nguyên nhân. */
public class BusinessException extends Exception {
    public BusinessException(String message) {
        super(message);
    }
}
