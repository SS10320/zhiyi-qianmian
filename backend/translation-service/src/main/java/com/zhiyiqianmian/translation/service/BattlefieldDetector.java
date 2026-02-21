package com.zhiyiqianmian.translation.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zhiyiqianmian.translation.entity.BattlefieldCategoryMapping;
import com.zhiyiqianmian.translation.mapper.BattlefieldCategoryMappingMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 战场识别器 - 核心服务层
 * 根据品类自动识别战场类型
 */
@Slf4j
@Service
public class BattlefieldDetector {

    @Autowired
    private BattlefieldCategoryMappingMapper mappingMapper;

    /**
     * 根据品类识别战场类型
     */
    public String detectBattlefield(String category) {
        if (!StringUtils.hasText(category)) {
            return "场景生活型"; // 默认战场
        }

        // 查询品类映射
        BattlefieldCategoryMapping mapping = mappingMapper.selectOne(
                new LambdaQueryWrapper<BattlefieldCategoryMapping>()
                        .eq(BattlefieldCategoryMapping::getCategory, category)
                        .orderByDesc(BattlefieldCategoryMapping::getPriority)
                        .last("LIMIT 1")
        );

        if (mapping != null) {
            log.info("识别战场类型: category={}, battlefield={}", category, mapping.getBattlefieldType());
            return mapping.getBattlefieldType();
        }

        // 如果没有找到映射，使用默认
        log.warn("未找到品类映射，使用默认战场: category={}", category);
        return "场景生活型";
    }
}
