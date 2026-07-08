package com.zeroy.huamei.hospital.address.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * @Description: 用户临时地址
 * @Author: lty
 * @Date:   2024-08-05
 */
@Data
@TableName("person_address_tmp")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="person_address_tmp对象", description="用户临时地址")
public class PersonAddressTmp implements Serializable {
    private static final long serialVersionUID = 1L;

	/**ID*/
	@TableId(type = IdType.AUTO)
    private Integer id;
    // 经度
    private String lng;
    // 纬度
    private String lat;
}
