package com.webbandientu.server.DTO;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CapNhatDiaChiRequestDTO {
    @NotBlank(message = "Địa chỉ không được để trống")
    @Size(min = 5, max = 255, message = "Địa chỉ phải từ 5 - 255 ký tự")
    private String diaChiGiaoHang;
}
