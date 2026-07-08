package com.zeroy.huamei.hospital.codex.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.zeroy.huamei.hospital.api.jingDongYiLiaoJin.dto.JingDongPharmaceuticalsDTO;
import com.zeroy.huamei.hospital.api.jingDongYiLiaoJin.dto.SplJdDataDTO;
import com.zeroy.huamei.hospital.api.jingDongYiLiaoJin.resp.ApiJDResult;
import com.zeroy.huamei.hospital.api.jingDongYiLiaoJin.resp.ApiJDXiangQingResult;
import com.zeroy.huamei.hospital.codex.entity.CodexBase;
import com.zeroy.huamei.hospital.codex.entity.CodexJingDongWz;
import com.zeroy.huamei.hospital.codex.query.CodexQuery;
import org.jeecg.common.api.vo.Result;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * @Description: 京东药品信息表
 * @Author: lty
 * @Date: 2025-01-09
 */
public interface ICodexJingDongWzService extends IService<CodexJingDongWz> {

    IPage<CodexJingDongWz> queryPageList(CodexQuery codexQuery);

    List<CodexBase> importPharmaceuticals(List<JingDongPharmaceuticalsDTO> jingDongPharmaceuticalsDTOS);

    List<CodexJingDongWz> getAllInfoUnUpload();

    CodexJingDongWz getAllInfoById(Long codexId);

    CodexJingDongWz getAllInfoById(String codexId);


    Result<?> updateExcel(MultipartFile file, Integer menuId);

    /**提交问诊**/
    ApiJDResult interviewData(String dto,int ongoingCountUtmost) throws Exception;

    /**查询问诊详情接口**/
    ApiJDXiangQingResult consultationDetails(String dto) ;

    /**同步问诊状态**/
    void synchronousConsultation(String interrogationId,Integer status) ;

    Result<?> loginParam(String loginParam);

    /**原力提交问诊**/
    ApiJDResult theForceinterviewData(String dto) throws Exception;

    /**原力回调**/
    void theForcesynchronousConsultation(String interrogationId) ;

    /**原力回调over**/
    void theForcesynchronousConsultationOver(String interrogationId,String reasonRejection) ;

    /**提交问诊**/
    ApiJDResult interviewXianXiaData(SplJdDataDTO data, int ongoingCountUtmost) throws Exception;

    /**启程星提交问诊**/
    ApiJDResult qcxTheForceinterviewData(String dto) throws Exception;


    /**启程星回调**/
    void qcxTheForcesynchronousConsultation(String interrogationId) ;

    /**启程星回调over**/
    void qcxTheForcesynchronousConsultationOver(String interrogationId,String reasonRejection) ;

    /**医护之家回调**/
    void yhzjTheForcesynchronousConsultation(String interrogationId,String prescriptionId) ;

    /**医护之家回调over**/
    void yhzjTheForcesynchronousConsultationOver(String interrogationId,String reasonRejection) ;

}
