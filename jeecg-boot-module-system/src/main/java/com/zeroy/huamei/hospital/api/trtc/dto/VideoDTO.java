package com.zeroy.huamei.hospital.api.trtc.dto;

import com.zeroy.huamei.hospital.api.trtc.dto.video.ComposeMediaCompleteEventDTO;
import lombok.Data;

@Data
public class VideoDTO {
    private String EventType;
    private ComposeMediaCompleteEventDTO ComposeMediaCompleteEvent;

}
