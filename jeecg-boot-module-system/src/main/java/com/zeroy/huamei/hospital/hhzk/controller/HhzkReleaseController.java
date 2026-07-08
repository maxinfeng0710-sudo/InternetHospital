package com.zeroy.huamei.hospital.hhzk.controller;

import com.zeroy.huamei.common.huaweiyun.bos.template.HuaweiyunBOSTemplate;
import com.zeroy.huamei.hospital.hhzk.entity.HhzkRelease;
import com.zeroy.huamei.hospital.hhzk.service.HhzkReleaseService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.aspect.annotation.AutoLog;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

/**
 * @Author MXF
 * @Email **********@**
 * @since 2023/7/18
 */
@Api(tags = "浩瀚众康官网")
@RestController
@RequestMapping("/HhzkRelease")
public class HhzkReleaseController {

    @Autowired
    private HhzkReleaseService hhzkReleaseService;

    @Autowired
    private HuaweiyunBOSTemplate huaweiyunBOSTemplate;

    @AutoLog(value = "浩瀚众康官网发布信息")
    @ApiOperation(value = "浩瀚众康官网发布信息", notes = "浩瀚众康官网发布信息")
    @PostMapping
    public Result<?> uploadRelease(@RequestBody HhzkRelease hhzkRelease) {
        boolean saveRelease = hhzkReleaseService.isuploadRelease(hhzkRelease);
        if (saveRelease) {
            return Result.OK("发布成功");
        } else {
            return Result.error("发布失败");
        }
    }

    @AutoLog(value = "浩瀚众康官网发布信息上传图片")
    @ApiOperation(value = "浩瀚众康官网发布信息上传图片", notes = "浩瀚众康官网发布信息上传图片")
    @PostMapping("/uploadImg")
    public Result<String> uploadReleaseImg(@RequestParam("file") MultipartFile file) {
        String huaweixunbos = huaweiyunBOSTemplate.huaweixunbos(file);
        return Result.OK("上传成功",huaweixunbos);
    }

    @AutoLog(value = "浩瀚众康官网发布信息根据id具体查询某条信息")
    @ApiOperation(value = "浩瀚众康官网发布信息根据id具体查询某条信息", notes = "浩瀚众康官网发布信息根据id具体查询某条信息")
    @GetMapping("/{id}")
    public Result<?> getReleaseById(@PathVariable String id) {
        HhzkRelease hhzkRelease = hhzkReleaseService.getReleaseByUserId(id);
        if (hhzkRelease != null) {
            return Result.OK("查询成功",hhzkRelease);
        } else {

            return Result.error("查询失败");
        }
    }

    //@AutoLog(value = "浩瀚众康官网查询全部发布信息")
    //@ApiOperation(value = "浩瀚众康官网查询全部发布信息", notes = "浩瀚众康官网查询全部发布信息")
    //@GetMapping("/listReleaseAllPage")
    //public Result<?> listReleaseAllPage(){
    //    List<HhzkRelease> list = hhzkReleaseService.list();
    //    return Result.OK(list);
    //}
}
