package com.zeroy.huamei.hospital.yanXiaoYiPerson.dto;

import com.zeroy.huamei.hospital.yanXiaoYiPerson.vo.OphthalmologyVO;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * @author MXF
 * @date 2024/8/12
 */
@Data
public class ReportListDTO {
    private String personId;
    private String name;
    private String uId;

    private List<OphthalmologyVO> personList;

    public ReportListDTO (){
        this.personList = new ArrayList<>();
    }
}
