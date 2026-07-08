package com.zeroy.huamei.hospital.quoteinterrogation.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zeroy.huamei.hospital.quoteinterrogation.entity.AnswerInfo;
import com.zeroy.huamei.hospital.quoteinterrogation.vo.AnswerInfoVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @Descrtion: 咨询回答
 * @Author: jeecg-boot
 * @Date:   2021-07-14
 * @Version: V1.0
 */
public interface AnswerInfoMapper extends BaseMapper<AnswerInfo> {

	boolean deleteByMainId(@Param("mainId") String mainId);
    
	List<AnswerInfo> selectByMainId(@Param("quoteInterrogationId") Long quoteInterrogationId);

    List<AnswerInfoVO> getQuestions(@Param("hospitalId") Long hospitalId,
									@Param("limit1") int limit1,
									@Param("limit2") int limit2);
}
