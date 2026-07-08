package com.zeroy.huamei.hospital.rpc.jiuzt.query;

import lombok.Data;

/**
 * 用药人信息
 *
 * @author lty
 */
@Data
public class PatientQuery {

    /**
     * 出生日期，精度到毫秒级
     */
    private Long birthday;
    /**
     * 身份证号
     */
    private String idNumber;
    /**
     * 性别：（0=男；1=女）
     */
    private Integer gender;
    /**
     * 姓名
     */
    private String name;
    /**
     * 手机号码
     */
    private String phone;
    /**
     * 与本人关系：（1=本人；2=父母；3=子女；4=-爱人； 5=其他）
     */
    private Integer relationship;


    /**
     * 性别：男性
     */
    public static final Integer GENDER_MALE = 0;
    /**
     * 性别：女性
     */
    public static final Integer GENDER_FEMALE = 1;
    /**
     * 与本人关系：本人
     */
    public static final Integer RELATIONSHIP_SELF = 1;
    /**
     * 与本人关系：父母
     */
    public static final Integer RELATIONSHIP_PARENT = 2;
    /**
     * 与本人关系：子女
     */
    public static final Integer RELATIONSHIP_CHILD = 3;
    /**
     * 与本人关系：爱人
     */
    public static final Integer RELATIONSHIP_SPOUSE = 4;
    /**
     * 与本人关系：其他
     */
    public static final Integer RELATIONSHIP_OTHER = 5;

    public void formatRelationShip(String relation) {
        if ("本人".equals(relation)) {
            this.relationship = PatientQuery.RELATIONSHIP_SELF;
        } else if ("父亲".equals(relation)) {
            this.relationship = PatientQuery.RELATIONSHIP_PARENT;
        } else if ("母亲".equals(relation)) {
            this.relationship = PatientQuery.RELATIONSHIP_PARENT;
        } else if ("夫妻".equals(relation)) {
            this.relationship = PatientQuery.RELATIONSHIP_SPOUSE;
        } else if ("子女".equals(relation)) {
            this.relationship = PatientQuery.RELATIONSHIP_CHILD;
        } else if ("其他".equals(relation)) {
            this.relationship = PatientQuery.RELATIONSHIP_OTHER;
        }
    }

    public void formatSex(int sex) {
        if (1 == sex) {
            this.gender = PatientQuery.GENDER_MALE;
        } else {
            this.gender = PatientQuery.GENDER_FEMALE;
        }
    }

}
