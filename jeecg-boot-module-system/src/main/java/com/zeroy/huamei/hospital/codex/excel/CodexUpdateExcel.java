package com.zeroy.huamei.hospital.codex.excel;

import cn.hutool.core.util.StrUtil;
import io.swagger.annotations.ApiModel;
import lombok.Data;
import org.jeecgframework.poi.excel.annotation.Excel;

import java.math.BigDecimal;

/**
 * @Description: 批量更新库存线下excel导入辅助类
 * @Author: qyw
 * @Date: 2024-06-14
 */
@Data
@ApiModel(value = "批量更新库存线下excel导入辅助类", description = "批量更新库存线下excel导入辅助类")
public class CodexUpdateExcel {

    @Excel(name = "药品编码")
    private String code;

    @Excel(name = "库存")
    private BigDecimal stock;

    public boolean existAllInfo() {
        return StrUtil.isNotBlank(this.code)
                && this.stock != null;
    }
}
