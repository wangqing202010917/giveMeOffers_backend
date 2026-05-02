package com.lzwq.offers_backend.dto;

import com.lzwq.offers_backend.entity.User;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class AuthResponse {
    private String token;
    private User userInfo;
}
