package com.webbandientu.server.DTO;

  import lombok.Data;

  import java.time.LocalDateTime;

  @Data
  public class DanhMucSanPhamDTO {
      private String maDanhMuc;
      private String tenDanhMuc;
      private String icon;
      private String moTa;
      private LocalDateTime ngayTao;
      private LocalDateTime ngayCapNhat;
      private boolean daXoa;
      private LocalDateTime ngayXoa;

  }