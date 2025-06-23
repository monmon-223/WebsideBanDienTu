package com.webbandientu.server.Entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.UUID;

@MappedSuperclass
@Getter
@Setter
public abstract class BaseEntity {

    @Column(name = "ma", length = 450, updatable = false)
    protected String ma;

    @Column(name = "ngayTao", nullable = false, updatable = false)
    protected LocalDateTime ngayTao;

    @Column(name = "ngayCapNhat")
    protected LocalDateTime ngayCapNhat;

    @Column(name = "daXoa", nullable = false)
    protected boolean daXoa = false;

    @Column(name = "ngayXoa")
    protected LocalDateTime ngayXoa;

    /** Hàm sinh mã cho entity, có thể override ở entity con */
    public void generateId() {
        if (ma == null || ma.isEmpty()) {
            ma = java.util.UUID.randomUUID().toString();
        }
    }

    /** Hàm gán ngày tạo và các thông tin khác, có thể gọi thủ công */
    public void initCreateInfo() {
        if (ngayTao == null) ngayTao = LocalDateTime.now();
        daXoa = false;
    }

    /** Hàm cập nhật ngày sửa */
    public void touchUpdateTime() {
        ngayCapNhat = LocalDateTime.now();
    }
}

