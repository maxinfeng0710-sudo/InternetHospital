package com.zeroy.huamei.hospital.quoteinterrogation.mapper;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zeroy.huamei.hospital.patient.vo.InquiryVO;
import com.zeroy.huamei.hospital.patient.vo.QuestionVO;
import com.zeroy.huamei.hospital.quoteinterrogation.entity.QuoteInterrogation;
import com.zeroy.huamei.hospital.quoteinterrogation.vo.QuickQuestionCardVO;
import com.zeroy.huamei.hospital.quoteinterrogation.vo.QuoteInterrogationListVO;
import com.zeroy.huamei.hospital.quoteinterrogation.vo.QuoteInterrogationPatientCardVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @Description: 健康咨询
 * @Author: jeecg-boot
 * @Date:   2021-07-14
 * @Version: V1.0
 */
public interface QuoteInterrogationMapper extends BaseMapper<QuoteInterrogation> {

	List<QuoteInterrogation> findListByNewPage(@Param("page") IPage<QuoteInterrogation> page,
                                               @Param(Constants.WRAPPER) Wrapper<QuoteInterrogation> wrapper);


	List<QuoteInterrogationListVO> queryQuoteInterrogationList(@Param("page") IPage<QuoteInterrogationListVO> page,
															   @Param(Constants.WRAPPER) Wrapper<QuoteInterrogationListVO> wrapper);
	
    List<InquiryVO> getMyInquiries(@Param("wechatId") String wechatId);

	List<InquiryVO> getJDMyInquiries(@Param("diagId") String diagId);

    List<QuoteInterrogationPatientCardVO> getInquiryCardByPhoneAndStatus(@Param("wechatId")String wechatId,
																		 @Param("inquiryStatus")int inquiryStatus);

    List<QuestionVO> listQuestion(@Param("wechatId") String wechatId,
								  @Param("page") IPage<QuestionVO> pageHelper);

	List<QuickQuestionCardVO> getInterrogations(@Param("page") Page<QuickQuestionCardVO> pageHelper,
												@Param("phone") String phone);
}
