package com.webbandientu.server.DTO;



import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class KiemTraDanhGiaResponseDTO {
    private boolean daMua;
    private boolean daDanhGia;
    private boolean coTheDanhGia;
}