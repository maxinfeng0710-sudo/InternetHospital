package com.zeroy.huamei.hospital.thirdParty.shopAudit.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zeroy.huamei.hospital.thirdParty.shopAudit.entity.ShopAudit;
import com.zeroy.huamei.hospital.thirdParty.shopAudit.req.ShopAuditReq;
import com.zeroy.huamei.hospital.thirdParty.shopAudit.vo.ShopAuditListVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface ShopAuditMapper extends BaseMapper<ShopAudit> {

    List<ShopAuditListVO> queryPageList(IPage<ShopAuditListVO> page,
                                        @Param("codex") ShopAuditReq query);

}
