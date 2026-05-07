package com.stu.service;

import com.stu.vo.Result;

public interface FavoriteService {
    Result<?> addFavorite(Long userId, Long recordId);
    Result<?> removeFavorite(Long userId, Long recordId);
    Result<?> getFavorites(Long userId, Integer page, Integer size);
}
