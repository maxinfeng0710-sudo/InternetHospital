package com.zeroy.huamei.hospital.patient.mapper;


import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.zeroy.huamei.hospital.familyfiles.entity.Familyfiles;
import com.zeroy.huamei.hospital.patient.entity.Patient;
import com.zeroy.huamei.hospital.patient.vo.MyHealthVO;
import com.zeroy.huamei.hospital.person.entity.Person;
import com.zeroy.huamei.hospital.prescription.vo.PrescriptionVO;
import com.zeroy.huamei.hospital.quoteinterrogation.vo.QuoteInterrogationOrderVO;
import com.zeroy.huamei.hospital.zeroyDoctor.vo.ZeroyDoctorTopVO;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.HashMap;
import java.util.List;

/**
 * 患者相关数据处理
 *
 * @author zeroy
 */
@SuppressWarnings("rawtypes")
public interface PatientMapper extends BaseMapper<Patient> {


    ///**
    // * 用户自查问诊详情
    // *
    // * @param no
    // * @param wrapper
    // * @return
    // */
    //@Select("select a.interrogationid,a.person_id,a.interrogationtitle,a.interrogationqueswer,a.interrogationprice,d.picture as attachmentimage,d.picture as Images,a.interrogationtime,a.interrogationstate,a.referraltype,a.consultation_time,a.lasthospitalvisit, "
    //        + "a.lastdiagnosis,a.referraltype,a.timeofonset, "
    //        + "a.doctorid,a.receivetime,a.interrogationtype,a.looknumber,a.order_number,b.name,b.photo,c.doctor_name,c.doctor_img,e.huanxin_id,e.yxuserid,e.yxpassword  "
    //        + "from zeroy_quoteinterrogation a  "
    //        + "	left join zeroy_person b on a.person_id=b.person_id  "
    //        + "	left join zeroy_doctor c on a.doctorid=c.doctor_id  "
    //        + "	left join zeroy_userinfo e on a.doctorid = e.hisid  "
    //        + "	left join (select interrogationid,group_concat(picture) as picture from zeroy_quoteinterrogationpicture test where interrogationid = test.interrogationid  and picturetype=1 group by interrogationid ) d on a.interrogationid=d.interrogationid  "
    //        + "where a.interrogationid=#{no} and a.familyfiles_id is null "
    //        + "union all "
    //        + "select a.interrogationid,a.person_id,a.interrogationtitle,a.interrogationqueswer,a.interrogationprice,d.picture as attachmentimage,d.picture as Images,a.interrogationtime,a.interrogationstate,a.referraltype,a.consultation_time,a.lasthospitalvisit, "
    //        + "a.lastdiagnosis,a.referraltype,a.timeofonset, "
    //        + "a.doctorid,a.receivetime,a.interrogationtype,a.looknumber,a.order_number,h.name,b.photo,c.doctor_name,c.doctor_img,e.huanxin_id,e.yxuserid,e.yxpassword  "
    //        + "from zeroy_quoteinterrogation a  "
    //        + "	left join zeroy_person b on a.person_id=b.person_id  "
    //        + "	left join zeroy_doctor c on a.doctorid=c.doctor_id  "
    //        + "	left join zeroy_userinfo e on a.doctorid = e.hisid  "
    //        + "	left join (select interrogationid,group_concat(picture) as picture from zeroy_quoteinterrogationpicture test where interrogationid = test.interrogationid  and picturetype=1 group by interrogationid )d on a.interrogationid=d.interrogationid  "
    //        + "	join zeroy_familyfiles h on a.familyfiles_id=h.familyfiles_id  "
    //        + "where a.interrogationid=#{no} and a.familyfiles_id <>''")
    //public List<HashMap<String, Object>> getWenzhenDetailOfPatient(@Param("no") Long id, @Param(Constants.WRAPPER) Wrapper wrapper);

    @Select("select * from( "
            + "	select a.answerid,a.answerpeopleid,a.answerpeopletype,a.answertext,a.answertime,a.voicelength,b.name,'' as institutionname,b.photo as photo,'' as doctor_id,'' as professional_title,'' as organization_name  "
            + "	from zeroy_answerinfo a  "
            + "		join zeroy_person b on a.answerpeopleid=b.person_id "
            + "	where a.interrogationid=#{no} and a.answerpeopletype='患者' "
            + " "
            + "	union all "
            + " "
            + "	select a.answerid,a.answerpeopleid,a.answerpeopletype,a.answertext,a.answertime,a.voicelength,b.user_name,c.name,d.doctor_img as photo,d.doctor_id,d.professional_title,e.organization_name  "
            + "	from zeroy_answerinfo a  "
            + "	join zeroy_userinfo b on a.answerpeopleid=b.user_id  "
            + "	join zeroy_hospital c on b.institution_id=c.id  "
            + "	join zeroy_doctor d on b.hisid = d.doctor_id  "
            + "	left join zeroy_organization e on d.department_id = e.organization_id "
            + "	where a.interrogationid=#{no} and a.answerpeopletype='医生' "
            + ") ss order by ss.answertime desc")
    List<HashMap<String, Object>> getAnswersByWenzhenId(@Param("no") String no);

    List<MyHealthVO> getMyHealth(@Param("id") String id);

    @Select("SELECT * FROM zeroy_focus A JOIN ZEROY_DOCTOR C ON C.DOCTOR_ID = A.DOCTOR_ID JOIN zeroy_userinfo B ON C.DOCTOR_ID  = B.HISID WHERE C.DOCTOR_ID = #{did} AND A.person_health_id=#{pid}")
    List<HashMap<String, Object>> getFocusByDoctorAndPatientId(@Param("did") String did, @Param("pid") String pid);

    @Select("SELECT * FROM ( "
            + "	SELECT A.*,C.NAME,C.SEX,C.BIRTHDAY,D.USER_NAME,D.HISID, D.ISOPEN, D.ISOPENPHONE, D.ISOPENVIDEO  "
            + "	FROM ZEROY_PATIENTMEDICALRCORDS A  "
            + "		JOIN ZEROY_QUOTEINTERROGATION B ON A.INTERROGATIONID=B.INTERROGATIONID  "
            + "		JOIN ZEROY_PERSON C ON B.PERSON_ID=C.PERSON_ID  "
            + "		LEFT JOIN zeroy_userinfo D ON A.DOCTOR_ID = D.USER_ID  "
            + "	WHERE B.FAMILYFILES_ID IS NULL "
            + "   UNION ALL  "
            + "   SELECT A.*,C.NAME,C.SEX,C.BIRTHDAY,D.USER_NAME,D.HISID, D.ISOPEN, D.ISOPENPHONE, D.ISOPENVIDEO  "
            + "	FROM ZEROY_PATIENTMEDICALRCORDS A JOIN ZEROY_QUOTEINTERROGATION B ON A.INTERROGATIONID=B.INTERROGATIONID  "
            + "		JOIN ZEROY_FAMILYFILES C ON B.FAMILYFILES_ID=C.FAMILYFILES_ID  "
            + "		LEFT JOIN zeroy_userinfo D ON A.DOCTOR_ID = D.USER_ID  "
            + "	WHERE B.FAMILYFILES_ID <> '' "
            + ") AA "
            + " WHERE AA.PATIENTMEDICALRCORDS_ID=#{id}")
    public List<HashMap<String, Object>> getMyPrescriptionListById(@Param("id") String id);

    List<PrescriptionVO> getMyPrescriptionByWechatId(@Param("wechatId") String wechatId);

    @Select("SELECT A.PERSON_ID,A.REGISTERTIME,A.NATION_ID, A.NAME, B.NAME AS NATION, A.SEX, A.IDCARDNO, A.BIRTHDAY, A.TELEPHONE, A.PASSWORD, A.MARITALSTATUS, A.OCCUPATION, A.BLOODTYPE, A.ANAPHYLAXIS, A.HISTORYOFHEREDITY, A.DISABILITY, A.WECHATID, A.UNITDID, A.NICKNAME, A.HXID, A.HX_PASSWORD, A.PHOTO, A.STATUES, A.REMARK, A.OPERATORID, A.OPERATINGTIME,A.YXUSERID,A.YXPASSWORD,A.YXSTATUS,A.HEIGHT,A.WEIGHT,A.PAST_MEDICAL_HISTORY,A.PERSONAL_HABIT FROM ZEROY_PERSON A LEFT JOIN ZEROY_NATION B ON A.NATION_ID = B.NATION_ID WHERE PERSON_ID=#{id} ")
    public List<HashMap<String, Object>> getPersionDetails(@Param("id") String id);

    @Select("SELECT "
            + "  * "
            + "FROM( "
            + "    SELECT "
            + "      BMIVALUE, "
            + "      0 AS TRIGLYCERIDE, "
            + "      0 AS HIGHDENSITYLIPOPROTEIN, "
            + "      0 AS LOWDENSITYLIPOPROTEIN, "
            + "      MEASUREMENTTIME, "
            + "      '' AS MEASUREMENTSTATE, "
            + "      'BMI' AS TYPE "
            + "    FROM "
            + "      ZEROY_CONSTITUTION "
            + "    WHERE "
            + "      PERSON_ID = #{id} "
            + "    ORDER BY "
            + "      MEASUREMENTTIME desc "
            + "    LIMIT "
            + "      1 "
            + "  ) A "
            + "UNION ALL "
            + "SELECT "
            + "  * "
            + "FROM( "
            + "    SELECT "
            + "      TOTALCHOLESTEROL AS BMIVALUE, "
            + "      TRIGLYCERIDE, "
            + "      HIGHDENSITYLIPOPROTEIN, "
            + "      LOWDENSITYLIPOPROTEIN, "
            + "      MEASUREMENTTIME, "
            + "      '' AS MEASUREMENTSTATE, "
            + "      '血脂' AS TYPE "
            + "    FROM "
            + "      ZEROY_BLOODLIPIDS "
            + "    WHERE "
            + "      PERSON_ID = #{id} "
            + "    ORDER BY "
            + "      MEASUREMENTTIME desc "
            + "    LIMIT "
            + "      1 "
            + "  ) B "
            + "UNION ALL "
            + "SELECT "
            + "  * "
            + "FROM( "
            + "    SELECT "
            + "      BLOODSUGARVALUE AS BMIVALUE, "
            + "      0 AS TRIGLYCERIDE, "
            + "      0 AS HIGHDENSITYLIPOPROTEIN, "
            + "      0 AS LOWDENSITYLIPOPROTEIN, "
            + "      MEASUREMENTTIME, "
            + "      MEASUREMENTSTATE, "
            + "      '空腹血糖' AS TYPE "
            + "    FROM "
            + "      ZEROY_BLOODSUGAR "
            + "    WHERE "
            + "      PERSON_ID = #{id} "
            + "      AND MEASUREMENTSTATE = '空腹' "
            + "    ORDER BY "
            + "      MEASUREMENTTIME desc "
            + "    LIMIT "
            + "      1 "
            + "  ) C "
            + "UNION ALL "
            + "SELECT "
            + "  * "
            + "FROM( "
            + "    SELECT "
            + "      BLOODSUGARVALUE AS BMIVALUE, "
            + "      0 AS TRIGLYCERIDE, "
            + "      0 AS HIGHDENSITYLIPOPROTEIN, "
            + "      0 AS LOWDENSITYLIPOPROTEIN, "
            + "      MEASUREMENTTIME, "
            + "      MEASUREMENTSTATE, "
            + "      '餐后两小时血糖' AS TYPE "
            + "    FROM "
            + "      ZEROY_BLOODSUGAR "
            + "    WHERE "
            + "      PERSON_ID = #{id} "
            + "      AND MEASUREMENTSTATE = '餐后两小时' "
            + "    ORDER BY "
            + "      MEASUREMENTTIME desc "
            + "    LIMIT "
            + "      1 "
            + "  ) D "
            + "UNION ALL "
            + "SELECT "
            + "  * "
            + "FROM( "
            + "    SELECT "
            + "      MEASUREMENTS AS BMIVALUE, "
            + "      0 AS TRIGLYCERIDE, "
            + "      0 AS HIGHDENSITYLIPOPROTEIN, "
            + "      0 AS LOWDENSITYLIPOPROTEIN, "
            + "      MEASUREMENTTIME, "
            + "      MEASUREMENTSTYPE AS MEASUREMENTSTATE, "
            + "      '血氧' AS TYPE "
            + "    FROM "
            + "      ZEROY_FOURCHECKS "
            + "    WHERE "
            + "      PERSON_ID = #{id} "
            + "      AND MEASUREMENTSTYPE = '血氧' "
            + "    ORDER BY "
            + "      MEASUREMENTTIME desc "
            + "    LIMIT "
            + "      1 "
            + "  ) E "
            + "UNION ALL "
            + "SELECT "
            + "  * "
            + "FROM( "
            + "    SELECT "
            + "      MEASUREMENTS AS BMIVALUE, "
            + "      0 AS TRIGLYCERIDE, "
            + "      0 AS HIGHDENSITYLIPOPROTEIN, "
            + "      0 AS LOWDENSITYLIPOPROTEIN, "
            + "      MEASUREMENTTIME, "
            + "      MEASUREMENTSTYPE AS MEASUREMENTSTATE, "
            + "      '心率' AS TYPE "
            + "    FROM "
            + "      ZEROY_FOURCHECKS "
            + "    WHERE "
            + "      PERSON_ID = #{id} "
            + "      AND MEASUREMENTSTYPE = '心率' "
            + "    ORDER BY "
            + "      MEASUREMENTTIME desc "
            + "    LIMIT "
            + "      1 "
            + "  ) F "
            + "UNION ALL "
            + "SELECT "
            + "  * "
            + "FROM( "
            + "    SELECT "
            + "      MEASUREMENTS AS BMIVALUE, "
            + "      0 AS TRIGLYCERIDE, "
            + "      0 AS HIGHDENSITYLIPOPROTEIN, "
            + "      0 AS LOWDENSITYLIPOPROTEIN, "
            + "      MEASUREMENTTIME, "
            + "      MEASUREMENTSTYPE AS MEASUREMENTSTATE, "
            + "      '体温' AS TYPE "
            + "    FROM "
            + "      ZEROY_FOURCHECKS "
            + "    WHERE "
            + "      PERSON_ID = #{id} "
            + "      AND MEASUREMENTSTYPE = '体温' "
            + "    ORDER BY "
            + "      MEASUREMENTTIME desc "
            + "    LIMIT "
            + "      1 "
            + "  ) G "
            + "UNION ALL "
            + "SELECT "
            + "  * "
            + "FROM( "
            + "    SELECT "
            + "      MEASUREMENTS AS BMIVALUE, "
            + "      0 AS TRIGLYCERIDE, "
            + "      0 AS HIGHDENSITYLIPOPROTEIN, "
            + "      0 AS LOWDENSITYLIPOPROTEIN, "
            + "      MEASUREMENTTIME, "
            + "      MEASUREMENTSTYPE AS MEASUREMENTSTATE, "
            + "      '尿酸' AS TYPE "
            + "    FROM "
            + "      ZEROY_FOURCHECKS "
            + "    WHERE "
            + "      PERSON_ID = #{id} "
            + "      AND MEASUREMENTSTYPE = '尿酸' "
            + "    ORDER BY "
            + "      MEASUREMENTTIME desc "
            + "    LIMIT "
            + "      1 "
            + "  ) H "
            + "UNION ALL "
            + "SELECT "
            + "  * "
            + "FROM( "
            + "    SELECT "
            + "      HIGHPRESSURE AS BMIVALUE, "
            + "      LOWPRESSURE AS TRIGLYCERIDE, "
            + "      HEARTRATEVALUE AS HIGHDENSITYLIPOPROTEIN, "
            + "      0 AS LOWDENSITYLIPOPROTEIN, "
            + "      MEASUREMENTTIME, "
            + "      MEASUREMENTSTATE, "
            + "      '血压' AS TYPE "
            + "    FROM "
            + "      ZEROY_BLOODPRESSURE "
            + "    WHERE "
            + "      PERSON_ID = #{id} "
            + "    ORDER BY "
            + "      MEASUREMENTTIME desc "
            + "    LIMIT "
            + "      1 "
            + "  ) I")
    public List<HashMap<String, Object>> getHealthDataById(@Param("id") String id);


    @Select("select "
            + "  a.*, "
            + "  c.name, "
            + "  c.sex, "
            + "  c.birthday ,datediff(NOW(),c.birthday)/365 AS AGE , "
            + "  d.user_name, "
            + "  c.idcardno "
            + "from "
            + "  zeroy_patientmedicalrcords a "
            + "  left join zeroy_quoteinterrogation b on a.interrogationid = b.interrogationid "
            + "  left join zeroy_familyfiles c on a.familyfiles_id = c.familyfiles_id "
            + "  left join zeroy_userinfo d on a.doctor_id = d.user_id "
            + " ${ew.customSqlSegment}"
            + " order by  a.treatmenttime desc")
    public List<HashMap<String, Object>> getPatientMedicalRecordsList(@Param(Constants.WRAPPER) Wrapper wrapper);


    @Select("SELECT * FROM( "
            + "	SELECT *  FROM( "
            + "	SELECT DISTINCT C.FAMILYFILES_ID AS PERSON_ID,B.OPENINGDATE AS DOCTORDATE,B.REMARKS,C.NAME,C.SEX,datediff(NOW(),c.birthday)/365 AS AGE ,C.BIRTHDAY,D.ORGANIZATION_NAME,B.DIAGNOSTICCODE,B.PRESCRIPTIONNUMBER,B.STATUS,B.OUTPATIENTNUMBER,B.YIJIAN,'西药' TYPE,E.INTERROGATIONQUESWER,E.INTERROGATIONSTATE,E.INTERROGATIONID,F.DIAGNOSIS FROM  "
            + "	ZEROY_PATIENTMEDICALRCORDS F JOIN ZEROY_WESTERNPRESCRIPTION B ON F.OUTPATIENTRECEPTION_ID=B.OUTPATIENTNUMBER LEFT JOIN zeroy_organization D ON B.ORGANIZATION_ID=D.ORGANIZATION_ID "
            + "	JOIN ZEROY_FAMILYFILES C ON F.FAMILYFILES_ID=C.FAMILYFILES_ID LEFT JOIN ZEROY_QUOTEINTERROGATION E ON F.OUTPATIENTRECEPTION_ID=E.INTERROGATIONTITLE  "
            + "	WHERE F.PATIENTMEDICALRCORDS_ID=#{id}  AND B.STATUS=2 "
            + "UNION ALL  "
            + "	SELECT DISTINCT C.FAMILYFILES_ID AS PERSON_ID,B.OPENINGDATE AS DOCTORDATE,B.REMARKS,C.NAME,C.SEX,datediff(NOW(),c.birthday)/365 AS AGE ,C.BIRTHDAY,D.ORGANIZATION_NAME,B.DIAGNOSTICCODE,B.PRESCRIPTIONNUMBER,B.STATUS,B.OUTPATIENTNUMBER,B.YIJIAN,'中草药' TYPE,E.INTERROGATIONQUESWER,E.INTERROGATIONSTATE,E.INTERROGATIONID,F.DIAGNOSIS FROM  "
            + "	ZEROY_PATIENTMEDICALRCORDS F JOIN ZEROY_CENTREPRESCRIPTION B ON F.OUTPATIENTRECEPTION_ID=B.OUTPATIENTNUMBER LEFT JOIN zeroy_organization D ON B.ORGANIZATION_ID=D.ORGANIZATION_ID "
            + "	JOIN ZEROY_FAMILYFILES C ON F.FAMILYFILES_ID=C.FAMILYFILES_ID LEFT JOIN ZEROY_QUOTEINTERROGATION E ON F.OUTPATIENTRECEPTION_ID=E.INTERROGATIONTITLE  "
            + "	WHERE F.PATIENTMEDICALRCORDS_ID=#{id}  AND B.STATUS=2 "
            + ") FF) FFFF ORDER BY DOCTORDATE DESC")
    public List<HashMap<String, Object>> getChuFangListByCase(@Param("id") String id);

    @Select("SELECT A.*,C.NAME,C.SEX,C.BIRTHDAY,D.USER_NAME, D.HISID, D.ISOPEN, D.ISOPENPHONE, D.ISOPENVIDEO, C.IDCARDNO FROM ZEROY_PATIENTMEDICALRCORDS A   "
            + "    LEFT JOIN ZEROY_FAMILYFILES C ON A.FAMILYFILES_ID=C.FAMILYFILES_ID  "
            + "    LEFT JOIN zeroy_userinfo D ON A.DOCTOR_ID = D.USER_ID  "
            + "    WHERE C.NAME <> '' AND  C.PERSON_ID=#{pid} ORDER BY A.TREATMENTTIME DESC")
    public List<HashMap<String, Object>> getPatientMedicalRecordsListByPersonId(@Param("pid") String pid);

    List<QuoteInterrogationOrderVO> getInquireUnpaidByWechatId(@Param("wechatId") String wechatId);


    //@Select("SELECT * FROM ( "
    //        + "			SELECT A.FAMILYFILES_ID,A.INTERROGATIONID,A.PERSON_ID,A.INTERROGATIONTITLE,A.INTERROGATIONQUESWER,A.INTERROGATIONPRICE,A.INTERROGATIONTIME,A.INTERROGATIONSTATE, "
    //        + "					A.DOCTORID,A.RECEIVETIME,A.INTERROGATIONTYPE,A.LOOKNUMBER,A.ORDER_NUMBER, A.M_TYPE,A.ISPJ,A.CONSULTATION_TIME,A.LASTDIAGNOSIS,A.WXID,A.REFERRALTYPE, B.NAME,B.SEX,B.BIRTHDAY,'本人' AS RELATIONSHIP,C.DOCTOR_NAME,C.DOCTOR_IMG,C.PROFESSIONAL_TITLE,D.ORGANIZATION_NAME,E.HUANXIN_ID, F.PICTURE AS ATTACHMENTIMAGE,G.PICTURE,A.TIMEOFONSET  "
    //        + "			FROM ZEROY_QUOTEINTERROGATION A  "
    //        + "				LEFT JOIN ZEROY_PERSON B ON A.PERSON_ID=B.PERSON_ID  "
    //        + "				LEFT JOIN ZEROY_DOCTOR C ON A.DOCTORID = C.DOCTOR_ID  "
    //        + "				LEFT JOIN zeroy_organization D ON C.DEPARTMENT_ID = D.ORGANIZATION_ID  "
    //        + "				LEFT JOIN zeroy_userinfo E ON E.HISID=C.DOCTOR_ID  "
    //        + "				left JOIN (select INTERROGATIONID,GROUP_CONCAT(PICTURE) AS PICTURE from zeroy_quoteinterrogationpicture Test where INTERROGATIONID = Test.INTERROGATIONID  AND PICTURETYPE=1 GROUP BY INTERROGATIONID ) F ON A.INTERROGATIONID=F.INTERROGATIONID "
    //        + "			   left JOIN (select INTERROGATIONID,GROUP_CONCAT(PICTURE) AS PICTURE from zeroy_quoteinterrogationpicture Test where INTERROGATIONID = Test.INTERROGATIONID  AND PICTURETYPE=2 GROUP BY INTERROGATIONID ) G ON A.INTERROGATIONID=G.INTERROGATIONID "
    //        + "			   LEFT JOIN ZEROY_FAMILYFILES H ON A.FAMILYFILES_ID=H.FAMILYFILES_ID  "
    //        + "			WHERE A.FAMILYFILES_ID IS NULL AND A.M_TYPE = 1 AND A.PERSON_ID=#{id}  AND A.INTERROGATIONSTATE = #{state} "
    //        + "			UNION ALL  "
    //        + "			SELECT A.FAMILYFILES_ID,A.INTERROGATIONID,A.PERSON_ID,A.INTERROGATIONTITLE,A.INTERROGATIONQUESWER,A.INTERROGATIONPRICE,A.INTERROGATIONTIME,A.INTERROGATIONSTATE, "
    //        + "				A.DOCTORID,A.RECEIVETIME,A.INTERROGATIONTYPE,A.LOOKNUMBER,A.ORDER_NUMBER, A.M_TYPE,A.ISPJ,A.CONSULTATION_TIME,A.LASTDIAGNOSIS,A.WXID,A.REFERRALTYPE, H.NAME,H.SEX,H.BIRTHDAY, H.RELATIONSHIP,C.DOCTOR_NAME,C.DOCTOR_IMG,C.PROFESSIONAL_TITLE,D.ORGANIZATION_NAME,E.HUANXIN_ID, F.PICTURE AS ATTACHMENTIMAGE,G.PICTURE,A.TIMEOFONSET  "
    //        + "			FROM ZEROY_QUOTEINTERROGATION A  "
    //        + "			LEFT JOIN ZEROY_PERSON B ON A.PERSON_ID=B.PERSON_ID  "
    //        + "			LEFT JOIN ZEROY_DOCTOR C ON A.DOCTORID = C.DOCTOR_ID  "
    //        + "			LEFT JOIN zeroy_organization D ON C.DEPARTMENT_ID = D.ORGANIZATION_ID  "
    //        + "			LEFT JOIN zeroy_userinfo E ON E.HISID=C.DOCTOR_ID  "
    //        + "			left JOIN (select INTERROGATIONID,GROUP_CONCAT(PICTURE) AS PICTURE from zeroy_quoteinterrogationpicture Test where INTERROGATIONID = Test.INTERROGATIONID  AND PICTURETYPE=1 GROUP BY INTERROGATIONID ) F ON A.INTERROGATIONID=F.INTERROGATIONID "
    //        + "			left JOIN (select INTERROGATIONID,GROUP_CONCAT(PICTURE) AS PICTURE from zeroy_quoteinterrogationpicture Test where INTERROGATIONID = Test.INTERROGATIONID  AND PICTURETYPE=2 GROUP BY INTERROGATIONID ) G ON A.INTERROGATIONID=G.INTERROGATIONID "
    //        + "			LEFT JOIN ZEROY_FAMILYFILES H ON A.FAMILYFILES_ID=H.FAMILYFILES_ID  "
    //        + "			WHERE A.FAMILYFILES_ID <> '' AND A.M_TYPE = 1 AND A.PERSON_ID=#{id}   AND A.INTERROGATIONSTATE = #{state} "
    //        + ") EE  "
    //        + "ORDER BY EE.INTERROGATIONTIME DESC ")
    //public List<HashMap<String, Object>> getInquiryByPersonIdAndStatus(@Param("id") String id, @Param("state") Integer state);


    @Select("SELECT PERSON_ID, REGISTERTIME, A.NAME, A.NATION_ID, SEX, IDCARDNO, BIRTHDAY, TELEPHONE,PASSWORD, MARITALSTATUS, OCCUPATION, BLOODTYPE, ANAPHYLAXIS, HISTORYOFHEREDITY, DISABILITY, WECHATID, UNITDID, NICKNAME, HXID, HX_PASSWORD, PHOTO, STATUES, REMARK, A.OPERATORID, OPERATINGTIME,YXUSERID,YXPASSWORD,YXSTATUS,B.NAME AS NATION "
            + " FROM ZEROY_PERSON A LEFT JOIN ZEROY_NATION B ON A.NATION_ID=B.NATION_ID "
            + " WHERE TELEPHONE=#{phone} AND PASSWORD=#{pwd}  AND A.sys_org_code=#{orgCode}")
    public List<HashMap<String, Object>> getPersonById(@Param("phone") String phone, @Param("pwd") String pwd,  @Param("orgCode") String orgCode);


    /**
     * 更新处方为支付完成
     *
     * @param id
     * @return
     */
    @Update("UPDATE zeroy_westernprescription SET M_STATUS=1,JYDH=#{transactionId},JYJE=#{totalFee},JYSJ=now() WHERE PRESCRIPTIONNUMBER =#{id}")
    public int updateCasePayOverWest(@Param("id") String id, @Param("transactionId") String transactionId, @Param("totalFee") String totalFee);

    /**
     * 更新处方为支付完成
     *
     * @param id
     * @return
     */
    @Update("UPDATE zeroy_centreprescription SET M_STATUS=1,JYDH=#{transactionId},JYJE=#{totalFee},JYSJ=now() WHERE PRESCRIPTIONNUMBER =#{id}")
    public int updateCasePayOverChina(@Param("id") String id, @Param("transactionId") String transactionId, @Param("totalFee") String totalFee);

    List<ZeroyDoctorTopVO> getMyDoctorById(@Param("wechatId") String wechatId);

    Person getPersonByOrderNo(@Param("orderNo") String orderNo);


    @Select("select id,create_time as createTime,name,id_card as idCard,telephone,id_card_type,birthday,sex,patient_telephone from ZEROY_familyfiles ${ew.customSqlSegment} ")
    List<Familyfiles> findListByNewPage(@Param("page") IPage<Familyfiles> page,
                                        @Param(Constants.WRAPPER) Wrapper<Familyfiles> wrapper);
}
