package com.zeroy.huamei.hospital.api.trtc.dto.video;

import lombok.Data;

@Data
public class ComposeMediaCompleteEventDTO {
    private String TaskId;
    private String Status;
    private String ErrCode;
    private String Message;
    private OutputDTO Output;
}
