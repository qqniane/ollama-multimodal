package com.stu.service;

import com.stu.vo.Result;

public interface RecordService {
    Result<?> getRecords(Long userId, Integer page, Integer size, String type, String keyword);
    Result<?> getRecordById(Long userId, Long recordId);
    Result<?> deleteRecord(Long userId, Long recordId);
}
