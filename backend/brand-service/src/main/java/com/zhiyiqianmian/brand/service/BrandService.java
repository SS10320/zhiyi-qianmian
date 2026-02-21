package com.zhiyiqianmian.brand.service;

import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zhiyiqianmian.brand.dto.*;
import com.zhiyiqianmian.brand.entity.Brand;
import com.zhiyiqianmian.brand.entity.BrandStyleTemplate;
import com.zhiyiqianmian.brand.entity.BrandVersion;
import com.zhiyiqianmian.brand.mapper.BrandMapper;
import com.zhiyiqianmian.brand.mapper.BrandStyleTemplateMapper;
import com.zhiyiqianmian.brand.mapper.BrandVersionMapper;
import com.zhiyiqianmian.common.security.EncryptedField;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 品牌服务 - 核心服务层
 */
@Slf4j
@Service
public class BrandService {

    @Autowired
    private BrandMapper brandMapper;

    @Autowired
    private BrandVersionMapper brandVersionMapper;

    @Autowired
    private BrandStyleTemplateMapper templateMapper;

    @Autowired
    private BrandProfileGenerator profileGenerator;

    /**
     * 创建品牌
     */
    @Transactional
    public BrandResponse createBrand(Long userId, BrandCreateRequest request) {
        Brand brand = new Brand();
        brand.setUserId(userId);
        brand.setName(request.getName());
        brand.setDescription(request.getDescription());
        brand.setStatus(1);
        brand.setIsDefault(0);
        brand.setCreateTime(LocalDateTime.now());
        brand.setUpdateTime(LocalDateTime.now());

        // 生成品牌档案
        BrandProfileDTO profile;
        if (request.getProfile() != null) {
            // 使用提供的档案
            profile = request.getProfile();
        } else if (Boolean.TRUE.equals(request.getUseTemplate()) && request.getTemplateId() != null) {
            // 使用模板生成
            profile = generateFromTemplate(request.getTemplateId(), request);
        } else {
            // 智能生成
            profile = profileGenerator.generateProfile(request);
        }

        // 设置初始版本
        profile.getMetadata().setVersion("1.0.0");
        profile.getMetadata().setCreatedBy(userId.toString());
        profile.getMetadata().setCreatedAt(LocalDateTime.now().toString());

        // 加密存储：brand.profile_json（AAD 绑定 brand:userId）
        String profilePlain = JSON.toJSONString(profile);
        brand.setProfileJson(EncryptedField.encrypt(profilePlain, "brand:profileJson:userId=" + userId));
        brand.setCurrentVersion("1.0.0");
        brand.setStyle(profile.getStyleProfile().getStyleType());

        brandMapper.insert(brand);

        // 保存版本历史
        saveVersion(brand.getId(), profile, "1.0.0", "初始版本", userId);

        return convertToResponse(brand);
    }

    /**
     * 更新品牌
     */
    @Transactional
    public BrandResponse updateBrand(Long userId, Long brandId, BrandUpdateRequest request) {
        Brand brand = brandMapper.selectById(brandId);
        if (brand == null) {
            throw new RuntimeException("品牌不存在");
        }
        if (!brand.getUserId().equals(userId)) {
            throw new RuntimeException("无权限修改该品牌");
        }

        // 更新基本信息
        if (StringUtils.hasText(request.getName())) {
            brand.setName(request.getName());
        }
        if (StringUtils.hasText(request.getDescription())) {
            brand.setDescription(request.getDescription());
        }

        // 更新品牌档案
        if (request.getProfile() != null) {
            // 解密读取：brand.profile_json
            String oldPlain = EncryptedField.decrypt(brand.getProfileJson(), "brand:profileJson:userId=" + userId);
            BrandProfileDTO oldProfile = JSON.parseObject(oldPlain, BrandProfileDTO.class);
            BrandProfileDTO newProfile = request.getProfile();

            // 计算新版本号
            String newVersion = calculateNextVersion(brand.getCurrentVersion(), oldProfile, newProfile);

            // 更新元数据
            newProfile.getMetadata().setVersion(newVersion);
            newProfile.getMetadata().setUpdatedBy(userId.toString());
            newProfile.getMetadata().setUpdatedAt(LocalDateTime.now().toString());
            if (newProfile.getMetadata().getCreatedBy() == null) {
                newProfile.getMetadata().setCreatedBy(oldProfile.getMetadata().getCreatedBy());
                newProfile.getMetadata().setCreatedAt(oldProfile.getMetadata().getCreatedAt());
            }

            String newPlain = JSON.toJSONString(newProfile);
            brand.setProfileJson(EncryptedField.encrypt(newPlain, "brand:profileJson:userId=" + userId));
            brand.setCurrentVersion(newVersion);
            brand.setStyle(newProfile.getStyleProfile().getStyleType());

            // 保存版本历史
            saveVersion(brandId, newProfile, newVersion, request.getChangeLog(), userId);
        }

        brand.setUpdateTime(LocalDateTime.now());
        brandMapper.updateById(brand);

        return convertToResponse(brand);
    }

    /**
     * 获取品牌详情
     */
    public BrandResponse getBrand(Long brandId) {
        Brand brand = brandMapper.selectById(brandId);
        if (brand == null) {
            throw new RuntimeException("品牌不存在");
        }
        return convertToResponse(brand);
    }

    /**
     * 获取用户的品牌列表
     */
    public List<BrandResponse> getUserBrands(Long userId) {
        LambdaQueryWrapper<Brand> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Brand::getUserId, userId)
                .eq(Brand::getStatus, 1)
                .orderByDesc(Brand::getCreateTime);
        List<Brand> brands = brandMapper.selectList(wrapper);
        return brands.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    /**
     * 删除品牌（软删除）
     */
    @Transactional
    public void deleteBrand(Long userId, Long brandId) {
        Brand brand = brandMapper.selectById(brandId);
        if (brand == null) {
            throw new RuntimeException("品牌不存在");
        }
        if (!brand.getUserId().equals(userId)) {
            throw new RuntimeException("无权限删除该品牌");
        }
        brand.setStatus(0);
        brand.setUpdateTime(LocalDateTime.now());
        brandMapper.updateById(brand);
    }

    /**
     * 获取品牌版本历史
     */
    public List<BrandVersion> getBrandVersions(Long brandId) {
        LambdaQueryWrapper<BrandVersion> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BrandVersion::getBrandId, brandId)
                .orderByDesc(BrandVersion::getCreatedAt);
        return brandVersionMapper.selectList(wrapper);
    }

    /**
     * 回滚到指定版本
     */
    @Transactional
    public BrandResponse rollbackToVersion(Long userId, Long brandId, String version) {
        Brand brand = brandMapper.selectById(brandId);
        if (brand == null) {
            throw new RuntimeException("品牌不存在");
        }

        // 查找指定版本
        LambdaQueryWrapper<BrandVersion> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BrandVersion::getBrandId, brandId)
                .eq(BrandVersion::getVersion, version);
        BrandVersion brandVersion = brandVersionMapper.selectOne(wrapper);
        if (brandVersion == null) {
            throw new RuntimeException("版本不存在");
        }

        // 回滚品牌档案
        BrandProfileDTO profile = JSON.parseObject(brandVersion.getProfileJson(), BrandProfileDTO.class);
        String newVersion = calculateNextVersion(brand.getCurrentVersion(), null, profile);
        profile.getMetadata().setVersion(newVersion);
        profile.getMetadata().setUpdatedBy(userId.toString());
        profile.getMetadata().setUpdatedAt(LocalDateTime.now().toString());

        brand.setProfileJson(JSON.toJSONString(profile));
        brand.setCurrentVersion(newVersion);
        brand.setStyle(profile.getStyleProfile().getStyleType());
        brand.setUpdateTime(LocalDateTime.now());
        brandMapper.updateById(brand);

        // 保存新版本
        saveVersion(brandId, profile, newVersion, "回滚到版本 " + version, userId);

        return convertToResponse(brand);
    }

    /**
     * 从模板生成品牌档案
     */
    private BrandProfileDTO generateFromTemplate(Long templateId, BrandCreateRequest request) {
        BrandStyleTemplate template = templateMapper.selectById(templateId);
        if (template == null) {
            throw new RuntimeException("模板不存在");
        }

        BrandProfileDTO profile = JSON.parseObject(template.getTemplateJson(), BrandProfileDTO.class);

        // 填充基本信息
        if (profile.getBrandInfo() == null) {
            profile.setBrandInfo(new BrandProfileDTO.BrandInfo());
        }
        profile.getBrandInfo().setName(request.getName());
        if (StringUtils.hasText(request.getIndustry())) {
            profile.getBrandInfo().setIndustry(request.getIndustry());
        }

        // 更新模板使用次数
        template.setUsageCount(template.getUsageCount() + 1);
        templateMapper.updateById(template);

        return profile;
    }

    /**
     * 保存版本历史
     */
    private void saveVersion(Long brandId, BrandProfileDTO profile, String version, String changeLog, Long userId) {
        BrandVersion brandVersion = new BrandVersion();
        brandVersion.setBrandId(brandId);
        brandVersion.setVersion(version);
        // 加密存储：brand_version.profile_json（AAD 绑定 brandId/version）
        String plain = JSON.toJSONString(profile);
        brandVersion.setProfileJson(EncryptedField.encrypt(plain, "brandVersion:brandId=" + brandId + ",v=" + version));
        brandVersion.setChangeLog(changeLog);
        brandVersion.setCreatedBy(userId);
        brandVersion.setCreatedAt(LocalDateTime.now());
        brandVersionMapper.insert(brandVersion);
    }

    /**
     * 计算下一个版本号
     */
    private String calculateNextVersion(String currentVersion, BrandProfileDTO oldProfile, BrandProfileDTO newProfile) {
        if (currentVersion == null) {
            return "1.0.0";
        }

        String[] parts = currentVersion.split("\\.");
        int major = Integer.parseInt(parts[0]);
        int minor = Integer.parseInt(parts[1]);
        int patch = Integer.parseInt(parts[2]);

        // 判断版本类型
        if (oldProfile != null && newProfile != null) {
            // 风格类型改变 -> 主版本
            if (!oldProfile.getStyleProfile().getStyleType().equals(newProfile.getStyleProfile().getStyleType())) {
                return (major + 1) + ".0.0";
            }
            // 新增重要字段 -> 次版本
            if (newProfile.getPlatformSettings() != null && oldProfile.getPlatformSettings() == null) {
                return major + "." + (minor + 1) + ".0";
            }
        }

        // 默认 -> 修订版本
        return major + "." + minor + "." + (patch + 1);
    }

    /**
     * 转换为响应DTO
     */
    private BrandResponse convertToResponse(Brand brand) {
        BrandResponse response = new BrandResponse();
        BeanUtils.copyProperties(brand, response);
        if (StringUtils.hasText(brand.getProfileJson())) {
            // 解密返回：brand.profile_json
            String aad = "brand:profileJson:userId=" + brand.getUserId();
            String plain = EncryptedField.decrypt(brand.getProfileJson(), aad);
            response.setProfile(JSON.parseObject(plain, BrandProfileDTO.class));
        }
        return response;
    }
}
