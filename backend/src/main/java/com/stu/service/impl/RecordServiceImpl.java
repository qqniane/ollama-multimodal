package com.stu.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.stu.entity.GenerationRecord;
import com.stu.exception.BusinessException;
import com.stu.mapper.GenerationRecordMapper;
import com.stu.service.RecordService;
import com.stu.vo.Result;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class RecordServiceImpl implements RecordService {

    private final GenerationRecordMapper recordMapper;

    public RecordServiceImpl(GenerationRecordMapper recordMapper) {
        this.recordMapper = recordMapper;
    }

    @Override
    public Result<?> getRecords(Long userId, Integer page, Integer size,
                                 String type, String keyword) {
        int p = (page == null || page < 1) ? 1 : page;
        int s = (size == null || size < 1) ? 10 : Math.min(size, 50);

        LambdaQueryWrapper<GenerationRecord> qw = new LambdaQueryWrapper<>();
        qw.eq(GenerationRecord::getUserId, userId);
        if (type != null && !type.isEmpty()) {
            qw.eq(GenerationRecord::getType, type);
        }
        if (keyword != null && !keyword.isEmpty()) {
            qw.like(GenerationRecord::getInputText, keyword);
        }
        qw.orderByDesc(GenerationRecord::getCreateTime);

        Page<GenerationRecord> result = recordMapper.selectPage(new Page<>(p, s), qw);

        Map<String, Object> data = new HashMap<>();
        data.put("records", result.getRecords());
        data.put("total", result.getTotal());
        data.put("page", p);
        data.put("size", s);
        return Result.ok(data);
    }

    @Override
    public Result<?> getRecordById(Long userId, Long recordId) {
        GenerationRecord record = recordMapper.selectById(recordId);
        if (record == null || !record.getUserId().equals(userId)) {
            throw new BusinessException("记录不存在");
        }
        return Result.ok(record);
    }

    @Override
    public Result<?> deleteRecord(Long userId, Long recordId) {
        GenerationRecord record = recordMapper.selectById(recordId);
        if (record == null || !record.getUserId().equals(userId)) {
            throw new BusinessException("记录不存在");
        }
        recordMapper.deleteById(recordId);
        return Result.ok();
    }
}
