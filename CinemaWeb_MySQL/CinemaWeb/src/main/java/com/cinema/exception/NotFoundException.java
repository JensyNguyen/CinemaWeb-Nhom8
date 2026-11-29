package com.cinema.exception;

/** Không tìm thấy đối tượng (khách hàng, phim, suất chiếu, ghế, vé...). */
public class NotFoundException extends BusinessException {
    public NotFoundException(String message) {
        super(message);
    }
}
