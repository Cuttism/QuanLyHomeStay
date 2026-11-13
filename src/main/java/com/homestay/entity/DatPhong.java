package com.homestay.entity;

import java.util.Date;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DatPhong {
    private Integer idDatPhong;
    private Date ngayDat;
    private Date ngayCheckin;
    private Date ngayCheckout;
    private String hinhThuc;
    private String trangThai;
    private Double giaPhong;
    private Integer idKhachHang;
    private Integer idPhong;
    private Integer idNhanVien;
}