package com.sysmlvalidator.parser;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

/**
 * SysML库信息
 *
 * @author SysML Validator Team
 * @version 2.0.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SysMLLibrary {
    private String name;
    private String category;
    private String content;
    private List<SysMLType> types;

    public SysMLLibrary(String name, String category, String content) {
        this.name = name;
        this.category = category;
        this.content = content;
        this.types = new ArrayList<>();
    }

    /**
     * 添加类型到库中
     */
    public void addType(SysMLType type) {
        types.add(type);
    }

    /**
     * 检查是否为内核库
     */
    public boolean isKernelLibrary() {
        return "kernel".equals(category);
    }

    /**
     * 检查是否为系统库
     */
    public boolean isSystemLibrary() {
        return "systems".equals(category);
    }

    /**
     * 检查是否为域库
     */
    public boolean isDomainLibrary() {
        return "domain".equals(category);
    }

    /**
     * 获取库中类型数量
     */
    public int getTypeCount() {
        return types.size();
    }

    /**
     * 检查库是否包含指定类型
     */
    public boolean hasType(String typeName) {
        return types.stream().anyMatch(type -> type.getName().equals(typeName));
    }

    /**
     * 获取库中的指定类型
     */
    public SysMLType getType(String typeName) {
        return types.stream()
                .filter(type -> type.getName().equals(typeName))
                .findFirst()
                .orElse(null);
    }
}