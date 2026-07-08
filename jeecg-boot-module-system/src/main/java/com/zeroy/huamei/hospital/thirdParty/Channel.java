package com.zeroy.huamei.hospital.thirdParty;

public enum Channel {
    // 业务系统
    BIZ_SYS("88"),
    // 业务系统门诊险
    BIZ_SYS_OUTPATIENT_INSURANCE("89"),
    // 工银安盛
    BIZ_SYS_GONG_YIN_AN_SHENG("90"),
    // 业务系统门诊险商城
    BIZ_SYS_OUTPATIENT_INSURANCE_SHOP("91"),
    // 业务系统VIP高端客户
    BIZ_SYS_VIP_CUSTOMER("92"),
    // 中邮保险
    ZHONG_YOU("98"),
    // 开方门诊
    HHZK_OUTPATIENT_SERVICE("99"),
    // 中医专区
    HHZK_CHINESE("100"),
    // 暖哇
    NUAN_WA("103"),
    // 中建宝宝
    ZHONG_JIAN("104"),
    // 明亚中医问诊
    MING_YA("105"),
    // 泰乐
    TAI_LEI("106"),
    // 明亚健康商城
    MING_YA_SHOP("107"),
    // 轻松筹中医问诊
    MING_QSC("108"),
    // 安心致远
    MING_AXZY("110"),
    // 博锐
    MING_BR("111"),
    // 太平人寿
    MING_TPRS("112"),
    // 中钰
    MING_ZY("113"),
    // 药安康
    YAO_AN_KANG("114"),
    // 车主铺子
    CHE_ZHU_PU_ZI("115"),
    //    招商厚德
    ZHAO_SHANG_HOU_DE("116"),
    // 遨游旅行个险
    JING_DONG_AN_LIAN_AO_YOU("117"),
    // 京意保团险
    JING_DONG_AN_LIAN_JING_YI_BAO("118"),
    // 招商厚德香港
    ZHAO_SHANG_HOU_DE_XIANG_GANG("119"),
    // 车主铺子商城（同城&快递）
    CHE_ZHU_PU_ZI_O2O("121"),

    //    工银安盛盛华年、御未来
    GONG_YIN_AN_SHENG_SHENG_HUA_NIAN_YU_WEI_LAI("122"),
    //    和谐
    HE_XIE("123"),
    // 京东问诊
    JING_DONG_WZ("124"),

    // 保得利（58集团）
    BAO_DE_LI("125"),
    // 工银安盛天津分公司在线购药
    //天津农学院
    GYYS_TJNYXY("126"),
    //天津音乐学院
    GYYS_TJYYXY("127"),
    //天津科技大学
    GYYS_TJKJDX("128"),
    //天津美术学院
    GYYS_TJMSXY("129"),
    //天津体育学院
    GYYS_TJTYDX("130"),
    //天津中德应用技术大学
    GYYS_TJZDYYJSDX("131"),
    //天津工业大学
    GYYS_TJGYDX("132"),
    //海港人寿
    GYYS_HGRS("133"),
    //车主铺子三期
    CHE_ZHU_PU_ZI_SAN_QI("135"),
    // 原力
    YUAN_LI_WZ("136"),
    //天津买药-茵梦达
    GYYS_YMD("138"),
    // 泓杰春蕴医疗健康科技（北京）有限公司
    CHUN_YUN_YI_LIAO("140"),
    // 京东线下问诊
    JING_DONG_WZ_XIAN_XIA("141"),
    // 长城人寿购药卡
    CHANG_CHENG_REN_SHOU_GOU_YAO("147"),
    //天津理工大学
    GYYS_TJLGDX("149"),
    //天津财经大学
    GYYS_TJCHDX("150"),
    //天津中医药大学
    GYYS_TJZYYDX("151"),
    //天津城建大学
    GYYS_TJCJDX("152"),
    //天津商业大学
    GYYS_TJSYDX("153"),
    //天津外国语大学
    GYYS_TJWGYDX("154"),
    //天津体育学院
    GYYS_TJTYXY("155"),
    //天津医科大学
    GYYS_TJYKDX("156"),
    //人保百万医疗
    RB_BWYL("157"),
    //江泰药诊卡
    JT_YZK("164"),
    //爱佑看病保
    AY_KBB("165"),
    //启程星
    QI_CHENG_XING("166"),
    //天津工业大学2026春
    GYYS_TJGYDX_2026("168"),
    //天津科技大学2026春
    GYYS_TJKJDX_2026("169"),
    //天津美术学院2026春
    GYYS_TJMSXY_2026("170"),
    //天津农学院2026春
    GYYS_TJNYXY_2026("171"),
    //天津体育学院2026春
    GYYS_TJTYDX_2026("172"),
    //天津音乐学院2026春
    GYYS_TJYYXY_2026("173"),
    //天津中德应用技术大学2026春
    GYYS_TJZDYYJSDX_2026("174"),
//    医护之家
    YI_HU_ZHI_JIA("167"),
    //    AIA
    AI_AI_AI("178"),
    ;

    private final String code;
    Channel(String code) {
        this.code = code;
    }

    public String getCode() {
        return this.code;
    }

    public boolean equals(String source) {
        return this.code.equals(source);
    }

    public static boolean contains(String channelId) {
        for (Channel channel : Channel.values()) {
            if (channel.getCode().equals(channelId)) {
                return true;
            }
        }
        return false;
    }


}
