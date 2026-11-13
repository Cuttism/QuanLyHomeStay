package com.homestay.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Phong {
    private Integer idPhong;
    private String soPhong;
    private String trangThai;
    private String hinhAnh;
    private Integer idLoaiPhong;
}