package com.linyi.pig.mapper;

import com.linyi.pig.entity.Conversation;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Select;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

/**
* @Author: linyi
* @Date: 2025-02-26 13:27:06
* @ClassName: ConversationMapper
* @Version: 1.0
* @Description: 对话 映射层
*/
public interface ConversationMapper extends BaseMapper<Conversation> {
    @Select("SELECT user_input FROM conversation WHERE user_id = #{userId} ORDER BY conversation_time DESC")
    List<String> getUserInputsByUserId(@Param("userId") Long userId);

    @Select("SELECT user_input FROM conversation WHERE user_id = #{userId} AND conversation_time >= #{startTime} ORDER BY conversation_time DESC")
    List<String> getUserInputsByUserIdAndTime(@Param("userId") Long userId,
                                              @Param("startTime") LocalDateTime startTime);

    @Select("SELECT COUNT(*) FROM conversation WHERE user_id = #{userId}")
    Integer countByUserId(@Param("userId") Long userId);
}
