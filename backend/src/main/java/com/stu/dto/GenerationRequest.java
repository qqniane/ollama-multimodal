package com.stu.dto;

import lombok.Data;

@Data
public class GenerationRequest {
    private String prompt;
    private String style;
    private String size;
    private Integer count;
}
