package com.cinema.utils;

import java.text.Normalizer;

/** Các hàm hỗ trợ xử lý chuỗi. */
public final class TextUtils {
    private TextUtils() {
    }

    /** Bỏ dấu tiếng Việt + chuyển thường để tìm kiếm không phân biệt dấu. */
    public static String removeAccents(String s) {
        if (s == null) return "";
        String n = Normalizer.normalize(s, Normalizer.Form.NFD).replaceAll("\\p{M}+", "");
        return n.replace('đ', 'd').replace('Đ', 'D').toLowerCase();
    }

    /** Định dạng tiền: 80,000 VND */
    public static String money(double value) {
        return String.format("%,.0f VND", value);
    }
}
