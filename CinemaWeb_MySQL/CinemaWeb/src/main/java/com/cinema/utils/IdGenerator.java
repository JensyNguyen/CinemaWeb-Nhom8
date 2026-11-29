package com.cinema.utils;

import java.util.Collection;

/** Sinh mã tự tăng, ví dụ VE0001, VE0002... dựa trên các mã đã có trong CSDL. */
public final class IdGenerator {
    private IdGenerator() {
    }

    public static String next(String prefix, Collection<String> existingIds, int width) {
        int max = 0;
        for (String id : existingIds) {
            if (id != null && id.startsWith(prefix)) {
                try {
                    max = Math.max(max, Integer.parseInt(id.substring(prefix.length())));
                } catch (NumberFormatException ignored) {
                    // bỏ qua mã không đúng định dạng
                }
            }
        }
        return prefix + String.format("%0" + width + "d", max + 1);
    }
}
