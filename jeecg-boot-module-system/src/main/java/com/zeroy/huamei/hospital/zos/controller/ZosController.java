package com.zeroy.huamei.hospital.zos.controller;

import com.zeroy.huamei.common.ZosUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.api.vo.Result;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;


/**
 * @author MXF
 * @date 2025/5/19
 */
@RestController
@RequestMapping("/ZosController")
@Slf4j
@RequiredArgsConstructor
public class ZosController {

    @PostMapping(value = "/zosStorages")
    public Result<?> zosStorages(@RequestParam("file") MultipartFile[] files) {
        return ZosUtil.upload(files);
    }

    @PostMapping(value = "/zosStorage")
    public String zosStorage(@RequestParam("file") MultipartFile files) {
        return ZosUtil.upload(files);
    }

}
