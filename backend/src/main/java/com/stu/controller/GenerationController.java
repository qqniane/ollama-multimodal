package com.stu.controller;

import com.stu.dto.GenerationRequest;
import com.stu.service.GenerationService;
import com.stu.vo.Result;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/generation")
public class GenerationController {

    private final GenerationService generationService;

    public GenerationController(GenerationService generationService) {
        this.generationService = generationService;
    }

    @PostMapping("/text-to-image")
    public Result<?> textToImage(HttpServletRequest request, @RequestBody GenerationRequest req) {
        Long userId = (Long) request.getAttribute("userId");
        return generationService.textToImage(userId, req.getPrompt(), req.getStyle(),
                req.getSize(), req.getCount());
    }

    @PostMapping("/image-to-text")
    public Result<?> imageToText(HttpServletRequest request,
                                 @RequestParam("image") MultipartFile image) {
        Long userId = (Long) request.getAttribute("userId");
        return generationService.imageToText(userId, image);
    }

    @PostMapping("/multimodal")
    public Result<?> multimodal(HttpServletRequest request,
                                @RequestParam(value = "prompt", defaultValue = "请描述这张图片") String prompt,
                                @RequestParam("image") MultipartFile image) {
        Long userId = (Long) request.getAttribute("userId");
        return generationService.multimodal(userId, prompt, image);
    }
}
