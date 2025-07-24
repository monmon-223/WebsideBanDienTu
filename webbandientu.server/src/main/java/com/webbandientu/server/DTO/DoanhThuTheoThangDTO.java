package com.webbandientu.server.DTO;

import lombok.AllArgsConstructor;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;


public interface DoanhThuTheoThangDTO {
    Integer getNam();
    Integer getThang();
    Long getTongDoanhThu();
}
