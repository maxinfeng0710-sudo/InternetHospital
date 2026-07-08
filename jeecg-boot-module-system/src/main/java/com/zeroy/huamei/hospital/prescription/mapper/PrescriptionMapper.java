package com.zeroy.huamei.hospital.prescription.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zeroy.huamei.hospital.patient.dto.JumpCustomerServiceDTO;
import com.zeroy.huamei.hospital.prescription.dto.PrescriptionDTO;
import com.zeroy.huamei.hospital.prescription.entity.Prescription;
import com.zeroy.huamei.hospital.prescription.query.PrescriptionQuery;
import com.zeroy.huamei.hospital.prescription.vo.PrescriptionListAllVO;
import com.zeroy.huamei.hospital.prescription.vo.PrescriptionListVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @Description: 西药处方明细
 * @Author: zeroy-cloud
 * @Date:   2021-07-12
 * @Version: V1.0
 */
public interface PrescriptionMapper extends BaseMapper<Prescription> {

	//List<Prescription> findListByNewPage(@Param("page") IPage<Prescription> page,
    //                                     @Param(Constants.WRAPPER) Wrapper<Prescription> wrapper);

    List<Prescription> listMedicalReceiveAndNotVerification();

    void changeDispensingStatus(@Param("prescriptionId") Long prescriptionId,
                                @Param("expressStatus") int expressStatus);

    PrescriptionDTO getPrescription(@Param("id") Long id);

    List<Prescription> getByOutpatientNumber(@Param("outpatientNumber")String outpatientNumber);

    List<Prescription> getCaseList(@Param("page")IPage<Prescription> page,
                                   @Param("query") PrescriptionQuery query);

    List<PrescriptionListVO> queryPageList(@Param("page")Page<PrescriptionListVO> page,
                                           @Param("query")PrescriptionQuery query);

    List<PrescriptionListVO> queryQianBaiSuiPageList(@Param("page")Page<PrescriptionListVO> page,
                                           @Param("query")PrescriptionQuery query);

    List<PrescriptionListAllVO> listAll(@Param("page")Page<PrescriptionListAllVO> page,
                                     @Param("query")PrescriptionQuery query);

    JumpCustomerServiceDTO getJumpCustomerService(@Param("prescriptionID") String prescriptionID);
}
