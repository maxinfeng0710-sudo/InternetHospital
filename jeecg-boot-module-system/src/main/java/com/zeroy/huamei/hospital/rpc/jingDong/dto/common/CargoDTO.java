package com.zeroy.huamei.hospital.rpc.jingDong.dto.common;

import com.zeroy.huamei.hospital.prescription.dto.ItemsDTO;
import com.zeroy.huamei.hospital.rpc.jingDong.util.JDConstant;
import lombok.Data;

@Data
public class CargoDTO {
    // 拖寄物描述；长度1-200；不可含有生僻字或Emoji表情
    private String name;
    // 件数（包裹数），长度1-8
    private Integer quantity;
    // 重量，长度1-5；单位：kg；保留小数点后两位；长度1-8，必须大于0，不同的产品类型，重量上限不同，最大不能超过10000KG
    private Integer weight;
    // 体积，长度1-5：单位：cm³；保留小数点后两位；长度1-8，必须大于0，如果length、width、 hight均不是空，此处应填写三者之积
    private Integer volume;

    public CargoDTO() {
        this.name = JDConstant.CARGO_DEFAULT_NAME;
        this.quantity = JDConstant.CARGO_DEFAULT_QUANTITY;
        this.weight = JDConstant.CARGO_DEFAULT_WEIGHT;
        this.volume = JDConstant.CARGO_DEFAULT_VOLUME;
    }

    public CargoDTO(ItemsDTO item) {
        this.name = item.getName();
        this.quantity = JDConstant.CARGO_DEFAULT_QUANTITY;
        this.weight = JDConstant.CARGO_DEFAULT_WEIGHT;
        this.volume = JDConstant.CARGO_DEFAULT_VOLUME;
    }
}
