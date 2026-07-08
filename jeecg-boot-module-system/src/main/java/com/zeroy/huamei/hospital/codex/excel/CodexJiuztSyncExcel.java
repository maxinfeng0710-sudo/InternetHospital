package com.zeroy.huamei.hospital.codex.excel;

import io.swagger.annotations.ApiModel;
import lombok.Data;
import org.jeecgframework.poi.excel.annotation.Excel;

/**
 * @Description: 九州通标品更新导入辅助类
 * @Author: lty
 * @Date: 2022-09-15
 */
@Data
@ApiModel(value = "九州通标品更新导入辅助类", description = "九州通标品更新导入辅助类")
public class CodexJiuztSyncExcel {
    @Excel(name = "渠道服务编码")
    private String channelCode;
    @Excel(name = "标品code")
    private String code;
    @Excel(name = "更新类型")
    private Integer type;
    @Excel(name = "更新时间")
    private Long updateTime;
}
