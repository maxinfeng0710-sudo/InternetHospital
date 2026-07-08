package com.zeroy.huamei.hospital.api.common.dto.yanxiaoyi.exam;

import lombok.Data;

/**
 * @author MXF
 * @date 2024/8/5
 */

@Data
public class EyeData {
    private EyelidData eyelidUp;
    private EyelidData eyelidDown;
    private String height;
    private String image;
    private int grade;
    private String video;
    private int count;
    private int noiseSideGrading;
    private int classSideGrading;
    private int rednessGrading;
    private int cornealStaining;
    private int stainingIndex;


}
