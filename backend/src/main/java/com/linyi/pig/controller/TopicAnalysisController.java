package com.linyi.pig.controller;


import com.linyi.pig.common.model.Result;
import com.linyi.pig.entity.dto.ChartDataDTO;
import com.linyi.pig.entity.dto.TopicDistributionDTO;
import com.linyi.pig.service.TopicAnalysisService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Tag(name = "话题分析模块")
@RestController
@RequestMapping("/api/topic-analysis")

@Slf4j
public class TopicAnalysisController {

    @Autowired
    private TopicAnalysisService topicAnalysisService;

    /**
     * 分析用户感兴趣的猫咪话题（全部历史记录）
     */
    @GetMapping("/user/{userId}")
    public Result<ChartDataDTO> analyzeUserTopics(@PathVariable Long userId) {
        try {
            log.info("开始分析用户 {} 的猫咪话题", userId);
            ChartDataDTO chartData = topicAnalysisService.analyzeUserTopics(userId);
            log.info("用户 {} 话题分析完成，共 {} 条记录", userId, chartData.getTotalConversations());
            return Result.success(chartData);
        } catch (Exception e) {
            log.error("分析用户话题失败，用户ID: {}", userId, e);
            return Result.error("分析失败: " + e.getMessage());
        }
    }

    /**
     * 分析指定时间范围内的猫咪话题
     */
    @GetMapping("/user/{userId}/range")
    public Result<ChartDataDTO> analyzeUserTopicsByTimeRange(
            @PathVariable Long userId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime) {

        try {
            log.info("分析用户 {} 在 {} 之后的猫咪话题", userId, startTime);

            ChartDataDTO chartData;
            if (endTime != null) {
                // 如果有结束时间，可以调整Service方法支持时间段
                // 这里先实现开始时间到现在的分析
                chartData = topicAnalysisService.analyzeUserTopicsByTimeRange(userId, startTime);
            } else {
                chartData = topicAnalysisService.analyzeUserTopicsByTimeRange(userId, startTime);
            }

            return Result.success(chartData);
        } catch (Exception e) {
            log.error("分析用户时间段话题失败，用户ID: {}", userId, e);
            return Result.error("分析失败: " + e.getMessage());
        }
    }

    /**
     * 获取猫咪话题分类映射（供前端参考）
     */
    @GetMapping("/categories")
    public Result<Map<String, List<String>>> getCatTopicCategories() {
        try {
            Map<String, List<String>> categories = topicAnalysisService.getCatHealthTopics();
            return Result.success(categories);
        } catch (Exception e) {
            log.error("获取话题分类失败", e);
            return Result.error("获取分类失败: " + e.getMessage());
        }
    }

    /**
     * 获取用户热门关键词
     */
    @GetMapping("/user/{userId}/keywords")
    public Result<List<String>> getUserPopularKeywords(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "10") Integer limit) {

        try {
            List<String> keywords = topicAnalysisService.getPopularKeywords(userId, limit);
            return Result.success(keywords);
        } catch (Exception e) {
            log.error("获取用户关键词失败，用户ID: {}", userId, e);
            return Result.error("获取关键词失败: " + e.getMessage());
        }
    }

    /**
     * 测试接口 - 返回示例数据
     */
    @GetMapping("/test/example")
    public Result<ChartDataDTO> getExampleChartData() {
        try {
            // 创建一个示例图表数据
            ChartDataDTO exampleData = createExampleData();
            return Result.success(exampleData);
        } catch (Exception e) {
            return Result.error("生成示例数据失败");
        }
    }

    /**
     * 测试接口 - 分析指定用户的简单版本（用于调试）
     */
    @GetMapping("/test/simple/{userId}")
    public Result<ChartDataDTO> testSimpleAnalysis(@PathVariable Long userId) {
        try {
            // 调用服务层方法，但使用默认数据作为后备
            ChartDataDTO chartData = topicAnalysisService.analyzeUserTopics(userId);

            // 如果数据为空或无效，返回示例数据
            if (chartData.getTopics().isEmpty() || chartData.getTotalConversations() == 0) {
                log.warn("用户 {} 无对话记录，返回示例数据", userId);
                chartData = createExampleData();
                chartData.setSummary("该用户暂无对话记录，以下是示例分析");
            }

            return Result.success(chartData);
        } catch (Exception e) {
            log.error("测试分析失败，用户ID: {}", userId, e);
            return Result.error("测试分析失败: " + e.getMessage());
        }
    }

    /**
     * 健康检查接口
     */
    @GetMapping("/health")
    public Result<String> healthCheck() {
        return Result.success("Topic Analysis Service is running");
    }

    /**
     * 创建示例数据
     */
    private ChartDataDTO createExampleData() {
        ChartDataDTO example = new ChartDataDTO();
        example.setTitle("猫咪健康关注点分析（示例）");
        example.setTotalConversations(156);
        example.setSummary("根据您的历史提问分析，您最关心猫咪的健康问题和日常护理");

        // 创建示例话题分布
        java.util.List<TopicDistributionDTO> topics = new java.util.ArrayList<>();

        topics.add(createTopic("猫咪疾病与症状", 35.5, 55, "#FF6384"));
        topics.add(createTopic("猫咪饮食与营养", 25.0, 39, "#36A2EB"));
        topics.add(createTopic("猫咪行为与心理", 18.0, 28, "#FFCE56"));
        topics.add(createTopic("猫咪日常护理", 12.0, 19, "#4BC0C0"));
        topics.add(createTopic("猫咪用品与环境", 6.5, 10, "#9966FF"));
        topics.add(createTopic("其他猫咪话题", 3.0, 5, "#FF9F40"));

        example.setTopics(topics);
        return example;
    }

    /**
     * 创建话题DTO
     */
    private TopicDistributionDTO createTopic(
            String topic, double percentage, int count, String color) {

        TopicDistributionDTO dto =
                new TopicDistributionDTO();
        dto.setTopic(topic);
        dto.setPercentage(percentage);
        dto.setCount(count);
        dto.setColor(color);
        return dto;
    }
}
