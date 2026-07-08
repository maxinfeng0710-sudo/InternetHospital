package com.zeroy.huamei.hospital.api.jiuzt.dto;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 快递包裹商品信息
 *
 * @author lty
 */
@Data
public class OrderPackageDetailBean {
    /**
     * 店铺商品id
     */
    private String storeMpId;
    /**
     * 商家商品id
     */
    private String mpId;
    /**
     * 标品id
     */
    private String code;
    /**
     * 商品名称
     */
    private String productCname;
    /**
     * 出库数量
     */
    private BigDecimal productItemOutNum;


    public enum LogisticsEnum {
        /**
         * 物流公司编码
         */
        YOU_ZHENG_BK("youzhengbk", "EMS经济快递"),
        ZHONG_TONG("zhongtong", "中通速递"),
        JD("jd", "京东快递"),
        ZHONG_YOU_EX("zhongyouex", "众邮快递"),
        YOU_SHU_WU_LIU("youshuwuliu", "优速快递"),
        YUAN_TONG_KUAI_YUN("yuantongkuaiyun", "圆通快运"),
        YUAN_TONG("yuantong", "圆通快递"),
        TIAN_TIAN("tiantian", "天天快递"),
        ZHAI_JI_SONG("zhaijisong", "宅急送"),
        DE_BANG_WU_LIU("debangwuliu", "德邦"),
        DE_BANG_KUAI_DI("debangkuaidi", "德邦快递"),
        JT_EXPRESS("jtexpress", "极兔速递"),
        HUI_TONG_KUAI_DI("huitongkuaidi", "汇通快运"),
        SHEN_TONG("shentong", "申通快递"),
        BAI_SHI_WU_LIU("baishiwuliu", "百世快递"),
        EMS("ems", "邮政EMS"),
        YOU_ZHENG_GUO_NEI("youzhengguonei", "邮政快递包裹"),
        YUN_DA_KUAI_YUN("yundakuaiyun", "韵达快运"),
        YUN_DA("yunda", "韵达快递"),
        SHUN_FENG("shunfeng", "顺丰快递"),
        ;

        private String code;
        private String name;

        public static LogisticsEnum get(String code) {
            for (LogisticsEnum logistics : LogisticsEnum.values()) {
                if (logistics.getCode().equals(code)) {
                    return logistics;
                }
            }
            return null;
        }

        LogisticsEnum(String _code, String _name) {
            this.code = _code;
            this.name = _name;
        }

        public String getCode() {
            return code;
        }
    }
}
