package com.stu.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.stu.entity.GenerationRecord;
import com.stu.exception.BusinessException;
import com.stu.mapper.GenerationRecordMapper;
import com.stu.service.GenerationService;
import com.stu.utils.FileUtils;
import com.stu.vo.Result;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.model.Media;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.stereotype.Service;
import org.springframework.util.MimeType;
import org.springframework.util.StreamUtils;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;

@Service
public class GenerationServiceImpl implements GenerationService {

    private final ChatClient chatClient;
    private final RestTemplate restTemplate;
    private final String sdBaseUrl;
    private final FileUtils fileUtils;
    private final GenerationRecordMapper recordMapper;
    private final ObjectMapper objectMapper;

    private static final Map<String, String> STYLE_PROMPTS = new LinkedHashMap<>();
    private static final Map<String, int[]> SIZE_MAP = new LinkedHashMap<>();

    static {
        STYLE_PROMPTS.put("无", "");
        STYLE_PROMPTS.put("写实", "photorealistic, realistic, high detail");
        STYLE_PROMPTS.put("动漫", "anime style, manga illustration");
        STYLE_PROMPTS.put("油画", "oil painting style");
        STYLE_PROMPTS.put("素描", "pencil sketch, hand-drawn");
        STYLE_PROMPTS.put("水彩", "watercolor painting style");
        STYLE_PROMPTS.put("赛博朋克", "cyberpunk style, neon, futuristic");
        STYLE_PROMPTS.put("像素风", "pixel art, 8-bit style");

        SIZE_MAP.put("512x512", new int[]{512, 512});
        SIZE_MAP.put("768x512", new int[]{768, 512});
        SIZE_MAP.put("768x768", new int[]{768, 768});
        SIZE_MAP.put("1024x768", new int[]{1024, 768});
    }

    public GenerationServiceImpl(ChatClient chatClient, RestTemplate restTemplate,
                                 @Value("${app.stable-diffusion.base-url}") String sdBaseUrl,
                                 FileUtils fileUtils, GenerationRecordMapper recordMapper,
                                 ObjectMapper objectMapper) {
        this.chatClient = chatClient;
        this.restTemplate = restTemplate;
        this.sdBaseUrl = sdBaseUrl;
        this.fileUtils = fileUtils;
        this.recordMapper = recordMapper;
        this.objectMapper = objectMapper;
    }

    @Override
    public Result<Map<String, Object>> textToImage(Long userId, String prompt, String style,
                                                    String size, Integer count) {
        String styleMod = STYLE_PROMPTS.getOrDefault(style, "");
        String fullPrompt = styleMod.isEmpty() ? prompt : prompt + ", " + styleMod;
        int[] dims = SIZE_MAP.getOrDefault(size, new int[]{512, 512});
        int cnt = (count == null || count < 1) ? 1 : Math.min(count, 4);

        Map<String, Object> sdReq = new HashMap<>();
        sdReq.put("prompt", fullPrompt);
        sdReq.put("negative_prompt", "low quality, blurry, distorted");
        sdReq.put("steps", 20);
        sdReq.put("width", dims[0]);
        sdReq.put("height", dims[1]);
        sdReq.put("batch_size", cnt);

        Map<String, Object> sdResp;
        try {
            sdResp = restTemplate.postForObject(
                    sdBaseUrl + "/sdapi/v1/txt2img", sdReq, Map.class);
        } catch (Exception e) {
            throw new BusinessException("Stable Diffusion 服务调用失败: " + e.getMessage());
        }

        if (sdResp == null || !sdResp.containsKey("images")) {
            throw new BusinessException("图片生成失败，未获取到结果");
        }

        @SuppressWarnings("unchecked")
        List<String> images = (List<String>) sdResp.get("images");
        List<String> savedUrls = new ArrayList<>();

        for (String b64 : images) {
            byte[] bytes = Base64.getDecoder().decode(b64);
            String filename = UUID.randomUUID() + ".png";
            try {
                Path outDir = Paths.get("./uploads/outputs");
                if (!Files.exists(outDir)) Files.createDirectories(outDir);
                Files.write(outDir.resolve(filename), bytes);
                savedUrls.add("/uploads/outputs/" + filename);
            } catch (IOException e) {
                throw new BusinessException("保存图片失败: " + e.getMessage());
            }
        }

        // save record
        GenerationRecord record = new GenerationRecord();
        record.setUserId(userId);
        record.setType("IMAGE_GEN");
        record.setInputText(prompt);
        record.setStyle(style);
        record.setSize(size);
        try {
            record.setOutputImageUrls(objectMapper.writeValueAsString(savedUrls));
        } catch (Exception ignored) {}
        recordMapper.insert(record);

        Map<String, Object> result = new HashMap<>();
        result.put("recordId", record.getId());
        result.put("images", savedUrls);
        result.put("prompt", fullPrompt);
        return Result.ok(result);
    }

    @Override
    public Result<Map<String, Object>> imageToText(Long userId, MultipartFile image) {
        String savedUrl = saveInputImage(image);
        String description = callOllamaVision("请详细描述这张图片的内容。", image);

        GenerationRecord record = new GenerationRecord();
        record.setUserId(userId);
        record.setType("TEXT_DESC");
        record.setInputImageUrl(savedUrl);
        record.setOutputContent(description);
        recordMapper.insert(record);

        Map<String, Object> result = new HashMap<>();
        result.put("recordId", record.getId());
        result.put("description", description);
        result.put("imageUrl", savedUrl);
        return Result.ok(result);
    }

    @Override
    public Result<Map<String, Object>> multimodal(Long userId, String prompt, MultipartFile image) {
        String savedUrl = saveInputImage(image);
        String response = callOllamaVision(prompt, image);

        GenerationRecord record = new GenerationRecord();
        record.setUserId(userId);
        record.setType("MIXED");
        record.setInputText(prompt);
        record.setInputImageUrl(savedUrl);
        record.setOutputContent(response);
        recordMapper.insert(record);

        Map<String, Object> result = new HashMap<>();
        result.put("recordId", record.getId());
        result.put("response", response);
        result.put("imageUrl", savedUrl);
        return Result.ok(result);
    }

    private String callOllamaVision(String prompt, MultipartFile image) {
        try {
            byte[] bytes = image.getBytes();
            String mimeTypeStr = image.getContentType();
            if (mimeTypeStr == null) mimeTypeStr = "image/jpeg";
            MimeType mimeType = MimeType.valueOf(mimeTypeStr);
            Media media = new Media(mimeType, new ByteArrayResource(bytes));
            return chatClient.prompt()
                    .user(u -> u.text(prompt).media(media))
                    .call()
                    .content();
        } catch (Exception e) {
            throw new BusinessException("Ollama 多模态调用失败: " + e.getMessage());
        }
    }

    private String saveInputImage(MultipartFile image) {
        try {
            return fileUtils.saveFile(image, "inputs");
        } catch (IOException e) {
            throw new BusinessException("上传图片失败: " + e.getMessage());
        }
    }
}
