package com.zhiyiqianmian.translation.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zhiyiqianmian.translation.entity.TranslationRecord;
import org.apache.ibatis.annotations.Mapper;

/**
 * 转译记录Mapper - 数据层
 */
@Mapper
public interface TranslationRecordMapper extends BaseMapper<TranslationRecord> {
}
