package com.zeroy.huamei.shop.query;

import cn.hutool.core.date.DateUtil;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.zeroy.huamei.common.BaseQuery;
import lombok.Data;
import org.jeecgframework.poi.excel.annotation.Excel;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

@Data
public class ShopOrderQuery extends BaseQuery {
    @JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    private Date createTimeBegin;

    private Integer orderStatus;

    public void setCreateTimeBegin(Date d) {
        if (d == null) {
            return;
        }
        this.createTimeBegin = DateUtil.beginOfDay(d);
    }

    public void setCreateTimeEnd(Date d) {
        if (d == null) {
            return;
        }
        this.createTimeEnd = DateUtil.endOfDay(d);
    }

    @JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    private Date createTimeEnd;
    private String phone;

    private String name;

    // 来源：99-浩瀚众康；103-暖哇
    private Integer source;

    // 订单来源：CodexBase.SOURCE_XXX
    private Integer pharmacy;
    // 三方单号
    private String thirdPartyId;

    private Integer id;
}
