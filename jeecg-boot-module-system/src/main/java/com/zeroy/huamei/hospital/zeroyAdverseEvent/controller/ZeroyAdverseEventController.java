package com.zeroy.huamei.hospital.zeroyAdverseEvent.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zeroy.huamei.hospital.inter.service.HealthCommissionBaseService;
import com.zeroy.huamei.hospital.zeroyAdverseEvent.entity.ZeroyAdverseEvent;
import com.zeroy.huamei.hospital.zeroyAdverseEvent.service.IZeroyAdverseEventService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.aspect.annotation.AutoLog;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Date;

/**
* @Description: 不良记录表
* @Author: zeroy-cloud
* @Date:   2024-10-15
* @Version: V1.0
*/
@Api(tags="不良记录")
@RestController
@RequestMapping("/zeroyAdverseEvent/zeroyAdverseEvent")
@Slf4j
@RequiredArgsConstructor
public class ZeroyAdverseEventController {

   private final IZeroyAdverseEventService zeroyAdverseEventService;

    @Autowired
    private HealthCommissionBaseService healthCommissionBaseService;

   /**
    * 分页列表查询
    *
    * @param zeroyAdverseEvent
    * @param pageNo
    * @return
    */
   @AutoLog(value = "不良记录-分页列表查询")
   @ApiOperation(value="不良记录-分页列表查询", notes="不良记录-分页列表查询")
   @GetMapping(value = "/list")
   public Result<?> queryPageList(ZeroyAdverseEvent zeroyAdverseEvent,
                                  @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
                                  @RequestParam(name="pageSize", defaultValue="10") Integer pageSize) {
       QueryWrapper<ZeroyAdverseEvent> queryWrapper = new QueryWrapper<>();
       queryWrapper.orderByDesc("report_date");
       Page<ZeroyAdverseEvent> page = new Page<>(pageNo, pageSize);
       IPage<ZeroyAdverseEvent> pageList = zeroyAdverseEventService.page(page, queryWrapper);
       return Result.OK(pageList);
   }

   /**
    *   添加
    * @param zeroyAdverseEvent
    * @return
    */
   @AutoLog(value = "不良记录-添加")
   @ApiOperation(value="不良记录-添加", notes="不良记录-添加")
   @PostMapping(value = "/add")
   public Result<?> add(@RequestBody ZeroyAdverseEvent zeroyAdverseEvent) {
       zeroyAdverseEvent.setUploadTime(new Date());
       zeroyAdverseEvent.setReportDate(new Date());
       zeroyAdverseEventService.save(zeroyAdverseEvent);
       /**报送监管*/
       healthCommissionBaseService.pushMedicalDispute(zeroyAdverseEvent);
       return Result.OK("添加成功！");
   }

   /**
    * 通过id查询
    *
    * @param id
    * @return
    */
   @AutoLog(value = "不良记录-通过id查询")
   @ApiOperation(value="不良记录-通过id查询", notes="不良记录-通过id查询")
   @GetMapping(value = "/queryById")
   public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
       ZeroyAdverseEvent zeroyAdverseEvent = zeroyAdverseEventService.getById(id);
       if(zeroyAdverseEvent==null) {
           return Result.error("未找到对应数据");
       }
       return Result.OK(zeroyAdverseEvent);
   }
}
