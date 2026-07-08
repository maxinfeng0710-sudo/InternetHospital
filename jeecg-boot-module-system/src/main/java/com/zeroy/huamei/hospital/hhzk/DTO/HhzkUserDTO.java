package com.zeroy.huamei.hospital.hhzk.DTO;

import com.zeroy.huamei.hospital.hhzk.entity.HhzkUser;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.swing.plaf.ProgressBarUI;
import java.util.Date;

/**
 * @Author MXF
 * @Email **********@**
 * @since 2023/7/19
 */
@Data
public class HhzkUserDTO {
    @ApiModelProperty(value = "id")
    private Integer id;
    @ApiModelProperty(value = "用户名")
    private String username;
    @ApiModelProperty(value = "创建时间")
    private Date createdTime;
    @ApiModelProperty(value = "用户状态")
    private Integer state;

    public HhzkUserDTO(){}

    public HhzkUserDTO(HhzkUser user){
        this.id = user.getId();
        this.username = user.getUsername();
        this.createdTime = user.getCreatedTime();
        this.state = user.getState();
    }
}
