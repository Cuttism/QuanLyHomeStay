package com.homestay.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class KhachHang {
    private Integer idKhachHang;
    private String hoTen;
    private String sdt;
    private String cccd;
    private String diaChi;
    private Integer idTaiKhoan;
}