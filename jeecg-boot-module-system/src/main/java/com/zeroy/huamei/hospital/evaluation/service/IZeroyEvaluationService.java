package com.zeroy.huamei.hospital.evaluation.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.zeroy.huamei.hospital.evaluation.entity.ZeroyEvaluation;
import com.zeroy.huamei.hospital.evaluation.vo.ZeroyEvaluationPageVO;
import com.zeroy.huamei.hospital.evaluation.vo.ZeroyEvaluationVO;
import com.zeroy.huamei.hospital.evaluation.vo.ZeroySatisfactionCountVO;

import java.util.List;

/**
 * @Description: 用户评价
 * @Author: zeroy-cloud
 * @Date:   2022-11-03
 * @Version: V1.0
 */
public interface IZeroyEvaluationService extends IService<ZeroyEvaluation> {

    List<ZeroyEvaluation> getEvaluationByDoctorId(Long did);

    List<ZeroyEvaluationVO> getEvaluationByDoctor(Long id);

    IPage<ZeroyEvaluationPageVO> queryPageList(Page<ZeroyEvaluationPageVO> page);

    ZeroySatisfactionCountVO querySatisfactionCount();
}
