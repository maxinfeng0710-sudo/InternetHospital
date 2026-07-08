package com.zeroy.huamei.hospital.jiuzt.express.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.zeroy.huamei.hospital.jiuzt.express.entity.JiuztExpress;
import com.zeroy.huamei.hospital.jiuzt.express.vo.JiuztExpressStatusVO;
import org.apache.ibatis.annotations.Param;

public interface JiuztExpressMapper extends BaseMapper<JiuztExpress> {
    IPage<JiuztExpressStatusVO> pageStatus(@Param("status")Integer status, IPage<JiuztExpressStatusVO> page);
}
