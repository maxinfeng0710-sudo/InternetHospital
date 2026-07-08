package com.zeroy.huamei.hospital.quoteinterrogation.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.zeroy.huamei.hospital.im.entity.Summary;
import com.zeroy.huamei.hospital.patient.vo.InquiryVO;
import com.zeroy.huamei.hospital.patient.vo.QuestionVO;
import com.zeroy.huamei.hospital.quoteinterrogation.entity.QuoteInterrogation;
import com.zeroy.huamei.hospital.quoteinterrogation.vo.QuoteInterrogationListVO;
import com.zeroy.huamei.hospital.quoteinterrogation.vo.QuoteInterrogationPatientCardVO;
import com.zeroy.huamei.hospital.report.dto.PrescriptionReimbursementDTO;
import org.jeecg.common.api.vo.Result;

import java.io.Serializable;
import java.util.Collection;
import java.util.List;

/**
 * @Description: 健康咨询
 * @Author: jeecg-boot
 * @Date:   2021-07-14
 * @Version: V1.0
 */
public interface IQuoteInterrogationService extends IService<QuoteInterrogation> {


	IPage<QuoteInterrogation>  newPage(Page<QuoteInterrogation> page, QueryWrapper<QuoteInterrogation> queryWrapper);

	/**
	 * 删除一对多
	 */
	public void delMain (String id);

	/**
	 * 批量删除一对多
	 */
	public void delBatchMain (Collection<? extends Serializable> idList);


	IPage<QuoteInterrogationListVO> queryQuoteInterrogationList(Page<QuoteInterrogationListVO> page, QueryWrapper<QuoteInterrogationListVO> wrapper);

    void saveSummary(Summary summary);

    boolean hasPrescription(String outpatientNumber);

    List<InquiryVO> getMyInquiries(String wechatId);

	List<InquiryVO> getJDMyInquiries(String diagId);

    List<QuoteInterrogationPatientCardVO> getInquiryCardByWechatIdAndStatus(String wechatId, int quoteInterrogationStatusWaiting);

    List<QuestionVO> listQuestion(String wechatId, IPage<QuestionVO> pageHelper);

	Result<?> getInterrogations(int page, int pageSize, String phone);

    void reimbursement(PrescriptionReimbursementDTO dto) throws Exception;

	QuoteInterrogation getByTransactionId(String transactionId) throws Exception;

	List<QuoteInterrogation> listByState(int state);

	void callBackChannel(QuoteInterrogation quoteInterrogation);

	void accept(Long interrogationId, String doctorPhone);

    Result<?> getSWKMedicalFileId(String interrogationId) throws Exception;

}
