package com.zeroy.huamei.hospital.evaluation.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zeroy.huamei.hospital.evaluation.entity.ZeroyEvaluation;
import com.zeroy.huamei.hospital.evaluation.vo.ZeroyEvaluationPageVO;
import com.zeroy.huamei.hospital.evaluation.vo.ZeroySatisfactionCountVO;

/**
 * @Description: 用户评价
 * @Author: zeroy-cloud
 * @Date:   2022-11-03
 * @Version: V1.0
 */
public interface ZeroyEvaluationMapper extends BaseMapper<ZeroyEvaluation> {

    IPage<ZeroyEvaluationPageVO> queryPageList(Page<ZeroyEvaluationPageVO> page);

    ZeroySatisfactionCountVO querySatisfactionCount();
}
