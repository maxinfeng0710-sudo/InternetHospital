package com.zeroy.huamei.hospital.hhzk.service.impl;

import cn.hutool.core.date.DateUtil;
import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zeroy.huamei.hospital.guanWang.entity.GuanWangPayOrder;
import com.zeroy.huamei.hospital.guanWang.service.GuangWangPayService;
import com.zeroy.huamei.hospital.hhzk.Result.HhzkResult;
import com.zeroy.huamei.hospital.hhzk.entity.HhzkUser;
import com.zeroy.huamei.hospital.hhzk.mapper.HhzkUserMapper;
import com.zeroy.huamei.hospital.hhzk.service.HhzkUserService;
import com.zeroy.huamei.hospital.hhzk.vo.HhzkUserVo;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.constant.CommonConstant;
import org.jeecg.common.system.util.JwtUtil;
import org.jeecg.common.util.PasswordUtil;
import org.jeecg.common.util.RedisUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;

/**
 * @Author MXF
 * @Email **********@**
 * @since 2023/7/14
 */
@Service
@DS("hmService")
public class HhzkUserServiceImpl extends ServiceImpl<HhzkUserMapper, HhzkUser> implements HhzkUserService {

    @Resource
    private RedisUtil redisUtil;

    @Autowired
    private GuangWangPayService guangWangPayService;

    @Override
    public HhzkUser findByUsername(String username) {
        QueryWrapper<HhzkUser> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("username", username);
        HhzkUser user = baseMapper.selectOne(queryWrapper);
        return user;
    }



    private String saveToken(HhzkUserVo hhztUserVo) {
        // 生成token
        String token = JwtUtil.sign(hhztUserVo.getUsername(), hhztUserVo.getPassword());
        String redisTokenName = token;
        token = "hhzk-" + token;
        redisUtil.set(CommonConstant.PREFIX_USER_TOKEN + redisTokenName, token);
        // 设置超时时间
        redisUtil.expire(CommonConstant.PREFIX_USER_TOKEN + redisTokenName, 180 * 10);
        return token;
    }

    @Override
    public Result<String> isUserNameAndPassword(HhzkUserVo hhztUserVo) {
        HhzkResult result = new HhzkResult();
        String userState = baseMapper.getUserState(hhztUserVo.getUsername());
        HhzkUser hhzkUser = this.getOne(new LambdaQueryWrapper<HhzkUser>()
                .eq(HhzkUser::getUsername, hhztUserVo.getUsername()));
        if (hhzkUser==null){
            result.setMessage("用户名或密码错误");
            result.setCode(500);
            result.setSuccess(false);
            return result;
        }
        long day = DateUtil.betweenDay(hhzkUser.getUpdatePassDate(), new Date(), true);
        String freezeKey = "freeze:" + hhztUserVo.getUsername();
        int times = 1;
        if (redisUtil.hasKey(freezeKey)) {
            times = (int)redisUtil.get(freezeKey);
            if (times >= 3) {
                result.error500("账号已冻结");
                return result;
            }
            times ++;
        }
        if (day >= 180){
            result.setMessage("密码已过期，请修改密码");
            result.setCode(500);
            result.setSuccess(false);
            return result;
        }
        hhzkUser.getUpdatePassDate();
        if (userState==null){
            result.setMessage("用户名或密码错误");
            result.setCode(500);
            result.setSuccess(false);
            return result;
        }else {
            switch (userState) {
                case "0":
                    result.setMessage("账号待审核");
                    result.setCode(500);
                    result.setSuccess(false);
                    return result;
                case "1":
//                根据用户名查出对应的密码盐
                    String userSalt = baseMapper.getUserSalt(hhztUserVo.getUsername());
//                根据密码盐破解出密码进行验证
                    String decrypt = PasswordUtil.encrypt(hhztUserVo.getPassword(), hhztUserVo.getUsername(), userSalt);
                    QueryWrapper<HhzkUser> queryWrapper = new QueryWrapper<>();
                    queryWrapper.eq("username", hhztUserVo.getUsername());
                    queryWrapper.eq("password", decrypt);
                    Integer hhztUserCount = baseMapper.selectCount(queryWrapper);
                    if (hhztUserCount >= 1) {
                        String token = saveToken(hhztUserVo);
                        result.setDrugPermissions(hhzkUser.getDrugPermissions() != null ? hhzkUser.getDrugPermissions() : 0);
                        result.setMessage("登录成功");
                        result.setResult(token);
                        result.setSuccess(true);
                        result.setAdditionalData(hhztUserVo.getUsername());
                        return result;
                    } else {
                        redisUtil.set(freezeKey, times , 60 * 10);
                        result.setMessage("用户名或密码错误");
                        result.setCode(500);
                        result.setSuccess(false);
                        return result;
                    }
                default:
                    result.setMessage("账号申请已被拒绝");
                    result.setCode(500);
                    result.setSuccess(false);
                    return result;
            }
        }
    }

    @Override
    public void isUserUpdateState(HhzkUser hhzkUser) {
        int update = baseMapper.updateById(hhzkUser);

    }

    @Override
    public Result<String> loginDrugPermissions(HhzkUserVo hhztUserVo) {
        LocalDateTime oneYearAgo = LocalDateTime.now().minusYears(1);
        List<GuanWangPayOrder> guanWangPayOrders = guangWangPayService.list(
                new LambdaQueryWrapper<GuanWangPayOrder>()
                        .eq(GuanWangPayOrder::getUserId, hhztUserVo.getUsername())
                        .eq(GuanWangPayOrder::getStatus, 1)
        );
        HhzkResult result = new HhzkResult();
        if(guanWangPayOrders.size() > 0){
            for (GuanWangPayOrder order : guanWangPayOrders) {
                Date payTime = order.getPayTime();
                if (payTime != null) {
                    LocalDateTime orderPayTime = payTime.toInstant()
                            .atZone(ZoneId.systemDefault())
                            .toLocalDateTime();
                    if (orderPayTime.isAfter(oneYearAgo)) {
                        result.setDrugPermissions(1);
                        break;
                    } else {
                        result.setDrugPermissions(0);
                    }
                }
            }
        } else {
            result.setDrugPermissions(0);
        }
        return result;
    }

}
