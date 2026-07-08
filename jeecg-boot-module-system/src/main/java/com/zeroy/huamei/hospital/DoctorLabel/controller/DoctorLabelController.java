package com.zeroy.huamei.hospital.DoctorLabel.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zeroy.huamei.hospital.DoctorLabel.entity.DoctorLabel;
import com.zeroy.huamei.hospital.DoctorLabel.service.IDoctorLabelService;
import com.zeroy.huamei.hospital.zeroyUserinfo.entity.ZeroyUserinfo;
import com.zeroy.huamei.hospital.zeroyUserinfo.service.IZeroyUserinfoService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.aspect.annotation.AutoLog;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
* @Description: 医院机构表
* @Author: zeroy-cloud
* @Date:   2021-07-02
* @Version: V1.0
*/
@Api(tags="医院机构表")
@RestController
@RequestMapping("/doctorLabel")
@Slf4j
@RequiredArgsConstructor
public class DoctorLabelController {

   private final IDoctorLabelService iDoctorLabelService;

   private final IZeroyUserinfoService zeroyUserinfoService;

   /**
    * 分页列表查询
    *
    * @param pageNo
    * @param pageSize
    * @return
    */
   @AutoLog(value = "医生标签表-分页列表查询")
   @ApiOperation(value="医生标签表-分页列表查询", notes="医生标签表-分页列表查询")
   @GetMapping(value = "/list")
   public Result<?> queryPageList(@RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
                                  @RequestParam(name="pageSize", defaultValue="10") Integer pageSize) {
       QueryWrapper<DoctorLabel> queryWrapper = new QueryWrapper<>();
       Page<DoctorLabel> page = new Page<>(pageNo, pageSize);
       IPage<DoctorLabel> pageList = iDoctorLabelService.page(page, queryWrapper);
       return Result.OK(pageList);
   }

   /**
    *   添加
    *
    * @param doctorLabel
    * @return
    */
   @AutoLog(value = "医生标签表-添加")
   @ApiOperation(value="医生标签表-添加", notes="医生标签表-添加")
   @PostMapping(value = "/add")
   public Result<?> add(@RequestBody DoctorLabel doctorLabel) {
       iDoctorLabelService.save(doctorLabel);
       return Result.OK("添加成功！");
   }

   /**
    *  编辑
    *
    * @param doctorLabel
    * @return
    */
   @AutoLog(value = "医生标签表-编辑")
   @ApiOperation(value="医生标签表-编辑", notes="医生标签表-编辑")
   @PutMapping(value = "/edit")
   public Result<?> edit(@RequestBody DoctorLabel doctorLabel) {
       iDoctorLabelService.updateById(doctorLabel);
       return Result.OK("编辑成功!");
   }

   /**
    *   通过id删除
    *
    * @param id
    * @return
    */
   @AutoLog(value = "医生标签表-通过id删除")
   @ApiOperation(value="医生标签表-通过id删除", notes="医生标签表-通过id删除")
   @DeleteMapping(value = "/delete")
   public Result<?> delete(@RequestParam(name="id",required=true) String id) {
       List<ZeroyUserinfo> list = zeroyUserinfoService.list(new LambdaQueryWrapper<>(ZeroyUserinfo.class)
               .in(ZeroyUserinfo::getLabel, id));
       if(list.size() > 0){
           return Result.error("删除失败，已有医生关联!");
       }
       iDoctorLabelService.removeById(id);
       return Result.OK("删除成功!");
   }

}
