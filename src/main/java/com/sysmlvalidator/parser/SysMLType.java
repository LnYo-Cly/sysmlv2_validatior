package com.sysmlvalidator.parser;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * SysML类型信息
 *
 * @author SysML Validator Team
 * @version 2.0.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SysMLType {
    private String name;
    private String category;
    private String typeKind;
    private String description;

    /**
     * 检查是否为基础类型
     */
    public boolean isPrimitive() {
        return "primitive".equals(typeKind);
    }

    /**
     * 检查是否为抽象类型
     */
    public boolean isAbstract() {
        return "abstract".equals(typeKind);
    }

    /**
     * 检查是否为系统类型
     */
    public boolean isSystemType() {
        return "kernel".equals(category) || "systems".equals(category);
    }

    /**
     * 检查是否为数值类型
     */
    public boolean isNumeric() {
        return name != null && (
            name.equals("Real") || name.equals("Integer") || name.equals("Natural") ||
            name.equals("Positive") || name.equals("Complex") || name.equals("Rational") ||
            name.equals("Number") || name.equals("NumericalValue")
        );
    }

    /**
     * 检查是否为布尔类型
     */
    public boolean isBoolean() {
        return "Boolean".equals(name);
    }

    /**
     * 检查是否为字符串类型
     */
    public boolean isString() {
        return "String".equals(name);
    }

    /**
     * 检查是否与指定类型兼容
     */
    public boolean isCompatibleWith(SysMLType other) {
        if (other == null) return false;
        if (this.equals(other)) return true;

        // 数值类型之间的兼容性
        if (this.isNumeric() && other.isNumeric()) {
            return true;
        }

        // 抽象类型与具体类型的兼容性
        if (this.isAbstract() && other.typeKind.equals("datatype")) {
            return true;
        }

        if (other.isAbstract() && this.typeKind.equals("datatype")) {
            return true;
        }

        return false;
    }
}