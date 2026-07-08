package com.zeroy.huamei.hospital.patient;

import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.http.Method;
import cn.hutool.json.JSONUtil;

import java.util.HashMap;
import java.util.Map;

/**
 * 互联网医院接口通用请求工具（JDK 1.8 + Hutool），GET / POST(表单) / POST(JSON) 都兼容。
 *
 * 各接口该用哪种发送方式，取决于服务端方法的参数注解：
 *   1) 参数无 @RequestBody（form 绑定）  ->  postForm（x-www-form-urlencoded）
 *      例：addFamily(FamilyfilesAddDTO dto, HttpServletRequest req)
 *   2) 参数带 @RequestBody（JSON 绑定）   ->  postJson（application/json）
 *      例：addQuoteInterrogation(@RequestBody XxxDTO dto)
 *   3) GET                               ->  get（参数走 query）
 *
 * 用报错快速判断用错了哪种：
 *   - 字段全是 null（不报错或后续 NPE）           -> 服务端是 form 绑定，应改用 postForm
 *   - HttpMediaTypeNotSupportedException
 *     'application/x-www-form-urlencoded' not supported
 *     且堆栈出现 RequestResponseBodyMethodProcessor -> 服务端是 @RequestBody，应改用 postJson
 *
 * 所有请求统一携带请求头 X-Access-Token。
 *
 * 依赖（Maven）：
 * <dependency>
 *     <groupId>cn.hutool</groupId>
 *     <artifactId>hutool-all</artifactId>
 *     <version>5.8.27</version>
 * </dependency>
 */
public class HospitalHttpUtil {

    private static final String BASE_URL = "https://app.hmhlwyy.com";
    private static final int TIMEOUT = 10000; // 10 秒

    // ⚠️ Token 会过期且是敏感凭证，正式项目从登录态/配置中心获取，不要硬编码或提交到仓库
    private static final String ACCESS_TOKEN = "patient-eyJ0eXAi" +
            "OiJKV1QiLCJhbGciOiJIUzI1NiJ9.eyJleHAiOjE3Nzk5NDkwMzIsInVzZXJuYW1lIjoib" +
            "3NOSGg1UnhMcVhBVVk2SmhVUXJFQ3pUaUVsMCJ9.1XtbJfIFsKtLDaKx5eONF_CVddvoBD7Yt6kn8-lw1rg";

    // ============== 便捷方法 ==============

    /** GET：参数拼到 URL query 上 */
    public static String get(String path, Map<String, Object> params) {
        return request(Method.GET, path, params, false);
    }

    /** POST 表单：application/x-www-form-urlencoded（服务端无 @RequestBody 时用） */
    public static String postForm(String path, Map<String, Object> params) {
        return request(Method.POST, path, params, false);
    }

    /** POST JSON：application/json（服务端带 @RequestBody 时用） */
    public static String postJson(String path, Map<String, Object> params) {
        return request(Method.POST, path, params, true);
    }

    // ============== 统一入口 ==============

    /**
     * @param method   GET / POST
     * @param path     接口路径，如 "/patient/addFamily"
     * @param params   参数
     * @param jsonBody true=参数转 JSON 放 body；false=参数走 form（GET 时即 query）
     * @return 响应体字符串
     */
    public static String request(Method method, String path,
                                 Map<String, Object> params, boolean jsonBody) {
        HttpRequest req = HttpRequest.of(BASE_URL + path)
                .method(method)
                .header("X-Access-Token", ACCESS_TOKEN)
                .timeout(TIMEOUT);

        if (params != null && !params.isEmpty()) {
            if (jsonBody) {
                req.header("Content-Type", "application/json")
                        .body(JSONUtil.toJsonStr(params));
            } else {
                // GET 自动拼 query；POST 走 application/x-www-form-urlencoded
                req.form(params);
            }
        }

        // HttpResponse 实现了 Closeable，try-with-resources 自动释放连接
        try (HttpResponse response = req.execute()) {
            if (!response.isOk()) {
                System.err.println("请求失败，状态码: " + response.getStatus()
                        + "，path: " + path + "，body: " + response.body());
            }
            return response.body();
        }
    }

    // ============== 调用示例 ==============
    public static void main(String[] args) {
        // 1) GET：获取患者信息
        Map<String, Object> getParams = new HashMap<>();
        getParams.put("personId", "1716643081803128834");
        getParams.put("isFromBusiness", false);
        //String patient = get("/patient/getPatientsById", getParams);
        //System.out.println("[GET 获取患者] " + patient);

        // 2) addFamily —— 服务端 form 绑定，用 postForm
        Map<String, Object> family = new HashMap<>();
        family.put("relationship", "本人");
        family.put("name", "齐英伟");
        family.put("idCard", "230123199511180634");
        family.put("telephone", "18511216783");
        family.put("idCardType", 1);   // 1-身份证；服务端会拆箱比较，不能为空
        family.put("sex", 1);          // 1-男；2-女
        family.put("isFromBusiness", false);
        // idCardType=1（身份证）时服务端用身份证算年龄，birthday 可不传；
        // 若 idCardType 非身份证，则必须传 birthday="yyyy-MM-dd"，否则算年龄会报错。
        // 若算出年龄 < 6 岁，需一并传监护人信息，否则返回 code=410：
        // family.put("supervisionIdCard", "监护人身份证号");
        // family.put("supervisionName", "监护人姓名");
        // family.put("supervisionPhone", "监护人手机号");
        //String addResult = postForm("/patient/addFamily", family);
        //System.out.println("[POST(表单) 添加患者] " + addResult);

        // 3) checkUserIdCard —— 实名认证
        Map<String, Object> xinxi = new HashMap<>();
        xinxi.put("cardNo", "230123199511180634");
        xinxi.put("name", "齐英伟");
        //String addResult = postJson("/common/checkUserIdCard", xinxi);
        //System.out.println("[实名认证] " + addResult);

        // 4) addQuoteInterrogation —— 服务端 @RequestBody，必须用 postJson（发表单会报 415）
        Map<String, Object> interrogation = new HashMap<>();
        interrogation.put("doctorId", "");                 // 医生ID，不能为空
        interrogation.put("familyfilesId", 2059528722033168385L); // 患者ID
        interrogation.put("interrogationQuestion", "近三天持续咳嗽伴低热");
        interrogation.put("interrogationType", 1);            // 1-图文；2-视频；3-电话
        interrogation.put("medicalHistory", "无慢性病史");
        interrogation.put("source", "");
        interrogation.put("thirdPartyId", "");
        //String quote = postJson("/patient/addQuoteInterrogation", interrogation);
        //System.out.println("[POST(JSON) 申请问诊] " + quote);

        // 5) 检查医生和患者是否在接诊中
        Map<String, Object> idCard = new HashMap<>();
        String addResult = get("/patient/checkWenZhen", idCard);
        System.out.println("[检查医生和患者是否在接诊中] " + addResult);
    }
}
