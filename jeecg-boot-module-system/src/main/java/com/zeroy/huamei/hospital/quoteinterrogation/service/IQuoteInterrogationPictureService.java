package com.zeroy.huamei.hospital.quoteinterrogation.service;

import com.zeroy.huamei.hospital.quoteinterrogation.entity.QuoteInterrogationPicture;
import com.baomidou.mybatisplus.extension.service.IService;
import java.util.List;

/**
 * @Descrtion: 咨询图片
 * @Author: jeecg-boot
 * @Date:   2021-07-14
 * @Version: V1.0
 */
public interface IQuoteInterrogationPictureService extends IService<QuoteInterrogationPicture> {

    List<QuoteInterrogationPicture> getByInterrogationId(Long id);
}
