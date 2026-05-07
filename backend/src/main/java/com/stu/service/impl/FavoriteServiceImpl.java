package com.stu.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.stu.entity.Favorite;
import com.stu.entity.GenerationRecord;
import com.stu.exception.BusinessException;
import com.stu.mapper.FavoriteMapper;
import com.stu.mapper.GenerationRecordMapper;
import com.stu.service.FavoriteService;
import com.stu.vo.Result;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class FavoriteServiceImpl implements FavoriteService {

    private final FavoriteMapper favoriteMapper;
    private final GenerationRecordMapper recordMapper;

    public FavoriteServiceImpl(FavoriteMapper favoriteMapper, GenerationRecordMapper recordMapper) {
        this.favoriteMapper = favoriteMapper;
        this.recordMapper = recordMapper;
    }

    @Override
    public Result<?> addFavorite(Long userId, Long recordId) {
        GenerationRecord record = recordMapper.selectById(recordId);
        if (record == null) throw new BusinessException("记录不存在");

        Favorite exist = favoriteMapper.selectOne(new LambdaQueryWrapper<Favorite>()
                .eq(Favorite::getUserId, userId)
                .eq(Favorite::getRecordId, recordId));
        if (exist != null) throw new BusinessException("已收藏");

        Favorite fav = new Favorite();
        fav.setUserId(userId);
        fav.setRecordId(recordId);
        favoriteMapper.insert(fav);
        return Result.ok();
    }

    @Override
    public Result<?> removeFavorite(Long userId, Long recordId) {
        favoriteMapper.delete(new LambdaQueryWrapper<Favorite>()
                .eq(Favorite::getUserId, userId)
                .eq(Favorite::getRecordId, recordId));
        return Result.ok();
    }

    @Override
    public Result<?> getFavorites(Long userId, Integer page, Integer size) {
        int p = (page == null || page < 1) ? 1 : page;
        int s = (size == null || size < 1) ? 10 : Math.min(size, 50);

        Page<Favorite> favPage = favoriteMapper.selectPage(new Page<>(p, s),
                new LambdaQueryWrapper<Favorite>()
                        .eq(Favorite::getUserId, userId)
                        .orderByDesc(Favorite::getCreateTime));

        if (favPage.getRecords().isEmpty()) {
            Map<String, Object> data = new HashMap<>();
            data.put("records", List.of());
            data.put("total", 0L);
            data.put("page", p);
            data.put("size", s);
            return Result.ok(data);
        }

        List<Long> recordIds = favPage.getRecords().stream()
                .map(Favorite::getRecordId).collect(Collectors.toList());
        List<GenerationRecord> records = recordMapper.selectBatchIds(recordIds);

        Map<String, Object> data = new HashMap<>();
        data.put("records", records);
        data.put("total", favPage.getTotal());
        data.put("page", p);
        data.put("size", s);
        return Result.ok(data);
    }
}
