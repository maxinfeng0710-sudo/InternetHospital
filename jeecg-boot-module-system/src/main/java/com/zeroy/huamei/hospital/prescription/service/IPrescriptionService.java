package com.zeroy.huamei.hospital.prescription.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.zeroy.huamei.hospital.order.entity.HuameiOrder;
import com.zeroy.huamei.hospital.patient.dto.JumpCustomerServiceDTO;
import com.zeroy.huamei.hospital.prescription.dto.PrescriptionDTO;
import com.zeroy.huamei.hospital.prescription.entity.Prescription;
import com.zeroy.huamei.hospital.prescription.query.PrescriptionQuery;
import com.zeroy.huamei.hospital.prescription.vo.PrescriptionListAllVO;
import com.zeroy.huamei.hospital.prescription.vo.PrescriptionListVO;
import com.zeroy.huamei.shop.entity.ShopOrder;

import java.util.List;

/**
 * @Description: 西药处方明细
 * @Author: zeroy-cloud
 * @Date:   2021-07-12
 * @Version: V1.0
 */
public interface IPrescriptionService extends IService<Prescription> {

    List<Prescription> getByOutpatientNumber(String outpatientNumber);

    /**
     * 查询已经收到药且没有核销的处方。
     * @return
     */
    List<Prescription> listMedicalReceiveAndNotVerification();

    void dispensingStatus(Long prescriptionId, int status);

    PrescriptionDTO getPrescription(Long id);

    IPage<Prescription> getCaseList(Page<Prescription> page, PrescriptionQuery query);

    List<Prescription> getPrescriptionByInterrogationId(Long interrogationId);

    IPage<PrescriptionListVO> queryPage(PrescriptionQuery query, Page<PrescriptionListVO> page);

    IPage<PrescriptionListVO> queryQianBaiSuiPageList(PrescriptionQuery query, Page<PrescriptionListVO> page);

    List<PrescriptionListVO> queryList(PrescriptionQuery query);

    void reduceCodexStock(Long prescriptionId);

    boolean stockEnough(HuameiOrder order);

    IPage<PrescriptionListAllVO> listAll(PrescriptionQuery query, Page<PrescriptionListAllVO> page);

    boolean reimbursementEnough(ShopOrder order);

    boolean reimbursementEnough(HuameiOrder order);

    JumpCustomerServiceDTO getJumpCustomerService(String prescriptionID);
}
