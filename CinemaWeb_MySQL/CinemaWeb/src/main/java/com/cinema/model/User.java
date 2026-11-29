package com.cinema.model;

import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;

/** Lớp trừu tượng: người dùng chung của hệ thống (các lớp con kế thừa các cột này). */
@MappedSuperclass
public abstract class User {
    @Id
    private String id;
    private String fullName;
    private String phone;
    private String email;

    protected User() {
    }

    public User(String id, String fullName, String phone, String email) {
        this.id = id;
        this.fullName = fullName;
        this.phone = phone;
        this.email = email;
    }

    /** Vai trò người dùng (đa hình: mỗi lớp con trả về giá trị riêng). */
    public abstract String getRole();

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
}
