package com.zeroy.huamei.hospital.doctor.mapper;


import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.zeroy.huamei.hospital.doctor.query.DoctorListQuery;
import com.zeroy.huamei.hospital.doctor.vo.DoctorDetailVO;
import com.zeroy.huamei.hospital.doctor.vo.InquiryInfoVO;
import com.zeroy.huamei.hospital.doctor.vo.StatisticsVO;
import com.zeroy.huamei.hospital.prescription.vo.PrescriptionCardVO;
import com.zeroy.huamei.hospital.quoteinterrogation.vo.QuoteInterrogationDoctorCardVO;
import com.zeroy.huamei.hospital.zeroyDoctor.entity.ZeroyDoctor;
import com.zeroy.huamei.hospital.zeroyDoctor.vo.ZeroyDoctorDetailVO;
import com.zeroy.huamei.hospital.zeroyDoctor.vo.ZeroyDoctorLoginVO;
import com.zeroy.huamei.hospital.zeroyDoctor.vo.ZeroyDoctorTopVO;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

/**
 * 医生端相关数据处理
 *
 * @author zeroy
 */
@SuppressWarnings("rawtypes")
public interface DoctorMapper extends BaseMapper<ZeroyDoctor> {

    DoctorDetailVO getDoctorDetails(@Param("phone") String phone);

    List<PrescriptionCardVO> getCaseUnreviewedList(@Param("status") Integer status,
                                                   @Param("doctorId") Long doctorId,
                                                   @Param("sources") List<String> sources);


    List<PrescriptionCardVO> getCaseUnreviewedViewList(IPage pageHelper,
                                                       @Param("status") Integer status,
                                                   @Param("doctorId") Long doctorId);



    List<PrescriptionCardVO> getCaseList(IPage pageHelper,@Param("phone") String phone);

    StatisticsVO getAllStatusByDoctor(@Param("id") Long id,
                                      @Param("startTime") Date startTime,
                                      @Param("endTime") Date endTime,
                                      @Param("isGp") Boolean isGp,
                                      @Param("sources") List<String> sources);

    ZeroyDoctorLoginVO getDoctorByPhone(@Param("phone") String phone,@Param("orgCode") String orgCode);

    ZeroyDoctorLoginVO getDoctorByPhoneOrAccount(@Param("phone") String phone);

    List<QuoteInterrogationDoctorCardVO> getInquriesList(IPage pageHelper,
                                                         @Param("id") Long id,
                                                         @Param("type") Integer type,
                                                         @Param("isGp") Boolean isGp,
                                                         @Param("sources") List<String> sources);

    List<QuoteInterrogationDoctorCardVO> getInquries(@Param("id") Long id,
                                                     @Param("interrogationId") String interrogationId,
                                                     @Param("isGp") Boolean isGp);

    Integer countDrugInChinesePrescription(@Param("prescriptionNumber") String prescriptionNumber,
                                           @Param("drugId") String drugId);

    /**
     * 更新中处方中单味药材用量
     */
    int updateChinesePrescription(@Param("prescriptionNnumber") String prescriptionNnumber,
                                  @Param("drugId") String drugId,
                                  @Param("secondaryDose") String secondaryDose);


    Integer getChineseCaseSortNumber(@Param("number") String number);

    InquiryInfoVO getInquiryInfoById(@Param("id") Long id);

    List<ZeroyDoctorTopVO> getTopDoctorList(@Param("hospitalId")Long hospitalId);

    List<ZeroyDoctorTopVO> searchDoctorList(@Param("hospitalId")Long hospitalId,
                                            @Param("search")String search);

    List<ZeroyDoctorTopVO> listDoctors(@Param("query")DoctorListQuery query);

    ZeroyDoctorDetailVO getDoctorDetail(@Param("id") Long id);
}
