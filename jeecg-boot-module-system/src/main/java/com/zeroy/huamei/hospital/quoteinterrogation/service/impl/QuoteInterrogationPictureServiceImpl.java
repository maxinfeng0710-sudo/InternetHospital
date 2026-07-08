package com.zeroy.huamei.hospital.quoteinterrogation.service.impl;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zeroy.huamei.hospital.quoteinterrogation.entity.QuoteInterrogationPicture;
import com.zeroy.huamei.hospital.quoteinterrogation.mapper.QuoteInterrogationPictureMapper;
import com.zeroy.huamei.hospital.quoteinterrogation.service.IQuoteInterrogationPictureService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @Descrtion: 咨询图片
 * @Author: jeecg-boot
 * @Date:   2021-07-14
 * @Version: V1.0
 */
@Service
@DS("hmService")
public class QuoteInterrogationPictureServiceImpl extends ServiceImpl<QuoteInterrogationPictureMapper, QuoteInterrogationPicture> implements IQuoteInterrogationPictureService {

	@Override
	public List<QuoteInterrogationPicture> getByInterrogationId(Long id) {
		return this.list(
				new LambdaQueryWrapper<QuoteInterrogationPicture>()
						.eq(QuoteInterrogationPicture::getInterrogationId, id)
						.orderByAsc(QuoteInterrogationPicture::getSort)
		);
	}

}
