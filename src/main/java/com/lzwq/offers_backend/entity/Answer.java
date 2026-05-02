package com.lzwq.offers_backend.entity;

import lombok.Data;
import com.baomidou.mybatisplus.annotation.*;
import java.util.Date;

@Data
@TableName("answer")
public class Answer {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    @TableField("question_id")
    private Long questionId;
    
    @TableField
    private String content;
    
    @TableField(value = "create_time", updateStrategy = FieldStrategy.NEVER)
    private Date createTime;
    
    @TableField("update_time")
    private Date updateTime;
    
    @TableField(exist = false)
    private Question question;
    
    public String getContent() {
        return content;
    }
    
    public void setContent(String content) {
        this.content = content;
    }
}
