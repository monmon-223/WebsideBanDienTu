package com.webbandientu.server.DTO;

import lombok.Data;

@Data
public class NoiDungChiTietRequestDTO {
    private String tenPhan;
    private String noiDung;
    private Integer thuTu;
    private String maThongTin;
    private String maMedia;
}
