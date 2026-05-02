package com.lzwq.offers_backend.entity;

import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

@Data
@TableName("user")
public class User {
    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField
    private String username;

    @TableField
    private String password;

    @TableField
    private String phone;

    @TableField
    private String email;

    @TableField
    private String status;

    @TableField
    private String openid;

    @TableField("alipay_openid")
    private String alipayOpenid;

    @TableField("nick_name")
    private String nickName;

    @TableField("avatar_url")
    private String avatarUrl;

    @TableField
    private Integer gender;

    @TableField(value = "create_time", updateStrategy = FieldStrategy.NEVER)
    private Date createTime;

    @TableField("update_time")
    private Date updateTime;

    @TableField
    private String role;
}
