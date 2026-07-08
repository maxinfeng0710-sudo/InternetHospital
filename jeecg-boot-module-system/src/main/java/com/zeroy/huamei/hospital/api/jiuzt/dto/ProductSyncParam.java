package com.zeroy.huamei.hospital.api.jiuzt.dto;

import lombok.Data;

import java.util.List;

/**
 * @author lty
 * 标品信息同步对象
 */
@Data
public class ProductSyncParam extends BaseParam{
    /**
     * 标品信息
     */
    private List<StandardProInfo> standardProInfoList;
}
