package com.zeroy.huamei.hospital.rpc.webao;

import com.zeroy.huamei.hospital.codex.entity.CodexWeibaoTemp;
import com.zeroy.huamei.hospital.rpc.webao.dto.req.WeiBaoBaseDTO;
import com.zeroy.huamei.hospital.rpc.webao.dto.resp.WeiBaoSearchRespDTO;
import com.zeroy.huamei.hospital.rpc.webao.util.SignUtil;
import com.zeroy.huamei.hospital.rpc.webao.util.WeBaoAesUtil;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import cn.hutool.http.HttpUtil;
import cn.hutool.core.util.StrUtil;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;
import java.util.TreeMap;
import java.util.stream.Collectors;

public class WeiBaoPriceSearch {

    // 常量定义
    private static final String EXCEL_PATH = "E:\\桌面\\文件数据\\待查价格.xlsx";
    private static final int GENERIC_NAME_COLUMN = 0; // 假设通用名在第1列(索引0)
    private static final int PRICE_COLUMN = 8;
    private static final int GENERIC_NAME_COLUMN2 = 2;// 第9列(索引8)

    public static void main(String[] args) throws Exception {
        // 读取Excel文件
        try (Workbook workbook = new XSSFWorkbook(new FileInputStream(EXCEL_PATH))) {
            Sheet sheet = workbook.getSheetAt(0); // 获取第一个工作表

            // 遍历行，跳过表头行
            for (int rowNum = 1; rowNum <= sheet.getLastRowNum(); rowNum++) {
                Row row = sheet.getRow(rowNum);
                if (row == null) continue;

                // 获取通用名单元格
                Cell genericNameCell = row.getCell(GENERIC_NAME_COLUMN);
                if (genericNameCell == null) continue;

                // 获取通用名文本
                String keyword = getCellValue(genericNameCell);
                if (StrUtil.isBlank(keyword)) continue;

                System.out.println("处理药品: " + keyword);


                // 获取通用名单元格
                Cell genericNameCell2 = row.getCell(GENERIC_NAME_COLUMN2);
                if (genericNameCell2 == null) continue;

                // 获取通用名文本
                String keyword2 = getCellValue(genericNameCell2);
                if (StrUtil.isBlank(keyword2)) continue;

                System.out.println("处理药品: " + keyword);

                // 调用接口获取价格
                CodexWeibaoTemp result = callWeibaoApi(keyword,keyword2);

                // 将价格写入第9列
                if (result != null && result.getShowPrice() != null) {
                    Cell priceCell = row.createCell(PRICE_COLUMN);
                    // 正确处理BigDecimal类型，设置为数值型单元格
                    BigDecimal price = result.getShowPrice();
                    priceCell.setCellType(CellType.NUMERIC);
                    priceCell.setCellValue(price.doubleValue()); // 转换为double类型
                    System.out.println("更新价格: " + price);
                } else {
                    System.out.println("未找到价格信息");
                }
            }

            // 保存修改到Excel
            try (FileOutputStream fos = new FileOutputStream(EXCEL_PATH)) {
                workbook.write(fos);
            }
            System.out.println("价格更新完成！");
        } catch (IOException e) {
            e.printStackTrace();
            throw new Exception("处理Excel文件时发生错误", e);
        }
    }

    // 调用微保接口获取药品价格
    private static CodexWeibaoTemp callWeibaoApi(String keyword,String specs) throws Exception {
        WeiBaoBaseDTO req = new WeiBaoBaseDTO("3e0f3646737249408072200f57e44d33");
        String merchantId = "8";

        JSONObject param = new JSONObject();
        param.put("keyword", keyword);
        param.put("merchantId", merchantId);
        param.put("shopId", "205878");
        param.put("page", 0);
        param.put("pageSize", 10);

        String dataJson = param.toJSONString();
        String data = WeBaoAesUtil.encryptAes("6B32653A28DC7440E44245588A784D95", dataJson);

        TreeMap<String, Object> map = new TreeMap<>();
        map.put("appKey", req.getAppKey());
        map.put("timestamp", req.getTimestamp());
        map.put("data", data);

        String paramsString = SignUtil.getParamsString(map);
        String sign = SignUtil.sign(paramsString, "LuB86GDpg+AdUdyIEPNVmfum2hqC6Hlb4PjcNM2embQ=");
        req.setSign(sign);
        req.setData(data);

        System.out.println("请求参数: " + dataJson);
        String resp = HttpUtil.post("https://api.weibaokangjian.com/open/product/search/v1", req.toString());
        System.out.println("接口响应: " + resp);

        if (StrUtil.isBlank(resp) || !(JSON.parse(resp) instanceof JSONObject)) {
            System.err.println("调用微保搜药接口失败: " + resp);
            return null;
        }

        JSONObject response = JSON.parseObject(resp);
        if (response.getIntValue("code") != 200) {
            System.err.println("调用微保搜药接口失败: " + resp);
            return null;
        }

        JSONObject responseData = response.getJSONObject("data");
        JSONArray array = responseData.getJSONArray("list");

        if (array == null || array.isEmpty()) {
            System.out.println("未找到药品信息: " + keyword);
            return null;
        }

        // 解析列表并根据specs筛选
        List<WeiBaoSearchRespDTO> list = JSONArray.parseArray(array.toJSONString(), WeiBaoSearchRespDTO.class);
        List<CodexWeibaoTemp> result = list.stream()
                .map(CodexWeibaoTemp::new)
                // 筛选规格匹配的记录
                .filter(temp -> {
                    // 处理空值情况，避免空指针异常
                    if (temp.getSpecs() == null || specs == null) {
                        return false;
                    }
                    // 去除两边空格后比较，忽略前后空格差异
                    return temp.getSpecs().trim().equals(specs.trim());
                })
                .collect(Collectors.toList());

        // 如果有匹配的结果，返回第一个；否则返回null
        if (!result.isEmpty()) {
            System.out.println("找到匹配规格的药品: " + specs);
            return result.get(0);
        } else {
            System.out.println("未找到匹配规格[" + specs + "]的药品");
            return null;
        }
    }

    // 获取单元格的值
    private static String getCellValue(Cell cell) {
        if (cell == null) return "";

        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue().trim();
            case NUMERIC:
                if (DateUtil.isCellDateFormatted(cell)) {
                    return cell.getDateCellValue().toString();
                } else {
                    return String.valueOf(cell.getNumericCellValue()).trim();
                }
            case BOOLEAN:
                return String.valueOf(cell.getBooleanCellValue());
            case FORMULA:
                return cell.getCellFormula();
            default:
                return "";
        }
    }
}
