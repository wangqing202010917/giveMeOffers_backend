package com.lzwq.offers_backend.enums;

/**
 * 用户角色枚举类
 */
public enum RoleEnum {
    USER("USER", "普通用户"),
    ADMIN("ADMIN", "管理员");
    
    private String value;
    private String description;
    
    RoleEnum(String value, String description) {
        this.value = value;
        this.description = description;
    }
    
    public String getValue() {
        return value;
    }
    
    public String getDescription() {
        return description;
    }
    
    public static RoleEnum fromValue(String value) {
        for (RoleEnum role : RoleEnum.values()) {
            if (role.getValue().equals(value)) {
                return role;
            }
        }
        return USER; // 默认普通用户
    }
}