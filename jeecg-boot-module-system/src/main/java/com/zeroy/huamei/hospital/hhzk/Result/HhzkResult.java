package com.zeroy.huamei.hospital.hhzk.Result;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.jeecg.common.api.vo.Result;

/**
 * @Author MXF
 * @Email **********@**
 * @since 2023/7/27
 */
@Data
public class HhzkResult extends Result {

    @ApiModelProperty(value = "额外数据")
    private String additionalData;

    @ApiModelProperty(value = "药品权限 0:未开权限,1:已开权限")
    private  Integer drugPermissions;
}
