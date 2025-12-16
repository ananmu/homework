package com.linyi.pig.entity.dto;


import lombok.Data;

import java.util.List;



@Data
public class ChartDataDTO {
    private String title = "猫咪健康关注点分析";
    private List<TopicDistributionDTO> topics;
    private Integer totalConversations;
    private String summary; // 分析总结
}