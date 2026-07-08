package com.zeroy.huamei.hospital.evaluation.service.impl;

import cn.hutool.core.util.IdcardUtil;
import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zeroy.huamei.hospital.evaluation.entity.ZeroyEvaluation;
import com.zeroy.huamei.hospital.evaluation.mapper.ZeroyEvaluationMapper;
import com.zeroy.huamei.hospital.evaluation.service.IZeroyEvaluationService;
import com.zeroy.huamei.hospital.evaluation.vo.ZeroyEvaluationPageVO;
import com.zeroy.huamei.hospital.evaluation.vo.ZeroyEvaluationVO;
import com.zeroy.huamei.hospital.evaluation.vo.ZeroySatisfactionCountVO;
import com.zeroy.huamei.hospital.familyfiles.entity.Familyfiles;
import com.zeroy.huamei.hospital.familyfiles.service.IFamilyfilesService;
import com.zeroy.huamei.hospital.quoteinterrogation.entity.QuoteInterrogation;
import com.zeroy.huamei.hospital.quoteinterrogation.service.IQuoteInterrogationService;
import lombok.RequiredArgsConstructor;
import org.jeecg.common.util.encryption.AesEncryptUtil;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * @Description: 用户评价
 * @Author: zeroy-cloud
 * @Date:   2022-11-03
 * @Version: V1.0
 */
@Service
@DS("hmService")
@RequiredArgsConstructor
public class ZeroyEvaluationServiceImpl extends ServiceImpl<ZeroyEvaluationMapper, ZeroyEvaluation> implements IZeroyEvaluationService {

    private final IQuoteInterrogationService quoteInterrogationService;
    private final IFamilyfilesService familyfilesService;


    @Override
    public List<ZeroyEvaluation> getEvaluationByDoctorId(Long did) {
        return this.list(
                new LambdaQueryWrapper<ZeroyEvaluation>()
                        .eq(ZeroyEvaluation::getDoctorId,did)
        );
    }

    @Override
    public List<ZeroyEvaluationVO> getEvaluationByDoctor(Long id) {
        List<ZeroyEvaluation> list = this.list(
                new LambdaQueryWrapper<ZeroyEvaluation>()
                        .eq(ZeroyEvaluation::getDoctorId,id)
        );
        List<ZeroyEvaluationVO> result = new ArrayList<>();
        for (ZeroyEvaluation evaluation : list) {
            ZeroyEvaluationVO vo = new ZeroyEvaluationVO(evaluation);
            QuoteInterrogation quoteInterrogation = quoteInterrogationService.getById(evaluation.getInterrogationId());
            try {
                Familyfiles p = familyfilesService.getById(quoteInterrogation.getFamilyfilesId());
                vo.setPatientName(p.getName());
                vo.setPatientAge(IdcardUtil.getAgeByIdCard(AesEncryptUtil.desEncrypt(p.getIdCard())));
                vo.setPatientSex(IdcardUtil.getGenderByIdCard(AesEncryptUtil.desEncrypt(p.getIdCard())) == 1 ? "男" : "女");
            }catch (Exception e){
                continue;
            }
            result.add(vo);
        }
        return result;
    }

    @Override
    public IPage<ZeroyEvaluationPageVO> queryPageList(Page<ZeroyEvaluationPageVO> page) {
        return this.getBaseMapper().queryPageList(page);
    }

    @Override
    public ZeroySatisfactionCountVO querySatisfactionCount() {
        return this.getBaseMapper().querySatisfactionCount();
    }
}
