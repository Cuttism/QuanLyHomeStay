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
public class HoaDon {
    private Integer idHoaDon;
    private Date ngayLap;
    private Double tongTien;
    private String trangThai;
    private Integer idDatPhong;
}