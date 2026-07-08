package com.zeroy.huamei.hospital.medicationReminder.controller;

import com.zeroy.huamei.hospital.rpc.business.service.IBusinessSystemClient;
import com.zeroy.huamei.hospital.medicationReminder.dto.MedicationReminderDTO;
import com.zeroy.huamei.hospital.medicationReminder.entity.MedicationReminder;
import com.zeroy.huamei.hospital.medicationReminder.service.IMedicationReminderService;
import com.zeroy.huamei.hospital.medicationReminder.validateGroup.AddGroup;
import com.zeroy.huamei.hospital.medicationReminder.validateGroup.UpdateGroup;
import com.zeroy.huamei.hospital.person.entity.Person;
import com.zeroy.huamei.hospital.person.service.IPersonService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.aspect.annotation.AutoLog;
import org.jeecg.common.system.util.JwtUtil;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

/**
 * @Description: 用药提醒
 * @Date: 2024-01-16
 */
@Api(tags = "用药提醒")
@RestController
@RequestMapping("/medicationReminder")
@Slf4j
@RequiredArgsConstructor
public class MedicationReminderController {

    private final IMedicationReminderService medicationReminderService;
    private final IBusinessSystemClient businessSystemClient;
    private final IPersonService personService;

    /**
     * 添加
     */
    @AutoLog(value = "用药提醒-添加")
    @ApiOperation(value = "用药提醒-添加", notes = "用药提醒-添加")
    @PostMapping
    public Result<?> add(@Validated(AddGroup.class) @RequestBody MedicationReminderDTO dto, HttpServletRequest req) {
        Person person = getPerson(req);
        medicationReminderService.add(dto, person.getId());
        return Result.OK("添加成功！");
    }

    /**
     * 编辑
     */
    @AutoLog(value = "用药提醒-编辑")
    @ApiOperation(value = "用药提醒-编辑", notes = "用药提醒-编辑")
    @PutMapping
    public Result<?> edit(@Validated(UpdateGroup.class) @RequestBody MedicationReminderDTO dto, HttpServletRequest req) {
        Person person = getPerson(req);
        medicationReminderService.edit(dto, person.getId());
        return Result.OK("添加成功！");
    }

    /**
     * 通过id删除
     */
    @AutoLog(value = "用药提醒-通过id删除")
    @ApiOperation(value = "用药提醒-通过id删除", notes = "用药提醒-通过id删除")
    @DeleteMapping(value = "/{id}")
    public Result<?> delete(@PathVariable("id") Integer id, HttpServletRequest req) {
        Person person = getPerson(req);
        MedicationReminder medicationReminder = medicationReminderService.getById(id);
        if (!medicationReminder.getPersonId().equals(person.getId())) {
            return Result.error("不可操作该数据！");
        }
        medicationReminderService.removeById(id);
        businessSystemClient.mingyaMedicationReminder(medicationReminder, 2);
        return Result.OK("删除成功!");
    }

    /**
     * 通过id查询
     */
    @AutoLog(value = "用药提醒-通过id查询")
    @ApiOperation(value = "用药提醒-通过id查询", notes = "用药提醒-通过id查询")
    @GetMapping(value = "/{id}")
    public Result<?> queryById(@PathVariable("id") Integer id, HttpServletRequest req) {
        Person person = getPerson(req);
        return Result.OK(medicationReminderService.queryById(id, person.getId()));
    }

    /**
     * 列表查询
     */
    @AutoLog(value = "用药提醒-列表查询")
    @ApiOperation(value = "用药提醒-列表查询", notes = "用药提醒-列表查询")
    @GetMapping("/list")
    public Result<?> list(HttpServletRequest req) {
        Person person = getPerson(req);
        return Result.OK(medicationReminderService.listByPersonId(person.getId()));
    }

    private Person getPerson(HttpServletRequest req) {
        String wechatId = JwtUtil.getUserNameByToken(req);
        return personService.getByOpenId(wechatId);
    }
}
