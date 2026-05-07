package com.stu.controller;

import com.stu.service.FavoriteService;
import com.stu.vo.Result;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/favorites")
public class FavoriteController {

    private final FavoriteService favoriteService;

    public FavoriteController(FavoriteService favoriteService) {
        this.favoriteService = favoriteService;
    }

    @PostMapping("/{recordId}")
    public Result<?> add(HttpServletRequest request, @PathVariable Long recordId) {
        Long userId = (Long) request.getAttribute("userId");
        return favoriteService.addFavorite(userId, recordId);
    }

    @DeleteMapping("/{recordId}")
    public Result<?> remove(HttpServletRequest request, @PathVariable Long recordId) {
        Long userId = (Long) request.getAttribute("userId");
        return favoriteService.removeFavorite(userId, recordId);
    }

    @GetMapping
    public Result<?> list(HttpServletRequest request,
                          @RequestParam(defaultValue = "1") Integer page,
                          @RequestParam(defaultValue = "10") Integer size) {
        Long userId = (Long) request.getAttribute("userId");
        return favoriteService.getFavorites(userId, page, size);
    }
}
