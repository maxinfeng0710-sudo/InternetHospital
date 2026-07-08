package com.zeroy.huamei.hospital.api.jingDongYiLiaoJin.resp;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * 问诊小结或购药信息返回实体
 * 用于接收医联系统的 summaryByFam 和 buyDrugInformation 命令
 */
@Data
public class YuanLiPharmaceuticalsResult implements Serializable {

    /**
     * 消息体，包含用户基本信息和问诊记录等
     */
    private Body body;

    /**
     * 命令类型：summaryByFam - 问诊小结；buyDrugInformation - 购药信息
     */
    private String command;

    /**
     * 消息时间戳
     */
    private String msgTimestamp;

    /**
     * 消息来源（如：yilian）
     */
    private String source;

    /**
     * 用户ID
     */
    private String uid;

    /**
     * 问诊时长
     */
    private String videoTime;

    /**
     * 业务系统就诊人id  -- 通过QuoteInterrogation中的thirdPartyId获取而来
     */
    private String thirdPartyId;

    @Data
    public static class Body implements Serializable {
        /**
         * 年龄
         */
        private String age;

        /**
         * 生日（格式：yyyyMMdd）
         */
        private Long birthday;

        /**
         * 问诊记录列表
         */
        private List<MedicRecord> medicrecords;

        /**
         * 姓名
         */
        private String name;

        /**
         * 订单ID
         */
        private String orderId;

        /**
         * 性别
         */
        private String sex;
    }

    @Data
    public static class MedicRecord implements Serializable {
        /**
         * 问诊时间（时间戳）
         */
        private String createTime;

        /**
         * 医生信息
         */
        private MedicRecordDoctorData medicRecordDoctorData;

        /**
         * 问诊ID
         */
        private String medicRecordId;

        /**
         * 问诊摘要信息
         */
        private MedicRecordSummaryData medicRecordSummaryData;

        /**
         * 药品信息列表
         */
        private List<Medication> medications;
    }

    @Data
    public static class MedicRecordDoctorData implements Serializable {
        /**
         * 科室
         */
        private String dept;

        /**
         * 医院名称
         */
        private String hospitalName;

        /**
         * 医生名称
         */
        private String name;

        /**
         * 药师名称
         */
        private String pharmacistName;
    }

    @Data
    public static class MedicRecordSummaryData implements Serializable {
        /**
         * 疾病描述
         */
        private String diseaseDescn;

        /**
         * 主诉
         */
        private String mainSuit;

        /**
         * 既往史
         */
        private String pastHis;

        /**
         * 处方URL
         */
        private String prescriptionUrl;

        /**
         * 问诊摘要
         */
        private String summary;
    }

    @Data
    public static class PastHis implements Serializable {
        /**
         * 过敏史列表
         */
        private List<Allergy> allergiesHistory;
    }

    @Data
    public static class Allergy implements Serializable {
        /**
         * 过敏史代码
         */
        private String code;

        /**
         * 过敏史名称
         */
        private String name;
    }

    @Data
    public static class Medication implements Serializable {
        /**
         * 数量
         */
        private Integer count;

        /**
         * 药品名称
         */
        private String drugName;

        /**
         * 药品编码
         */
        private String drugNo;

        /**
         * 服用说明
         */
        private String remark;

        /**
         * 是否处方药（0：否，1：是）
         */
        private Integer rx;

        /**
         * 规格
         */
        private String spec;

        /**
         * 销售价格
         */
        private BigDecimal sellingPrice;
    }

    // 示例 main 方法：JSON 字符串解析为对象
    public static void main(String[] args) {
        // 创建主对象
        YuanLiPharmaceuticalsResult result = new YuanLiPharmaceuticalsResult();
        result.setCommand("buyDrugInformation");
        result.setMsgTimestamp("1710936447518");
        result.setSource("yilian");
        result.setUid("15901618965");
        result.setVideoTime("219");

        // 创建Body对象
        YuanLiPharmaceuticalsResult.Body body = new YuanLiPharmaceuticalsResult.Body();
        body.setAge("32");
        body.setBirthday(19920403L);
        body.setName("俞若敏");
        body.setOrderId("2406763");
        body.setSex("女");

        // 创建MedicRecord对象
        YuanLiPharmaceuticalsResult.MedicRecord medicRecord = new YuanLiPharmaceuticalsResult.MedicRecord();
        medicRecord.setCreateTime("1710936213000");
        medicRecord.setMedicRecordId("23519799");

        // 医生信息
        YuanLiPharmaceuticalsResult.MedicRecordDoctorData doctorData = new YuanLiPharmaceuticalsResult.MedicRecordDoctorData();
        doctorData.setDept("中医科");
        doctorData.setHospitalName("互联网医院");
        doctorData.setName("敬大成");
        doctorData.setPharmacistName("敬大成");
        medicRecord.setMedicRecordDoctorData(doctorData);

        // 问诊摘要
        YuanLiPharmaceuticalsResult.MedicRecordSummaryData summaryData = new YuanLiPharmaceuticalsResult.MedicRecordSummaryData();
        summaryData.setDiseaseDescn("患者2天前无明显诱因出现咽痛，流鼻涕，上线开具药物");
        summaryData.setMainSuit("咽痛2天");

        // 过敏史
        YuanLiPharmaceuticalsResult.Allergy allergy = new YuanLiPharmaceuticalsResult.Allergy();
        allergy.setCode("-1");
        allergy.setName("无");
        List<YuanLiPharmaceuticalsResult.Allergy> allergys = new ArrayList<>();
        allergys.add(allergy);
        YuanLiPharmaceuticalsResult.PastHis pastHis = new YuanLiPharmaceuticalsResult.PastHis();
        pastHis.setAllergiesHistory(allergys);
        summaryData.setPastHis(JSONObject.toJSONString(pastHis));

        summaryData.setPrescriptionUrl("处方url");
        summaryData.setSummary("急性上呼吸道感染...");
        medicRecord.setMedicRecordSummaryData(summaryData);

        // 药品信息
        List<YuanLiPharmaceuticalsResult.Medication> medications = new ArrayList<>();
        YuanLiPharmaceuticalsResult.Medication medication1 = new YuanLiPharmaceuticalsResult.Medication();
        medication1.setCount(2);
        medication1.setDrugName("感冒灵颗粒");
        medication1.setDrugNo("1001905");
        medication1.setRemark("每次1.00袋，每天3次，口服");
        medication1.setRx(0);
        medication1.setSpec("10gx9袋");

        YuanLiPharmaceuticalsResult.Medication medication2 = new YuanLiPharmaceuticalsResult.Medication();
        medication2.setCount(2);
        medication2.setDrugName("维生素C泡腾片(橙味)");
        medication2.setDrugNo("1007980");
        medication2.setRemark("每次1.00片，每天1次，口服");
        medication2.setRx(0);
        medication2.setSpec("1gx12片");
        medications.add(medication1);
        medications.add(medication2);
        medicRecord.setMedications(medications);

        List<MedicRecord> medicRecords = new ArrayList<>();
        medicRecords.add(medicRecord);
        // 加入 medicRecords 列表
        body.setMedicrecords(medicRecords);

        // 设置 body 到主对象
        result.setBody(body);

        // 打印验证
        System.out.println(JSON.toJSON(result));
    }
}
