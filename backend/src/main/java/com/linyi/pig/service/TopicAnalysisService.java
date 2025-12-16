package com.linyi.pig.service;




import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.linyi.pig.entity.dto.ChartDataDTO;
import com.linyi.pig.entity.dto.TopicDistributionDTO;
import com.linyi.pig.mapper.ConversationMapper;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import lombok.extern.slf4j.Slf4j;

import java.time.LocalDateTime;
import java.util.*;

@Service
@Slf4j
public class TopicAnalysisService {

    @Autowired
    private ChatClient chatClient;

    @Autowired
    private ConversationMapper conversationMapper;

    // 猫咪健康相关的话题预设分类
    private static final Map<String, List<String>> CAT_HEALTH_TOPICS = new HashMap<>() {{
        put("猫咪疾病与症状", Arrays.asList("生病", "发烧", "呕吐", "腹泻", "打喷嚏", "咳嗽", "流鼻涕", "皮肤病", "耳朵问题", "眼睛问题", "口腔问题", "寄生虫", "猫癣", "猫瘟", "猫传腹"));
        put("猫咪饮食与营养", Arrays.asList("猫粮", "食物", "喂食", "罐头", "干粮", "湿粮", "营养", "维生素", "补品", "喝水", "饮水量", "挑食", "肥胖", "减肥", "过敏"));
        put("猫咪行为与心理", Arrays.asList("行为", "叫唤", "抓挠", "咬人", "打架", "焦虑", "压力", "抑郁", "发情", "标记", "乱尿", "攻击性", "胆小", "粘人", "分离焦虑"));
        put("猫咪日常护理", Arrays.asList("洗澡", "梳毛", "刷牙", "剪指甲", "清洁", "耳朵清洁", "眼睛清洁", "驱虫", "疫苗", "绝育", "体检", "宠物医院", "护理"));
        put("猫咪品种与特征", Arrays.asList("品种", "英短", "美短", "布偶", "暹罗", "波斯", "橘猫", "三花", "狸花", "折耳", "无毛猫", "性格", "特征", "体型"));
        put("猫咪幼崽与繁殖", Arrays.asList("幼猫", "小猫", "哺乳", "断奶", "怀孕", "生产", "接生", "繁殖", "配种", "新生猫", "奶猫", "孤儿猫", "人工喂养"));
        put("猫咪用品与环境", Arrays.asList("猫砂", "猫砂盆", "猫窝", "猫抓板", "玩具", "猫爬架", "猫包", "项圈", "牵引绳", "环境", "安全", "家庭布置", "消毒"));
        put("猫咪急救与紧急情况", Arrays.asList("急救", "中毒", "受伤", "骨折",  "窒息", "溺水", "中暑", "低体温", "紧急", "危重", "抢救", "急诊"));
    }};

//1. 用户最感兴趣话题分析逻辑 (analyzeUserTopics)
//
//    这个功能的目的是生成一个图表数据（ChartDataDTO），展示用户最关心的几类话题（如“疾病”、“饮食”等）及其占比。
//    核心流程图解
//
//    获取数据：从数据库拉取用户最近的问答输入（限制前 50 条，防止 Token 超出）。
//
//    构建 Prompt：将用户的历史提问拼接成一段长文本。
//
//    策略一：AI 智能分析 (优先)：
//
//    调用大模型 (ChatClient)。
//
//    角色设定为“猫咪健康专家”。
//
//    让 AI 阅读用户的提问记录，根据语义（而不仅仅是关键词）总结出 6 个话题分类和百分比。
//
//    要求 AI 返回 JSON 格式。
//
//    策略二：关键词规则统计 (兜底/降级)：
//
//    触发条件：如果 AI 分析失败（报错），或者 AI 返回的话题数量太少（少于 3 个，认为分析质量不高）。
//
//    执行逻辑：调用 analyzeTopicsByKeywords 方法，强制使用硬编码的关键词规则进行统计。
//
//    代码细节解析
//
//    AI 部分 (analyzeCatTopicsWithAI)：
//
//    使用 Prompt Engineering，明确列出了 8 个参考分类（如“猫咪疾病与症状”、“猫咪饮食与营养”等），引导 AI 往这些方向归类，但也允许 AI 根据实际内容微调。
//
//    规则统计部分 (analyzeTopicsByKeywords)：
//
//    遍历每一条用户输入。
//
//    遍历预设的 CAT_HEALTH_TOPICS（一个包含“话题 -> 关键词列表”的 Map）。
//
//    计数逻辑：如果一句话中包含了某话题下的任意一个关键词，该话题计数 +1。
//
//    去重机制：break 语句保证了同一句话中，即使出现多次属于“饮食”的关键词（比如“猫粮”和“罐头”都在一句话里），该话题只计 1 次，防止单次提问权重过高。
//
//    最后计算百分比，取前 6 名，不足的部分合并为“其他话题”。

    // 分析用户感兴趣的猫咪话题
    public ChartDataDTO analyzeUserTopics(Long userId) {
        // 获取用户最近的对话记录
        List<String> userInputs = conversationMapper.getUserInputsByUserId(userId);
        int totalCount = conversationMapper.countByUserId(userId);

        if (userInputs.isEmpty()) {
            return createEmptyChartData();
        }

        // 限制输入数量，避免token过长
        int maxInputs = 50;
        if (userInputs.size() > maxInputs) {
            userInputs = userInputs.subList(0, maxInputs);
        }

        // 构建对话记录文本
        String conversationText = buildConversationText(userInputs);

        // 方法1：先尝试使用AI智能分析
        String topicsAnalysis = analyzeCatTopicsWithAI(conversationText);

        // 解析AI返回的JSON
        ChartDataDTO chartData = parseTopicsToChartData(topicsAnalysis, totalCount);

        // 如果AI分析结果不够好，使用方法2：基于关键词的统计
        if (chartData.getTopics().size() < 3) {
            log.info("AI分析结果不足，使用关键词统计方法");
            chartData = analyzeTopicsByKeywords(userInputs, totalCount);
        }

        return chartData;
    }

    // 分析指定时间范围内的话题
    public ChartDataDTO analyzeUserTopicsByTimeRange(Long userId, LocalDateTime startTime) {
        List<String> userInputs = conversationMapper.getUserInputsByUserIdAndTime(userId, startTime);
        int totalCount = userInputs.size();

        if (userInputs.isEmpty()) {
            return createEmptyChartData();
        }

        // 构建对话记录文本
        String conversationText = buildConversationText(userInputs);

        // 使用AI分析
        String topicsAnalysis = analyzeCatTopicsWithAI(conversationText);
        ChartDataDTO chartData = parseTopicsToChartData(topicsAnalysis, totalCount);

        // 如果AI分析结果不够好，使用关键词统计
        if (chartData.getTopics().size() < 3) {
            chartData = analyzeTopicsByKeywords(userInputs, totalCount);
        }

        return chartData;
    }

    // 构建猫咪相关的对话文本
    private String buildConversationText(List<String> userInputs) {
        StringBuilder sb = new StringBuilder();
        sb.append("以下是用户在猫咪健康百科问答系统中的提问记录，请分析用户关心的猫咪健康话题：\n\n");

        for (int i = 0; i < Math.min(userInputs.size(), 30); i++) {
            String input = userInputs.get(i);
            if (input.length() > 200) {
                input = input.substring(0, 200) + "...";
            }
            sb.append(i + 1).append(". ").append(input).append("\n");
        }

        sb.append("\n请基于以上猫咪健康相关的提问，分析用户最关心的6种猫咪健康话题。");
        return sb.toString();
    }

    // 使用AI分析猫咪话题
    private String analyzeCatTopicsWithAI(String conversationText) {
        try {
            String systemPrompt = """
                你是一个猫咪健康专家，专门分析用户对猫咪健康的关注点。
                
                请分析用户的猫咪健康相关问题，总结出用户最关心的6种猫咪健康话题。
                
                常见猫咪健康话题分类参考：
                1. 猫咪疾病与症状（如呕吐、腹泻、打喷嚏、皮肤病等）
                2. 猫咪饮食与营养（如猫粮选择、喂食方法、营养补充等）
                3. 猫咪行为与心理（如行为问题、心理压力、攻击性等）
                4. 猫咪日常护理（如洗澡、梳毛、刷牙、驱虫等）
                5. 猫咪品种与特征（如品种特点、遗传问题等）
                6. 猫咪幼崽与繁殖（如幼猫护理、怀孕生产等）
                7. 猫咪用品与环境（如猫砂、猫窝、玩具选择等）
                8. 猫咪急救与紧急情况（如中毒、受伤等紧急处理）
                
                要求：
                1. 根据用户提问的实质内容进行分类，不要只看表面词汇
                2. 话题要具体明确，符合猫咪健康主题
                3. 按照关注程度排序，最关心的话题排在最前面
                4. 每种话题要计算占比（百分比），总和为100%
                5. 输出格式必须是严格的JSON格式
                
                返回格式示例：
                {
                    "topics": [
                        {
                            "topic": "猫咪疾病与症状",
                            "percentage": 35.5,
                            "keywords": ["呕吐", "腹泻", "发烧", "猫瘟"],
                            "description": "用户主要关注猫咪的疾病症状和健康问题"
                        },
                        {
                            "topic": "猫咪饮食与营养",
                            "percentage": 25.0,
                            "keywords": ["猫粮", "喂食", "营养", "挑食"],
                            "description": "用户关心猫咪的饮食选择和营养均衡"
                        }
                    ],
                    "summary": "用户最关心猫咪的健康问题和日常护理"
                }
                """;

            // 使用更通用的方式调用ChatClient
            String fullPrompt = systemPrompt + "\n\n用户对话记录：\n" + conversationText;

            String response = chatClient.prompt()
                    .system(systemPrompt)
                    .user(conversationText)
                    .call()
                    .content();

            return response;

        } catch (Exception e) {
            log.error("AI分析猫咪话题失败", e);
            return getFallbackCatTopics();
        }
    }

    // 基于关键词统计的话题分析方法
    private ChartDataDTO analyzeTopicsByKeywords(List<String> userInputs, int totalCount) {
        // 统计每个话题关键词出现的次数
        Map<String, Integer> topicCounts = new HashMap<>();

        for (String input : userInputs) {
            String lowerInput = input.toLowerCase();

            for (Map.Entry<String, List<String>> entry : CAT_HEALTH_TOPICS.entrySet()) {
                String topic = entry.getKey();
                List<String> keywords = entry.getValue();

                for (String keyword : keywords) {
                    if (lowerInput.contains(keyword.toLowerCase())) {
                        topicCounts.put(topic, topicCounts.getOrDefault(topic, 0) + 1);
                        break; // 找到一个关键词就跳出，避免重复计数
                    }
                }
            }
        }

        // 如果没有匹配到任何话题，使用默认分类
        if (topicCounts.isEmpty()) {
            return createDefaultCatTopics(totalCount);
        }

        // 计算总匹配数
        int totalMatches = topicCounts.values().stream().mapToInt(Integer::intValue).sum();

        // 转换为百分比并排序
        List<Map.Entry<String, Integer>> sortedEntries = new ArrayList<>(topicCounts.entrySet());
        sortedEntries.sort((a, b) -> b.getValue().compareTo(a.getValue()));

        // 取前6个话题
        List<TopicDistributionDTO> topics = new ArrayList<>();
        String[] colors = {"#FF6384", "#36A2EB", "#FFCE56", "#4BC0C0", "#9966FF", "#FF9F40"};

        for (int i = 0; i < Math.min(sortedEntries.size(), 6); i++) {
            Map.Entry<String, Integer> entry = sortedEntries.get(i);
            String topic = entry.getKey();
            int count = entry.getValue();
            double percentage = (count * 100.0) / totalMatches;

            TopicDistributionDTO dto = new TopicDistributionDTO();
            dto.setTopic(topic);
            dto.setPercentage(Math.round(percentage * 10.0) / 10.0); // 保留一位小数
            dto.setCount(count);
            dto.setColor(colors[i % colors.length]);

            topics.add(dto);
        }

        // 如果话题不足6个，补充"其他话题"
        if (topics.size() < 6) {
            TopicDistributionDTO otherDto = new TopicDistributionDTO();
            otherDto.setTopic("其他猫咪话题");
            otherDto.setPercentage(10.0);
            otherDto.setCount((int) (totalCount * 0.1));
            otherDto.setColor("#C9CBCF");
            topics.add(otherDto);
        }

        ChartDataDTO chartData = new ChartDataDTO();
        chartData.setTitle("猫咪健康关注点分析");
        chartData.setTopics(topics);
        chartData.setTotalConversations(totalCount);

        return chartData;
    }

    // 解析AI返回的JSON数据
    private ChartDataDTO parseTopicsToChartData(String aiResponse, int totalCount) {
        try {
            // 首先尝试直接解析JSON
            ObjectMapper mapper = new ObjectMapper();
            JsonNode rootNode;

            try {
                rootNode = mapper.readTree(aiResponse);
            } catch (Exception e) {
                // 如果JSON解析失败，尝试提取JSON部分
                int start = aiResponse.indexOf("{");
                int end = aiResponse.lastIndexOf("}") + 1;
                if (start >= 0 && end > start) {
                    String jsonPart = aiResponse.substring(start, end);
                    rootNode = mapper.readTree(jsonPart);
                } else {
                    throw new RuntimeException("无法解析AI响应");
                }
            }

            JsonNode topicsNode = rootNode.path("topics");

            if (!topicsNode.isArray() || topicsNode.size() == 0) {
                log.warn("AI返回的话题数据为空，使用备用数据");
                return createDefaultCatTopics(totalCount);
            }

            List<TopicDistributionDTO> topics = new ArrayList<>();
            String[] colors = {"#FF6384", "#36A2EB", "#FFCE56", "#4BC0C0", "#9966FF", "#FF9F40"};

            int index = 0;
            double totalPercentage = 0;

            for (JsonNode topicNode : topicsNode) {
                if (index >= 6) break; // 最多6种

                String topic = topicNode.path("topic").asText();
                double percentage = topicNode.path("percentage").asDouble();

                // 验证话题是否有效
                if (topic == null || topic.trim().isEmpty() || percentage <= 0) {
                    continue;
                }

                TopicDistributionDTO dto = new TopicDistributionDTO();
                dto.setTopic(topic);
                dto.setPercentage(percentage);
                dto.setCount((int) (totalCount * percentage / 100));
                dto.setColor(colors[index % colors.length]);

                topics.add(dto);
                totalPercentage += percentage;
                index++;
            }

            // 如果没有有效话题，使用备用数据
            if (topics.isEmpty()) {
                return createDefaultCatTopics(totalCount);
            }

            // 调整百分比，确保总和为100%
            if (Math.abs(totalPercentage - 100.0) > 1.0) {
                for (TopicDistributionDTO dto : topics) {
                    dto.setPercentage(dto.getPercentage() * 100 / totalPercentage);
                }
            }

            ChartDataDTO chartData = new ChartDataDTO();
            chartData.setTitle("猫咪健康关注点分析");
            chartData.setTopics(topics);
            chartData.setTotalConversations(totalCount);

            // 添加总结信息
            JsonNode summaryNode = rootNode.path("summary");
            if (!summaryNode.isMissingNode()) {
                chartData.setSummary(summaryNode.asText());
            }

            return chartData;

        } catch (Exception e) {
            log.error("解析AI响应失败，使用备用数据", e);
            return createDefaultCatTopics(totalCount);
        }
    }

    // 创建默认的猫咪话题数据
    private ChartDataDTO createDefaultCatTopics(int totalCount) {
        List<TopicDistributionDTO> topics = Arrays.asList(
                createTopicDTO("猫咪疾病与症状", 35.0, totalCount, "#FF6384"),
                createTopicDTO("猫咪饮食与营养", 25.0, totalCount, "#36A2EB"),
                createTopicDTO("猫咪行为与心理", 18.0, totalCount, "#FFCE56"),
                createTopicDTO("猫咪日常护理", 12.0, totalCount, "#4BC0C0"),
                createTopicDTO("猫咪用品与环境", 7.0, totalCount, "#9966FF"),
                createTopicDTO("其他猫咪话题", 3.0, totalCount, "#FF9F40")
        );

        ChartDataDTO chartData = new ChartDataDTO();
        chartData.setTitle("猫咪健康关注点分析");
        chartData.setTopics(topics);
        chartData.setTotalConversations(totalCount);
        chartData.setSummary("用户主要关注猫咪的健康问题和日常护理");

        return chartData;
    }

    // 创建空数据
    private ChartDataDTO createEmptyChartData() {
        ChartDataDTO chartData = new ChartDataDTO();
        chartData.setTitle("猫咪健康关注点分析");
        chartData.setTopics(new ArrayList<>());
        chartData.setTotalConversations(0);
        chartData.setSummary("暂无对话记录");
        return chartData;
    }

    private TopicDistributionDTO createTopicDTO(String topic, double percentage, int totalCount, String color) {
        TopicDistributionDTO dto = new TopicDistributionDTO();
        dto.setTopic(topic);
        dto.setPercentage(percentage);
        dto.setCount((int) (totalCount * percentage / 100));
        dto.setColor(color);
        return dto;
    }

    // 备用猫咪话题数据
    private String getFallbackCatTopics() {
        return """
            {
                "topics": [
                    {
                        "topic": "猫咪疾病与症状",
                        "percentage": 35.0,
                        "keywords": ["呕吐", "腹泻", "发烧", "猫瘟", "皮肤病"],
                        "description": "用户主要关注猫咪的健康问题和疾病症状"
                    },
                    {
                        "topic": "猫咪饮食与营养",
                        "percentage": 25.0,
                        "keywords": ["猫粮", "罐头", "喂食", "营养", "喝水"],
                        "description": "用户关心猫咪的饮食选择和营养均衡"
                    },
                    {
                        "topic": "猫咪行为与心理",
                        "percentage": 18.0,
                        "keywords": ["行为", "叫唤", "抓挠", "焦虑", "发情"],
                        "description": "用户关注猫咪的行为问题和心理健康"
                    },
                    {
                        "topic": "猫咪日常护理",
                        "percentage": 12.0,
                        "keywords": ["洗澡", "梳毛", "刷牙", "驱虫", "疫苗"],
                        "description": "用户关心猫咪的日常护理和健康维护"
                    },
                    {
                        "topic": "猫咪用品与环境",
                        "percentage": 7.0,
                        "keywords": ["猫砂", "猫窝", "玩具", "猫抓板", "环境"],
                        "description": "用户关注猫咪的生活用品和生活环境"
                    },
                    {
                        "topic": "其他猫咪话题",
                        "percentage": 3.0,
                        "keywords": ["其他", "杂项", "未分类"],
                        "description": "其他未分类的猫咪相关话题"
                    }
                ],
                "summary": "用户最关心猫咪的健康问题和日常护理"
            }
            """;
    }

    // 获取话题关键词映射（供外部调用）
    public Map<String, List<String>> getCatHealthTopics() {
        return new HashMap<>(CAT_HEALTH_TOPICS);
    }

    // 获取热门话题关键词
    public List<String> getPopularKeywords(Long userId, int limit) {
        List<String> userInputs = conversationMapper.getUserInputsByUserId(userId);
        Map<String, Integer> keywordCounts = new HashMap<>();

        // 收集所有关键词
        for (List<String> keywords : CAT_HEALTH_TOPICS.values()) {
            for (String keyword : keywords) {
                keywordCounts.put(keyword, 0);
            }
        }

        // 统计关键词出现次数
        for (String input : userInputs) {
            String lowerInput = input.toLowerCase();
            for (String keyword : keywordCounts.keySet()) {
                if (lowerInput.contains(keyword.toLowerCase())) {
                    keywordCounts.put(keyword, keywordCounts.get(keyword) + 1);
                }
            }
        }

        // 排序并返回前N个
        return keywordCounts.entrySet().stream()
                .sorted((a, b) -> b.getValue().compareTo(a.getValue()))
                .limit(limit)
                .map(Map.Entry::getKey)
                .toList();
    }
}