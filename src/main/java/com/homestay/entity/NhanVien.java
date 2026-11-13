package com.homestay.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NhanVien {
    private Integer idNhanVien;
    private String hoTen;
    private String sdt;
    private String chucVu;
    private Integer idTaiKhoan;
}