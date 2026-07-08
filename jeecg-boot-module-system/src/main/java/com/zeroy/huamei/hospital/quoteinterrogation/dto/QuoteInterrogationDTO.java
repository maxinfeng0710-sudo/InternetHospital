package com.zeroy.huamei.hospital.quoteinterrogation.dto;

import com.zeroy.huamei.hospital.familyfiles.entity.Familyfiles;
import com.zeroy.huamei.hospital.familyfiles.vo.FamilyfilesVO;
import com.zeroy.huamei.hospital.quoteinterrogation.entity.QuoteInterrogation;
import com.zeroy.huamei.hospital.quoteinterrogation.entity.QuoteInterrogationPicture;
import lombok.Data;

import java.io.Serializable;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @Descrtion: 问诊
 * @Author: lty
 * @Date: 2023-03-09
 */
@Data
public class QuoteInterrogationDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    // 就诊人ID
    private Long familyfilesId;

    private FamilyfilesVO patient;
    // 病史
    private String medicalHistory;
    // 病情描述
    private String interrogationQuestion;
    // 附件图片
    private List<String> photo;
    // 问诊类型
    private Integer interrogationType;
    // 接诊医生
    private Long doctorId;
    // 业务系统卡号
    private String businessCardNumber;
    // 业务系统用户ID
    private String businessUserId;

    private String source;
    private String thirdPartyId;

    private int ongoingCountUtmost;

    public QuoteInterrogationDTO(){}

    public QuoteInterrogationDTO(QuoteInterrogation quoteInterrogation,
                                 List<QuoteInterrogationPicture> list,
                                 Familyfiles familyfiles){
        this.interrogationQuestion = quoteInterrogation.getInterrogationQuestion();
        this.patient = new FamilyfilesVO(familyfiles);
        this.medicalHistory = quoteInterrogation.getMedicalHistory();
        this.photo = list.stream().map(QuoteInterrogationPicture::getPicture).collect(Collectors.toList());
    }


}
