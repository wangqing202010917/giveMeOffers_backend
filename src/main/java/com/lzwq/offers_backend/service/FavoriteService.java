package com.lzwq.offers_backend.service;

import com.lzwq.offers_backend.entity.Favorite;

import java.util.List;

public interface FavoriteService {
    
    // 添加收藏
    boolean addFavorite(Long userId, Long questionId);
    
    // 取消收藏
    boolean removeFavorite(Long userId, Long questionId);
    
    // 检查是否已收藏
    boolean isFavorite(Long userId, Long questionId);
    
    // 获取用户收藏的问题列表
    List<Favorite> getFavoritesByUserId(Long userId);
}
