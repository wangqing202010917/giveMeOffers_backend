package com.lzwq.offers_backend.entity;

import lombok.Data;
import com.baomidou.mybatisplus.annotation.*;
import java.util.Date;

@Data
@TableName("favorite")
public class Favorite {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    @TableField("user_id")
    private Long userId;
    
    @TableField("question_id")
    private Long questionId;
    
    @TableField(value = "create_time", updateStrategy = FieldStrategy.NEVER)
    private Date createTime;
    
    @TableField(exist = false)
    private User user;
    
    @TableField(exist = false)
    private Question question;

    @TableField(exist = false)
    private String title;

    @TableField(exist = false)
    private String content;

    @TableField(exist = false)
    private Integer difficulty;

    @TableField(exist = false)
    private String difficultyText;

    @TableField(exist = false)
    private String categoryName;
}
