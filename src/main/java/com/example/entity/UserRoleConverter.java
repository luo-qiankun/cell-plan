package com.example.entity;

import javax.persistence.AttributeConverter;
import javax.persistence.Converter;

/**
 * UserRole 枚举转换器，处理数据库中的 null 值
 */
@Converter(autoApply = true)
public class UserRoleConverter implements AttributeConverter<UserRole, String> {

    @Override
    public String convertToDatabaseColumn(UserRole role) {
        if (role == null) {
            return UserRole.USER.name();
        }
        return role.name();
    }

    @Override
    public UserRole convertToEntityAttribute(String dbData) {
        if (dbData == null || dbData.trim().isEmpty()) {
            return UserRole.USER;
        }
        try {
            return UserRole.valueOf(dbData.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            // 如果数据库中的值不是有效的枚举值，返回默认值
            return UserRole.USER;
        }
    }
}
