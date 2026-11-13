package com.homestay.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LoaiPhong {
    private Integer idLoaiPhong;
    private String tenLoai;
    private Double gia;
    private Integer sucChua;
    private String moTa;
}