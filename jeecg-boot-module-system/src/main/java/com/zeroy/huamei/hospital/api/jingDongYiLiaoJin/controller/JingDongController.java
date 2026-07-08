package com.zeroy.huamei.hospital.api.jingDongYiLiaoJin.controller;

import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import com.zeroy.huamei.hospital.api.common.aop.annotation.Limit;
import com.zeroy.huamei.hospital.api.common.aop.annotation.RpcLog;
import com.zeroy.huamei.hospital.api.jingDongYiLiaoJin.resp.ApiJDResult;
import com.zeroy.huamei.hospital.api.jingDongYiLiaoJin.resp.ApiJDXiangQingResult;
import com.zeroy.huamei.hospital.codex.service.ICodexJingDongWzService;
import com.zeroy.huamei.hospital.im.service.IMService;
import com.zeroy.huamei.hospital.im.vo.IMMessageVO;
import com.zeroy.huamei.hospital.patient.service.PatientService;
import io.swagger.annotations.Api;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.system.vo.DictModel;
import org.jeecg.common.util.encryption.AesEncryptUtil;
import org.jeecg.modules.system.service.ISysDictService;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * @author qyw
 */
@Api(tags = "京东API接口")
@RestController
@AllArgsConstructor
@RequestMapping("/api/jingdong")
@Slf4j
public class JingDongController {

    private final ICodexJingDongWzService iCodexJingDongWzService;
    private final PatientService patientService;
    private final IMService imService;
    private final ISysDictService sysDictService;



/*    public static void main(String[] args) {
        String str ="{\n" +
                "  \"telephone\": \"18555555555\",\n" +
                "  \"relationship\": \"1\",\n" +
                "  \"name\": \"齐英伟\",\n" +
                "  \"idCard\": \"230123199511180634\",\n" +
                "  \"idCardType\": 1,\n" +
                "  \"sex\": 1,\n" +
                "  \"suggest\": \"健康建议123123123132123\",\n" +

                "  \"mainStatement\": \"主诉\",\n" +
                "  \"historyOfPresentIllness\": \"现病史\",\n" +
                "  \"renalIssues\": \"无\",\n" +
                "  \"allergyHistory\": \"无\",\n" +

                "  \"birthday\": \"1995-11-18\",\n" +
                "  \"pharmaceuticals\": [\n" +
                "    {\n" +
                "      \"code\": \"123456\",\n" +
                "      \"customNo\": \"A123\",\n" +
                "      \"chineseName\": \"感冒灵\",\n" +
                "      \"generalName\": \"对乙酰氨基酚\",\n" +
                "      \"medicalPotionType\": \"片剂\",\n" +
                "      \"spec\": \"10片/盒\",\n" +
                "      \"consumptionUnit\": \"片\",\n" +
                "      \"packingUnit\": \"盒\",\n" +
                "      \"needColdStorage\": \"0\",\n" +
                "      \"needRefrigeratedStorage\": \"0\",\n" +
                "      \"isPrescription\": \"1\",\n" +
                "      \"isChineseMedicine\": \"0\",\n" +
                "      \"productArea\": \"北京制药厂\",\n" +
                "      \"approvalNumber\": \"国药准字Z20210001\",\n" +
                "      \"stock\": 100,\n" +
                "      \"price\": 15.50,\n" +
                "      \"wayTo\": \"口服\",\n" +
                "      \"useFrequency\": \"一天一次\",\n" +
                "      \"eachDose\": 3,\n" +
                "      \"days\": 2,\n" +
                "      \"isRestrictedGradeAntibiotics\": \"0\"\n" +
                "    }\n" +
                "  ],\n" +
                "  \"diagnosis\": [\n" +
                "    \"高血压\",\n" +
                "    \"糖尿病\"\n" +
                "  ],\n" +
                "  \"diagnosisCode\": [\n" +
                "    \"I10\",\n" +
                "    \"E11\"\n" +
                "  ]\n" +
                "}\n";
        String json= OpenApiAES.encode(str);
        System.out.printf(json);

    }*/
    /**
     * 问诊数据同步
     */
    @RpcLog("问诊数据")
    @PostMapping("/interviewData")
    @Limit(key = "interviewData", permitsPerSecond = 10, timeout = 1000 , msg = "当前排队人数较多，请稍后再试！")
    public ApiJDResult interviewData(@RequestBody String data) throws Exception {
        log.info("问诊数据-------------------------");
        log.info("splJdDataDTO：{}", data);
        int ongoingCountUtmost = 3;
        List<DictModel> ls = sysDictService.queryDictItemsByCode("ongoing_count");
        if(ls.size() > 0){
            DictModel dictModel = ls.get(0);
            ongoingCountUtmost = Integer.parseInt(dictModel.getValue());
        }
        return iCodexJingDongWzService.interviewData(data,ongoingCountUtmost);
    }


    @RpcLog("查询问诊详情接口")
    @PostMapping("/consultationDetails")
    public ApiJDXiangQingResult consultationDetails(@RequestBody String data)  {
        log.info("查询问诊详情接口-------------------------");
        log.info("consultationDetails：{}", data);
        return iCodexJingDongWzService.consultationDetails(data);
    }


    public static void main(String[] args) throws InterruptedException {
        // 创建固定线程池，模拟10个并发请求
        ExecutorService executor = Executors.newFixedThreadPool(10);

        String url = "http://192.168.110.37:8080/jeecg-boot/api/jingdong/interviewData"; // 改成你的实际接口地址

        for (int i = 1; i <= 3; i++) {
            final int index = i;
            executor.submit(() -> {
                try {
                    // 构造请求数据，可以根据你的接口定义结构调整
                    String json = "{\"channelNo\":\"15169933848182811\",\"data\":{\"skuList\":[{\"diseaseName\":\"多梦\",\"skuName\":\"[名草] 柏子养心丸 9g*10丸/盒\",\"unit\":\"盒\",\"genericName\":\"柏子养心丸\",\"authorizedNo\":\"国药准字Z13021708\",\"skuType\":1,\"skuId\":\"100116067484\",\"skuNum\":5,\"spec\":\"9g*10丸\",\"manufacturer\":\"北京御生堂集团石家庄制药有限公司\"}],\"buyUrl\":\"https://laputa.jd.com/bbcShop/ShoppingMall/directFillOrder?bbcShopId=134203404976282&directBillingType=8&yjgyParam=\",\"patientInfo\":{\"patientName\":\"3de404aa089eaf50322aa0719720d887\",\"idCardType\":1,\"idCardNo\":\"648fe78fab1baec0fe1772d0db12b4e02322a7321b69f3515861f4862587727c\",\"sex\":2},\"userId\":\"a2df4f24b8da68a2aba4c485a9aad9e2\",\"chiefComplaint\":\"多梦；需开药：柏子养心丸。我确认线下已确诊此疾病并使用过该药，且无过敏史、无相关禁忌症和不良反应。\"},\"requestId\":\"b390ad3c-c103-41f5-a828-6e258bedd0c3\",\"sign\":\"1a016d0968231ce7b1f6506539cb3c86cb7fda67d08c9c16f7ff2b5e97293f05\",\"timestamp\":1744837936746}";

                    // 使用 Hutool 的 Http 工具类进行 POST 请求
                    HttpResponse response = HttpRequest.post(url)
                            .body(json)
                            .header("Content-Type", "application/json")
                            .timeout(150000)
                            .execute();

                    System.out.println("第 " + index + " 个请求响应：" + response.body());
                } catch (Exception e) {
                    System.err.println("第 " + index + " 个请求异常：" + e.getMessage());
                    e.printStackTrace();
                }
            });
        }
        // 优雅关闭线程池
        executor.shutdown();
        executor.awaitTermination(30, TimeUnit.SECONDS);
        System.out.println("所有请求已完成。");
    }

    /**获取用户的问诊单列表**/
    @GetMapping("/getMyInquiries")
    public Result<?> getMyInquiries(@RequestParam(name="id",required=true) String id){
        log.info("获取用户的问诊单列表-------------------------");
        log.info("getMyInquiries：{}", id);
        return patientService.getJDMyInquiries(AesEncryptUtil.encrypt("JDWZ" + id));
    }

    /**获取用户详情的问诊单**/
    @GetMapping("/getMyInquiriesAndWeiZhen")
    public Result<?> getMyInquiriesAndWeiZhen(@RequestParam(name="diagId",required=true) String diagId){
        log.info("获取用户详情的问诊单-------------------------");
        log.info("getMyInquiriesAndWeiZhen：{}", diagId);
        return patientService.getMyInquiriesAndWeiZhen(diagId);
    }

    @GetMapping(value = "/getMessages/{id}")
    public Result<List<IMMessageVO>> getMessages(@PathVariable("id") String id) {
        log.info("getMessages:" + id);
        List<IMMessageVO> list = imService.getIMMessagesByOutpatientNumber(id);
        return Result.OK(list);
    }

    @GetMapping(value = "/getTypeByInterrogationId")
    public Result<?> getTypeByInterrogationId(@RequestParam(value = "id")Long id) {
        return patientService.getTypeByInterrogationId(id);
    }


    @GetMapping(value = "/loginParam")
    public Result<?> loginParam(@RequestParam(value = "loginParam")String loginParam) {
        return iCodexJingDongWzService.loginParam(loginParam);
    }

}
