package com.zeroy.huamei.hospital.quoteinterrogation.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zeroy.huamei.hospital.quoteinterrogation.entity.QuoteInterrogationPicture;
import org.apache.ibatis.annotations.Param;

/**
 * @Descrtion: 咨询图片
 * @Author: jeecg-boot
 * @Date:   2021-07-14
 * @Version: V1.0
 */
public interface QuoteInterrogationPictureMapper extends BaseMapper<QuoteInterrogationPicture> {

	boolean deleteByMainId(@Param("mainId") String mainId);
    
}
