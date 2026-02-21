package com.zhiyiqianmian.data.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zhiyiqianmian.data.entity.MarketData;
import org.apache.ibatis.annotations.Mapper;

/**
 * 市场数据Mapper - 数据层
 */
@Mapper
public interface MarketDataMapper extends BaseMapper<MarketData> {
}
