package com.zeroy.huamei.hospital.api.trtc.controller;

import com.alibaba.fastjson.JSONObject;
import com.zeroy.huamei.hospital.api.common.aop.annotation.RpcLog;
import com.zeroy.huamei.hospital.api.common.dto.ApiResult;
import com.zeroy.huamei.hospital.api.trtc.dto.RecordDTO;
import com.zeroy.huamei.hospital.messages.entity.Messages;
import com.zeroy.huamei.hospital.messages.service.IMessagesService;
import io.swagger.annotations.Api;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author jyc
 */
@Api(tags = "腾讯实时音视频回调")
@RestController
@AllArgsConstructor
@RequestMapping("/api/trtc")
@Slf4j
public class TrtcController {

    private final IMessagesService messagesService;

    /**
     * 录制视频回调
     */
    @RpcLog("录制视频回调")
    @PostMapping("/record")
    public ApiResult record(@RequestBody RecordDTO dto) {
        log.info("进入录制视频回调接口-------------------------");
        if (dto.getStream_id().indexOf("mix_") == 0) {
            log.info("混入视频回调：{}", JSONObject.toJSONString(dto));
            String messageId = dto.getStream_id().substring(4);
            Messages msg = messagesService.getById(messageId);
            if (msg == null) {
                return ApiResult.success();
            }
            JSONObject file = new JSONObject();
            file.put("fileId", dto.getFile_id());
            file.put("videoUrl", dto.getVideo_url());
            msg.setMessages(file.toJSONString());
            messagesService.updateById(msg);
        }
        return ApiResult.success();
    }

}
