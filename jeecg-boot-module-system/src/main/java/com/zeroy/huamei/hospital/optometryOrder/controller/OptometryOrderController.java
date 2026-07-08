package com.zeroy.huamei.hospital.optometryOrder.controller;

import com.zeroy.huamei.hospital.optometry.service.OptometryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author MXF
 * @date 2023/12/26
 */
@RequestMapping("/optometryOrder")
@RestController
@Slf4j
@RequiredArgsConstructor
public class OptometryOrderController {
    private final OptometryService optometryService;
}
