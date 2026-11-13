package com.homestay.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ChiTietDichVu {
    private Integer idChiTietDV;
    private Integer soLuong;
    private Double donGia;
    private Double thanhTien;
    private String trangThai;
    private Integer idDatPhong;
    private Integer idDichVu;
}