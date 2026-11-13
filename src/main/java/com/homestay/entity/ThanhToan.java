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
public class ThanhToan {
    private Integer idThanhToan;
    private Double soTien;
    private String phuongThuc;
    private Date ngayThanhToan;
    private Integer idHoaDon;
    private Integer idNhanVien;
}