package com.stu.service;

import com.stu.vo.Result;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

public interface GenerationService {
    Result<Map<String, Object>> textToImage(Long userId, String prompt, String style,
                                            String size, Integer count);
    Result<Map<String, Object>> imageToText(Long userId, MultipartFile image);
    Result<Map<String, Object>> multimodal(Long userId, String prompt, MultipartFile image);
}
