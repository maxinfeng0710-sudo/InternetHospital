package com.zeroy.huamei.hospital.hhzk.controller;

import cn.hutool.core.util.RandomUtil;
import com.alibaba.fastjson.JSONObject;
import com.zeroy.huamei.hospital.guanWang.entity.GuanWangPayOrder;
import com.zeroy.huamei.hospital.guanWang.service.GuangWangPayService;
import com.zeroy.huamei.hospital.hhzk.Result.HhzkResult;
import com.zeroy.huamei.hospital.hhzk.entity.HhzkUser;
import com.zeroy.huamei.hospital.hhzk.service.HhzkUserService;
import com.zeroy.huamei.hospital.hhzk.vo.HhzkUserVo;
import com.zeroy.huamei.hospital.patient.dto.GuanWangDTO;
import com.zeroy.huamei.hospital.patient.service.WeChatPayService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.aspect.annotation.AutoLog;
import org.jeecg.common.util.MD5Util;
import org.jeecg.common.util.PasswordUtil;
import org.jeecg.common.util.RedisUtil;
import org.jeecg.common.util.encryption.AesEncryptUtil;
import org.jeecg.common.util.oConvertUtils;
import org.jeecg.modules.system.util.RandImageUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.lang.reflect.InvocationTargetException;
import java.util.Date;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * @Author MXF
 * @Email **********@**
 * @since 2023/7/14
 */
@Api(tags = "浩瀚众康官网")
@RestController
@RequestMapping("/HhztUser")
@Slf4j
public class HhzkUserController {
    @Autowired
    private HhzkUserService hhzkUserService;

    @Autowired
    private WeChatPayService payService;

    @Resource
    private RedisUtil redisUtil;

    @Value("${domainUrl}")
    private String guanwangPayHost;

    @Autowired
    private GuangWangPayService guangWangPayService;



    private static final String BASE_CHECK_CODES = "qwertyuiplkjhgfdsazxcvbnmQWERTYUPLKJHGFDSAZXCVBNM123456789";


    @AutoLog(value = "浩瀚众康官网用户注册")
    @ApiOperation(value = "浩瀚众康官网用户注册", notes = "浩瀚众康官网用户注册")
    @PostMapping
    public Result<?> userRegister(@RequestBody HhzkUserVo hhztUservo) throws InvocationTargetException, IllegalAccessException {
        Result<?> result = new Result<>();
        String realKey = MD5Util.MD5Encode("randomCode:" + hhztUservo.getSixCode(), "utf-8");
        Object checkCode = redisUtil.get(realKey);
        //当进入登录页时，有一定几率出现验证码错误 #1714
        if(!(checkCode instanceof JSONObject)) {
            result.error500("验证码错误");
            return result;
        }
        JSONObject redisCaptchaAndAesKey = (JSONObject) checkCode;
        String realCaptcha = redisCaptchaAndAesKey.getString("captcha");
        String aesKey = redisCaptchaAndAesKey.getString("key");
        String aesIv = redisCaptchaAndAesKey.getString("iv");
        String username =  AesEncryptUtil.desEncrypt(hhztUservo.getUsername(), aesKey, aesIv);
        hhztUservo.setUsername(username);
        String password = AesEncryptUtil.desEncrypt(hhztUservo.getPassword(), aesKey, aesIv);
//        正则校验密码强度
        String regex = "^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@$!%*?&.]).{8,}$";
        Pattern pattern = Pattern.compile(regex);
        Matcher matcher = pattern.matcher(password);
        if (!matcher.matches()){
            result.error500("密码需要至少8位，包含大小写字母、数字、特殊字符");
            return result;
        }
        hhztUservo.setPassword(password);

        HhzkUser user = hhzkUserService.findByUsername(hhztUservo.getUsername());
        HhzkUser hhzkUser = new HhzkUser();
        if (user != null) {
            result.error500("该用户名已经存在，请更换用户名");
            return result;
        } else {
            if (hhztUservo.getCode().equalsIgnoreCase(realCaptcha)) {
                String key = oConvertUtils.randomGen(8);
                String encrypt = PasswordUtil.encrypt(hhztUservo.getPassword(), hhztUservo.getUsername(), key);
                hhzkUser.setSalt(key);
                hhzkUser.setState(HhzkUser.STATE_WAITING);
                hhzkUser.setUsername(hhztUservo.getUsername());
                hhzkUser.setPassword(encrypt);
                hhzkUser.setCreatedTime(new Date());
                hhzkUser.setUpdatePassDate(new Date());
                hhzkUserService.save(hhzkUser);
                result.setMessage("提交成功，审核通过后可登录");
                result.setSuccess(true);
                return result;
            } else {
                result.error500("验证码错误，请重新输入");
                return result;
            }
        }
    }

    /**
     * 后台生成图形验证码 ：有效
     */
    @ApiOperation("获取验证码")
    @GetMapping
    public Result<JSONObject> randomImage() {
        HhzkResult res = new HhzkResult();
        try {
//            Four是图片验证码的4位随机数
            String codeImgFour = RandomUtil.randomString(BASE_CHECK_CODES, 4);
//            six是作为redis的key的6位随机数
            String codeSixBitRandom = RandomUtil.randomString(BASE_CHECK_CODES, 6);
            String lowerCaseCode = codeImgFour.toLowerCase();
            String realKey = MD5Util.MD5Encode("randomCode:" + codeSixBitRandom, "utf-8");
            JSONObject captchaAndAesKey = new JSONObject();
            captchaAndAesKey.put("captcha", lowerCaseCode);
            String aesKey = RandomUtil.randomString(16);
            String aesIv = RandomUtil.randomString(16);
            captchaAndAesKey.put("key", aesKey);
            captchaAndAesKey.put("iv", aesIv);
            redisUtil.set(realKey, captchaAndAesKey, 60);
            String base64 = RandImageUtil.generate(codeImgFour);
            JSONObject result = new JSONObject();
            result.put("key", aesKey);
            result.put("iv", aesIv);
            result.put("base64", base64);
            res.setResult(result);
            res.setSuccess(true);
            res.setAdditionalData(codeSixBitRandom);
        } catch (Exception e) {
            res.error500("获取验证码出错" + e.getMessage());
            e.printStackTrace();
        }
        return res;
    }

    @AutoLog(value = "浩瀚众康官网用户登录")
    @ApiOperation(value = "浩瀚众康官网用户登录", notes = "浩瀚众康官网用户登录")
    @PostMapping("/login")
    public Result<String> login(@RequestBody HhzkUserVo hhztUserVo) {
        Result<String> result = new Result<>();
        String realKey = MD5Util.MD5Encode("randomCode:" + hhztUserVo.getSixCode(), "utf-8");
        Object checkCode = redisUtil.get(realKey);
        //当进入登录页时，有一定几率出现验证码错误 #1714
        if(!(checkCode instanceof JSONObject)) {
            result.error500("验证码错误");
            return result;
        }
        JSONObject redisCaptchaAndAesKey = (JSONObject) checkCode;
        String realCaptcha = redisCaptchaAndAesKey.getString("captcha");
        String aesKey = redisCaptchaAndAesKey.getString("key");
        String aesIv = redisCaptchaAndAesKey.getString("iv");
        String code = hhztUserVo.getCode();
        if (StringUtils.isNotBlank(code)) {
            code = code.toLowerCase();
        }
        if (realCaptcha.equals(code)) {
            hhztUserVo.setUsername(AesEncryptUtil.desEncrypt(hhztUserVo.getUsername(), aesKey, aesIv));
            hhztUserVo.setPassword(AesEncryptUtil.desEncrypt(hhztUserVo.getPassword(), aesKey, aesIv));
            return hhzkUserService.isUserNameAndPassword(hhztUserVo);
        }
        return result.error500("验证码错误，请重试");
    }

    @AutoLog(value = "浩瀚众康官网用户修改密码")
    @ApiOperation(value = "浩瀚众康官网用户修改密码", notes = "浩瀚众康官网用户修改密码")
    @PostMapping("/updatePwd")
    public Result<?> updatePwd(@RequestBody HhzkUserVo hhztUservo){
        Result<?> result = new Result<>();
        String realKey = MD5Util.MD5Encode("randomCode:" + hhztUservo.getSixCode(), "utf-8");
        Object checkCode = redisUtil.get(realKey);
        //当进入登录页时，有一定几率出现验证码错误 #1714
        if(!(checkCode instanceof JSONObject)) {
            result.error500("验证码错误");
            return result;
        }
        JSONObject redisCaptchaAndAesKey = (JSONObject) checkCode;
        String realCaptcha = redisCaptchaAndAesKey.getString("captcha");
        String aesKey = redisCaptchaAndAesKey.getString("key");
        String aesIv = redisCaptchaAndAesKey.getString("iv");
        String username =  AesEncryptUtil.desEncrypt(hhztUservo.getUsername(), aesKey, aesIv);
        hhztUservo.setUsername(username);
        String password = AesEncryptUtil.desEncrypt(hhztUservo.getPassword(), aesKey, aesIv);
//        正则校验密码强度
        String regex = "^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@$!%*?&.]).{8,}$";
        Pattern pattern = Pattern.compile(regex);
        Matcher matcher = pattern.matcher(password);
        if (!matcher.matches()){
            result.error500("密码需要至少8位，包含大小写字母、数字、特殊字符");
            return result;
        }
        hhztUservo.setPassword(password);

        HhzkUser hhzkUser = hhzkUserService.findByUsername(hhztUservo.getUsername());
        if (hhzkUser != null) {
            if (hhztUservo.getCode().equalsIgnoreCase(realCaptcha)) {
                String key = oConvertUtils.randomGen(8);
                String encrypt = PasswordUtil.encrypt(hhztUservo.getPassword(), hhztUservo.getUsername(), key);
                hhzkUser.setSalt(key);
                hhzkUser.setPassword(encrypt);
                hhzkUser.setUpdatePassDate(new Date());
                hhzkUserService.updateById(hhzkUser);
                result.setMessage("修改成功");
                result.setSuccess(true);
                return result;
            } else {
                result.error500("验证码错误，请重新输入");
                return result;
            }
        } else {
            result.error500("未找到该用户名账号，请重新输入");
            return result;
        }
    }

    @AutoLog(value = "浩瀚众康官网用户登录-查询药品权限")
    @ApiOperation(value = "浩瀚众康官网用户登录-查询药品权限", notes = "浩瀚众康官网用户登录-查询药品权限")
    @PostMapping("/loginDrugPermissions")
    public Result<String> loginDrugPermissions(@RequestBody HhzkUserVo hhztUserVo) {
        return hhzkUserService.loginDrugPermissions(hhztUserVo);
    }

    /**
     * 创建互联网医院官网微信订单给客户端
     */
    @PostMapping("/createGuanWangOrder")
    public Result<?> createGuanWangOrder(@RequestBody @Validated GuanWangDTO dto, HttpServletRequest request){
        GuanWangPayOrder order = new GuanWangPayOrder();
        order.setStatus(0);
        order.setPayTime(new Date());
        order.setPayMoney(dto.getPayAmount());
        order.setUserId(dto.getUsername());
        order.setCreateTime(new Date());
        guangWangPayService.save(order);
        Object createOrderResult = payService.createGuanWangOrder(dto,order,request);
        log.info("统一下单的生成的参数:{}", createOrderResult);
        JSONObject jsonObject = JSONObject.parseObject(JSONObject.toJSONString(createOrderResult));
        jsonObject.put("outTradeNo", order.getId().toString());
        String codeUrl = jsonObject.getString("codeUrl");
        return Result.OK(codeUrl);
    }
}
