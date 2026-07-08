package com.zeroy.huamei.hospital.yanXiaoYiPerson.dto;

import com.zeroy.huamei.hospital.yanXiaoYiPerson.vo.OphthalmologyVO;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * @author MXF
 * @date 2024/8/6
 */
@Data
public class OphthalmologyDTO {
    /**
     * 未审核数据
     */
    private List<OphthalmologyVO> pendingReviewUser;
    /**
     * 已审核数据
     */
    private List<OphthalmologyVO> reviewUser;

    public OphthalmologyDTO(){
        this.pendingReviewUser = new ArrayList<>();
        this.reviewUser = new ArrayList<>();
    }
}
