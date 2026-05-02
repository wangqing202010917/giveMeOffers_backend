package com.lzwq.offers_backend.controller;

import com.lzwq.offers_backend.common.Result;
import com.lzwq.offers_backend.entity.Favorite;
import com.lzwq.offers_backend.service.FavoriteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/favorites")
public class FavoriteController {
    
    @Autowired
    private FavoriteService favoriteService;
    
    // 添加收藏
    @PostMapping
    public Result<Boolean> addFavorite(@RequestParam Long userId, @RequestParam Long questionId) {
        boolean success = favoriteService.addFavorite(userId, questionId);
        if (success) {
            return Result.success(true);
        } else {
            return Result.error("已经收藏过该问题");
        }
    }
    
    // 取消收藏
    @DeleteMapping
    public Result<Boolean> removeFavorite(@RequestParam Long userId, @RequestParam Long questionId) {
        boolean success = favoriteService.removeFavorite(userId, questionId);
        if (success) {
            return Result.success(true);
        } else {
            return Result.error("未收藏该问题");
        }
    }
    
    // 检查是否已收藏
    @GetMapping("/check")
    public Result<Boolean> checkFavorite(@RequestParam Long userId, @RequestParam Long questionId) {
        boolean isFavorite = favoriteService.isFavorite(userId, questionId);
        return Result.success(isFavorite);
    }
    
    // 获取用户收藏的问题列表
    @GetMapping("/user/{userId}")
    public Result<List<Favorite>> getFavoritesByUserId(@PathVariable Long userId) {
        List<Favorite> favorites = favoriteService.getFavoritesByUserId(userId);
        return Result.success(favorites);
    }
}
