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
public class DanhGia {
    private Integer idDanhGia;
    private Integer soSaoPhong;
    private Integer soSaoDichVu;
    private String noiDung;
    private Date ngayDanhGia;
    private Integer idDatPhong;
}