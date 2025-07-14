package com.webbandientu.server.DTO;

import lombok.Data;

@Data
public class UserInfoDTO {
    private String fullName;
    private String phone;
    private String email;
    private String note;
    private String diaChiGiaoHang;
    private Boolean saveInfo;
    private String phuongThucThanhToan;
    private String shippingMethod;
    private String province;
    private String district;
    private String ward;
    
}
