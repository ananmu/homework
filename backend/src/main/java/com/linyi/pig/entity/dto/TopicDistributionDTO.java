package com.linyi.pig.entity.dto;

import lombok.Data;

import java.util.List;

@Data
public class TopicDistributionDTO {
    private String topic;
    private Double percentage;
    private Integer count;
    private String color;
    private String description; // 可选：话题描述
    private List<String> keywords; // 可选：相关关键词
}