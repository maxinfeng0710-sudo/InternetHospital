package com.zeroy.huamei.hospital.rpc.jiuzt.dto;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.zeroy.huamei.common.ConstantUtil;
import com.zeroy.huamei.hospital.rpc.jiuzt.util.MallSignUtil;
import lombok.Data;

/**
 * 请求九州通接口通用参数
 *
 * @author lty
 */
@Data
public class InteractParam {
    /**
     * 手机号
     */
    private String mobile;
    /**
     * 时间
     */
    private Long time;
    /**
     * 签名
     */
    private String sign;

    public InteractParam(String _mobile, Long _time) {
        this.mobile = _mobile;
        this.time = _time;
        this.sign = MallSignUtil.getSign(_mobile, _time);
    }
    public JSONObject constructParam(Object obj){
        JSONObject param = JSON.parseObject(JSON.toJSONString(obj));
        param.put("appKey", ConstantUtil.JIUZT_APP_KEY);
        param.put("mobile", mobile);
        param.put("time", time);
        param.put("sign", sign);
        return param;
    }

}
