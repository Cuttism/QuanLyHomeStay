package com.homestay.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TaiKhoan {
    private Integer idTaiKhoan;
    private String username;
    private String password;
    private String email;
    private String trangThai;
    private Integer idVaiTro;
}