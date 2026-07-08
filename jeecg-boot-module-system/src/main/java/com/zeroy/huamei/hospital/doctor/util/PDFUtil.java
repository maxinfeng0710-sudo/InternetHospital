package com.zeroy.huamei.hospital.doctor.util;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.itextpdf.text.Font;
import com.itextpdf.text.Rectangle;
import com.itextpdf.text.*;
import com.itextpdf.text.pdf.BaseFont;
import com.itextpdf.text.pdf.PdfWriter;
import com.itextpdf.text.pdf.draw.LineSeparator;
import com.zeroy.huamei.common.ZosUtil;
import com.zeroy.huamei.hospital.doctor.dto.ChinesePrescriptionDTO;
import com.zeroy.huamei.hospital.doctor.util.pdf.DiagonalLineSeparator;
import com.zeroy.huamei.hospital.familyfiles.entity.Familyfiles;
import com.zeroy.huamei.hospital.medicalRecord.entity.MedicalRecord;
import com.zeroy.huamei.hospital.prescription.dto.PrescriptionFileDTO;
import com.zeroy.huamei.hospital.prescription.dto.WesternPrescriptionItemDTO;
import com.zeroy.huamei.hospital.prescription.entity.ChinesePrescriptionItem;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.fileupload.FileItem;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.rendering.PDFRenderer;
import org.apache.tomcat.util.http.fileupload.disk.DiskFileItem;
import org.jeecg.common.util.encryption.AesEncryptUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;
import sun.misc.BASE64Decoder;
import sun.misc.BASE64Encoder;

import javax.annotation.PostConstruct;
import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.math.BigDecimal;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.UUID;

@Slf4j
@Component
public class PDFUtil {

    public static String FILE_PATH = null;
    public static String DOWNLOAD_URL = null;
    public static final String PRESCRIPTION_PACKAGE = "prescription";
    private static final String MEDICAL_FILE_PACKAGE = "medicalFile";

    @Value("${jeecg.path.upload}")
    private String uploadPath;

    @Value("${shanghai.ca.download}")
    private String downloadUrl;

    @PostConstruct
    public void init() {
        FILE_PATH = uploadPath;
        DOWNLOAD_URL = downloadUrl;
    }


    // 定义全局的字体静态变量
    private static Font font_10;
    private static Font font_4;
    private static Font font_4_color;
    private static Font font_6;
    private static Font font_7;
    private static Font font_7_bold;

    static {
        try {
            BaseFont bfChinese = BaseFont.createFont("STSong-Light", "UniGB-UCS2-H", BaseFont.NOT_EMBEDDED);
            //BaseFont bfNumber = BaseFont.createFont(BaseFont.COURIER,BaseFont.WINANSI, BaseFont.NOT_EMBEDDED);
            font_10 = new Font(bfChinese, 20, Font.BOLD);
            font_4 = new Font(bfChinese, 8, Font.UNDEFINED);
            font_4_color = new Font(bfChinese, 8, Font.UNDEFINED,new BaseColor(169, 169, 169));
            font_6 = new Font(bfChinese, 12, Font.UNDEFINED);
            font_7 = new Font(bfChinese, 14, Font.NORMAL);
            font_7_bold = new Font(bfChinese, 14, Font.BOLD);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    public static String createMedicalFile(MedicalRecord medicalRecord, Familyfiles familyfiles) throws Exception {
        // 1.新建document对象
        Document document = new Document(PageSize.B5);// 建立一个Document对象
        document.setPageCount(1);//设置生成pdf页数
        // 2.建立一个书写器(Writer)与document对象关联
        String fileName = FILE_PATH + File.separator + MEDICAL_FILE_PACKAGE + File.separator + medicalRecord.getOutpatientNo() + ".pdf";
        File file = new File(fileName);
        file.setReadable(true);
        file.createNewFile();
        PdfWriter.getInstance(document, new FileOutputStream(file));
        // 3.打开文档
        document.open();
        //4.生成PDF
        generateMedicalFilePDF(document, medicalRecord, familyfiles);
        // 5.关闭文档
        document.close();
        return MEDICAL_FILE_PACKAGE + File.separator + medicalRecord.getOutpatientNo() + ".pdf";
    }

    private static void generateMedicalFilePDF(Document document, MedicalRecord medicalRecord, Familyfiles familyfiles) throws DocumentException {
        Paragraph paragraph1 = new Paragraph("日期：" + DateUtil.format(medicalRecord.getCreateTime(), "yyyy-MM-dd"), font_6);
        paragraph1.setAlignment(0); //设置文字居中 0靠左 1，居中 2，靠右
        paragraph1.setIndentationLeft(10); //设置左缩进
        paragraph1.setSpacingBefore(0f); //设置段落上空白
        paragraph1.setSpacingAfter(10f); //设置段落下空白

        Paragraph paragraph2 = new Paragraph();
        paragraph2.setAlignment(1); //设置文字居中 0靠左 1，居中 2，靠右
        paragraph2.setSpacingBefore(15f); //设置段落上空白
        paragraph2.setSpacingAfter(5f); //设置段落下空白

        Paragraph paragraph3 = new Paragraph();
        paragraph3.setAlignment(0); //设置文字居中 0靠左 1，居中 2，靠右
        paragraph3.setSpacingBefore(0f); //设置段落上空白
        paragraph3.setSpacingAfter(5f); //设置段落下空白

        Paragraph paragraph4 = new Paragraph();
        paragraph4.setAlignment(0); //设置文字居中 0靠左 1，居中 2，靠右
        paragraph4.setSpacingBefore(0f); //设置段落上空白
        paragraph4.setSpacingAfter(5f); //设置段落下空白

        Paragraph paragraph5 = new Paragraph();
        paragraph5.setAlignment(0); //设置文字居中 0靠左 1，居中 2，靠右
        paragraph5.setSpacingBefore(0f); //设置段落上空白
        paragraph5.setSpacingAfter(10f); //设置段落下空白

        Paragraph grayLine = new Paragraph();
        grayLine.setIndentationLeft(50);
        grayLine.setIndentationRight(50);
        LineSeparator line = new LineSeparator();
        line.setLineColor(new BaseColor(192, 192, 192));
        grayLine.add(new Chunk(line));

        Chunk title = new Chunk("银川浩瀚众康互联网医院 电子病历", font_10);
        paragraph2.add(title);
        paragraph2.add(grayLine);

        Paragraph paragraph3_0 = new Paragraph(getStr("费别：自费", 50) + "门诊病历号："+medicalRecord.getOutpatientNo(), font_7);
        paragraph3_0.setIndentationLeft(10);
        paragraph3_0.setSpacingBefore(5f); //设置段落上空白
        paragraph3_0.setSpacingAfter(4f); //设置段落下空白
        Paragraph paragraph3_1 = new Paragraph(getStr("姓名：" + familyfiles.getName(), 40)
                + getStr("性别：" + familyfiles.obtainSexStr(), 30)
                + "年龄：" + familyfiles.obtainAge(), font_7);
        paragraph3_1.setIndentationLeft(10);
        paragraph3_1.setSpacingBefore(4f); //设置段落上空白
        paragraph3_1.setSpacingAfter(4f); //设置段落下空白
        String idCard = "";
        if(StringUtils.isNotBlank(familyfiles.getIdCard())){
            idCard = AesEncryptUtil.desEncrypt(familyfiles.getIdCard());
        }
        Paragraph paragraph3_3 = new Paragraph("证件号：" + idCard, font_7);
        paragraph3_3.setIndentationLeft(10);
        paragraph3_3.setSpacingBefore(4f); //设置段落上空白
        paragraph3_3.setSpacingAfter(4f); //设置段落下空白
        Paragraph paragraph3_2 = new Paragraph("科室：" + medicalRecord.getTreatmentDepartment(), font_7);
        paragraph3_2.setIndentationLeft(10);
        paragraph3_2.setSpacingBefore(4f); //设置段落上空白
        paragraph3_2.setSpacingAfter(4f); //设置段落下空白

        Paragraph paragraph3_4 = new Paragraph("诊断：" + getStrOrNone(medicalRecord.getDiagnosis()), font_7);
        paragraph3_4.setIndentationLeft(10);
        paragraph3_4.setSpacingBefore(5f); //设置段落上空白
        paragraph3_4.setSpacingAfter(4f); //设置段落下空白

        paragraph3.add(paragraph3_0);
        paragraph3.add(paragraph3_1);
        paragraph3.add(paragraph3_3);
        paragraph3.add(paragraph3_2);
        paragraph3.add(paragraph3_4);
        paragraph3.add(grayLine);

        Paragraph paragraph4_0_1 = null;
        if (StrUtil.isNotBlank(medicalRecord.getSyndromeType())) {
            paragraph4_0_1 = new Paragraph("证型：" + getStrOrNone(medicalRecord.getSyndromeType()), font_7);
            paragraph4_0_1.setIndentationLeft(10);
            paragraph4_0_1.setSpacingBefore(5f); //设置段落上空白
            paragraph4_0_1.setSpacingAfter(4f); //设置段落下空白
        }
        Paragraph paragraph4_1 = new Paragraph("主诉：" + getStrOrNone(medicalRecord.getMainStatement()), font_7);
        paragraph4_1.setIndentationLeft(10);
        paragraph4_1.setSpacingBefore(4f); //设置段落上空白
        paragraph4_1.setSpacingAfter(4f); //设置段落下空白
        Paragraph paragraph4_2 = new Paragraph("现病史：" + getStrOrNone(medicalRecord.getHistoryOfPresentIllness()), font_7);
        paragraph4_2.setIndentationLeft(10);
        paragraph4_2.setSpacingBefore(4f); //设置段落上空白
        paragraph4_2.setSpacingAfter(4f); //设置段落下空白
        Paragraph paragraph4_3 = new Paragraph("既往史：" + getStrOrNone(medicalRecord.getPastHistory()), font_7);
        paragraph4_3.setIndentationLeft(10);
        paragraph4_3.setSpacingBefore(4f); //设置段落上空白
        paragraph4_3.setSpacingAfter(4f); //设置段落下空白
        Paragraph paragraph4_4 = new Paragraph("家族史：" + getStrOrNone(medicalRecord.getFamilyHistory()), font_7);
        paragraph4_4.setIndentationLeft(10);
        paragraph4_4.setSpacingBefore(4f); //设置段落上空白
        paragraph4_4.setSpacingAfter(4f); //设置段落下空白
        Paragraph paragraph4_5 = new Paragraph("过敏史：" + getStrOrNone(medicalRecord.getAllergyHistory()), font_7);
        paragraph4_5.setIndentationLeft(10);
        paragraph4_5.setSpacingBefore(4f); //设置段落上空白
        paragraph4_5.setSpacingAfter(4f); //设置段落下空白
        Paragraph paragraph4_6 = new Paragraph("体格检查：" + getStrOrNone(medicalRecord.getMedicalExamination()), font_7);
        paragraph4_6.setIndentationLeft(10);
        paragraph4_6.setSpacingBefore(4f); //设置段落上空白
        paragraph4_6.setSpacingAfter(4f); //设置段落下空白
        Paragraph paragraph4_7 = new Paragraph("辅助检查：" + getStrOrNone(medicalRecord.getAuxiliaryExamination()), font_7);
        paragraph4_7.setIndentationLeft(10);
        paragraph4_7.setSpacingBefore(4f); //设置段落上空白
        paragraph4_7.setSpacingAfter(4f); //设置段落下空白
        Paragraph paragraph4_8 = new Paragraph("诊疗建议：" + getStrOrNone(medicalRecord.getSuggest()), font_7);
        paragraph4_8.setIndentationLeft(10);
        paragraph4_8.setSpacingBefore(4f); //设置段落上空白
        paragraph4_8.setSpacingAfter(4f); //设置段落下空白

        if (paragraph4_0_1 != null) {
            paragraph4.add(paragraph4_0_1);
        }
        paragraph4.add(paragraph4_1);
        paragraph4.add(paragraph4_2);
        paragraph4.add(paragraph4_3);
        paragraph4.add(paragraph4_4);
        paragraph4.add(paragraph4_5);
        paragraph4.add(paragraph4_6);
        paragraph4.add(paragraph4_7);
        paragraph4.add(paragraph4_8);
        paragraph4.add(grayLine);

        Paragraph paragraph5_1 = new Paragraph(getStr("医师：", 50) , font_7);
        paragraph5_1.setIndentationLeft(10);
        paragraph5_1.setSpacingBefore(5f); //设置段落上空白
        paragraph5_1.setSpacingAfter(0f); //设置段落下空白

        paragraph5.add(paragraph5_1);

        document.add(paragraph1);
        document.add(paragraph2);
        document.add(paragraph3);
        document.add(paragraph4);
        document.add(paragraph5);
    }

    private static String getStrOrNone(String txt){
        if(StrUtil.isBlank(txt)){
            return "暂无";
        }
        return txt;
    }

//    public static String createWesternPrescriptionFile(PrescriptionFileDTO<WesternPrescriptionItemDTO> prescription) throws Exception {
//        String uuid = UUID.randomUUID().toString();
//        // 1.新建document对象
//        Rectangle customSize = new Rectangle(PageSize.B5.getWidth(), PageSize.B5.getHeight() + 80);
//        Document document = new Document(customSize);
//        document.setPageCount(1);//设置生成pdf页数
//        // 2.建立一个书写器(Writer)与document对象关联
//        String fileName = FILE_PATH + File.separator + PRESCRIPTION_PACKAGE + File.separator + prescription.getInterrogation().getOutpatientNo() + uuid + ".pdf";
//        File file = new File(fileName);
//        file.setReadable(true);
//        file.createNewFile();
//        PdfWriter.getInstance(document, new FileOutputStream(file));
//        // 3.打开文档
//        document.open();
//        //4.生成PDF
//        generatePrescriptionPDF(document, prescription);
//        // 5.关闭文档
//        document.close();
//        return PRESCRIPTION_PACKAGE + File.separator + prescription.getInterrogation().getOutpatientNo() + uuid + ".pdf";
//    }

    public static MultipartFile createWesternPrescriptionMultipartFile(PrescriptionFileDTO<WesternPrescriptionItemDTO> prescription) throws Exception {
        String uuid = UUID.randomUUID().toString();
        // 1. 创建临时文件
        String tempFileName = FILE_PATH + File.separator + PRESCRIPTION_PACKAGE + File.separator + prescription.getInterrogation().getOutpatientNo() + uuid + ".pdf";
        File tempFile = new File(tempFileName);
        tempFile.setReadable(true);
        tempFile.createNewFile();

        try {
            // 2. 生成PDF到临时文件
            createWesternPrescriptionFileToPath(prescription, tempFileName);

            // 3. 读取临时文件内容到字节数组
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            FileInputStream fileInputStream = new FileInputStream(tempFile);
            byte[] buffer = new byte[8192];
            int bytesRead;
            while ((bytesRead = fileInputStream.read(buffer)) != -1) {
                outputStream.write(buffer, 0, bytesRead);
            }
            byte[] pdfBytes = outputStream.toByteArray();

            // 4. 创建 MultipartFile 对象
            String originalFilename = prescription.getInterrogation().getOutpatientNo() + uuid + ".pdf";
            MultipartFile multipartFile = new MockMultipartFile(
                    "file",
                    originalFilename,
                    "application/pdf",
                    pdfBytes
            );

            return multipartFile;
        } finally {
            // 5. 删除临时文件
            if (tempFile.exists()) {
                tempFile.delete();
            }
        }
    }

    // 辅助方法：将西药处方PDF生成到指定路径
    private static void createWesternPrescriptionFileToPath(PrescriptionFileDTO<WesternPrescriptionItemDTO> prescription, String filePath) throws Exception {
        // 1.新建document对象
        Rectangle customSize = new Rectangle(PageSize.B5.getWidth(), PageSize.B5.getHeight() + 80);
        Document document = new Document(customSize);
        document.setPageCount(1);
        // 2.建立一个书写器(Writer)与document对象关联
        File file = new File(filePath);
        PdfWriter.getInstance(document, new FileOutputStream(file));
        // 3.打开文档
        document.open();
        //4.生成PDF
        generatePrescriptionPDF(document, prescription);
        // 5.关闭文档
        document.close();
    }

//    public static String createChinesePrescriptionFile(PrescriptionFileDTO<ChinesePrescriptionDTO> prescription) throws Exception {
//        String uuid = UUID.randomUUID().toString();
//        // 1.新建document对象
//        Document document = new Document(PageSize.B5);// 建立一个Document对象
//        document.setPageCount(1);//设置生成pdf页数
//        // 2.建立一个书写器(Writer)与document对象关联
//        String fileName = FILE_PATH + File.separator + PRESCRIPTION_PACKAGE + File.separator + prescription.getInterrogation().getOutpatientNo() + uuid + ".pdf";
//        File file = new File(fileName);
//        file.setReadable(true);
//        file.createNewFile();
//        PdfWriter.getInstance(document, new FileOutputStream(file));
//        // 3.打开文档
//        document.open();
//        //4.生成PDF
//        generateChinesePrescriptionPDF(document, prescription);
//        // 5.关闭文档
//        document.close();
//        return "https://app.hmhlwyy.com/downPrescription/" +  prescription.getInterrogation().getOutpatientNo() + uuid + ".pdf";
//    }

    private static void createChinesePrescriptionFileToPath(PrescriptionFileDTO<ChinesePrescriptionDTO> prescription, String filePath) throws Exception {
        // 1.新建document对象
        Document document = new Document(PageSize.B5);// 建立一个Document对象
        document.setPageCount(1);//设置生成pdf页数
        // 2.建立一个书写器(Writer)与document对象关联
        File file = new File(filePath);
        file.setReadable(true);
        file.getParentFile().mkdirs();
        file.createNewFile();
        PdfWriter.getInstance(document, new FileOutputStream(file));
        // 3.打开文档
        document.open();
        //4.生成PDF
        generateChinesePrescriptionPDF(document, prescription);
        // 5.关闭文档
        document.close();
    }

    public static MultipartFile createChinesePrescriptionMultipartFile(PrescriptionFileDTO<ChinesePrescriptionDTO> prescription) throws Exception {
        String uuid = UUID.randomUUID().toString();
        // 1. 创建临时文件
        String tempFileName = FILE_PATH + File.separator + PRESCRIPTION_PACKAGE + File.separator + prescription.getInterrogation().getOutpatientNo() + uuid + ".pdf";
        File tempFile = new File(tempFileName);
        tempFile.setReadable(true);
        tempFile.createNewFile();

        try {
            // 2. 生成PDF到临时文件
            createChinesePrescriptionFileToPath(prescription,tempFile.getAbsolutePath());

            // 3. 读取临时文件内容到字节数组
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            FileInputStream fileInputStream = new FileInputStream(tempFile);
            byte[] buffer = new byte[8192];
            int bytesRead;
            while ((bytesRead = fileInputStream.read(buffer)) != -1) {
                outputStream.write(buffer, 0, bytesRead);
            }
            byte[] pdfBytes = outputStream.toByteArray();

            // 4. 创建 MultipartFile 对象
            String originalFilename = prescription.getInterrogation().getOutpatientNo() + uuid + ".pdf";
            MultipartFile multipartFile = new MockMultipartFile(
                    "file",
                    originalFilename,
                    "application/pdf",
                    pdfBytes
            );

            return multipartFile;
        } finally {
            // 5. 删除临时文件
            if (tempFile.exists()) {
                tempFile.delete();
            }
        }
    }

    public static void generateChinesePrescriptionPDF(Document document, PrescriptionFileDTO<ChinesePrescriptionDTO> prescription) throws Exception {
        Paragraph paragraph1 = new Paragraph(getStr("处方单号：" + prescription.getId(), 40) + getStr("日期：" + DateUtil.format(prescription.getCreateTime(), "yyyy-MM-dd"), 40) + "处方3日内有效", font_6);
        paragraph1.setAlignment(0); //设置文字居中 0靠左 1，居中 2，靠右
        paragraph1.setIndentationLeft(10); //设置左缩进
        paragraph1.setSpacingBefore(0f); //设置段落上空白
        paragraph1.setSpacingAfter(10f); //设置段落下空白

        Paragraph paragraph2 = new Paragraph();
        paragraph2.setAlignment(1); //设置文字居中 0靠左 1，居中 2，靠右
        paragraph2.setSpacingBefore(15f); //设置段落上空白
        paragraph2.setSpacingAfter(5f); //设置段落下空白

        Paragraph paragraph3 = new Paragraph();
        paragraph3.setAlignment(0); //设置文字居中 0靠左 1，居中 2，靠右
        paragraph3.setSpacingBefore(0f); //设置段落上空白
        paragraph3.setSpacingAfter(5f); //设置段落下空白

        Paragraph paragraph4 = new Paragraph();
        paragraph4.setAlignment(0); //设置文字居中 0靠左 1，居中 2，靠右
        paragraph4.setSpacingBefore(0f); //设置段落上空白
        paragraph4.setSpacingAfter(10f); //设置段落下空白

        Paragraph paragraph5 = new Paragraph();
        paragraph5.setAlignment(0); //设置文字居中 0靠左 1，居中 2，靠右
        paragraph5.setSpacingBefore(0f); //设置段落上空白
        paragraph5.setSpacingAfter(10f); //设置段落下空白

        Paragraph grayLine = new Paragraph();
        grayLine.setIndentationLeft(50);
        grayLine.setIndentationRight(50);
        LineSeparator line = new LineSeparator();
        line.setLineColor(new BaseColor(192, 192, 192));
        grayLine.add(new Chunk(line));

        Paragraph diagonalLineParagraph = new Paragraph();
        diagonalLineParagraph.setIndentationLeft(40);
        diagonalLineParagraph.setIndentationRight(40);
        diagonalLineParagraph.setSpacingBefore(15f); //设置段落上空白
        diagonalLineParagraph.setSpacingAfter(4f); //设置段落下空白
        DiagonalLineSeparator diagonalLine = new DiagonalLineSeparator(5);
        diagonalLineParagraph.add(new Chunk(diagonalLine));

        Paragraph paragraphKb = new Paragraph("以下空白", font_4_color);
        paragraphKb.setIndentationLeft(10);
        paragraphKb.setSpacingBefore(4f); //设置段落上空白
        paragraphKb.setSpacingAfter(4f); //设置段落下空白
        paragraphKb.setAlignment(Element.ALIGN_CENTER);

        Chunk title = new Chunk("银川浩瀚众康互联网医院 处方笺", font_10);
        paragraph2.add(title);
        paragraph2.add(grayLine);

        Paragraph paragraph3_0 = new Paragraph(getStr("费别：自费", 50) + "门诊病历号："+prescription.getInterrogation().getOutpatientNo(), font_7);
        paragraph3_0.setIndentationLeft(10);
        paragraph3_0.setSpacingBefore(5f); //设置段落上空白
        paragraph3_0.setSpacingAfter(4f); //设置段落下空白
        Paragraph paragraph3_1 = new Paragraph(getStr("姓名：" + prescription.getPatient().getName(), 50)
                + getStr("性别：" + prescription.getPatient().obtainSexStr(), 30)
                + "年龄：" + prescription.getPatient().obtainAge(), font_7);
        paragraph3_1.setIndentationLeft(10);
        paragraph3_1.setSpacingBefore(4f); //设置段落上空白
        paragraph3_1.setSpacingAfter(4f); //设置段落下空白
        String idCard = "";
        if(StringUtils.isNotBlank(prescription.getPatient().getIdCard())){
            idCard = AesEncryptUtil.desEncrypt(prescription.getPatient().getIdCard());
        }
        Paragraph paragraph3_5 = new Paragraph("证件号：" + idCard, font_7);
        paragraph3_5.setIndentationLeft(10);
        paragraph3_5.setSpacingBefore(4f); //设置段落上空白
        paragraph3_5.setSpacingAfter(4f); //设置段落下空白
        Paragraph paragraph3_2 = new Paragraph("科室：" + prescription.getOrganization().getOrganizationName(), font_7);
        paragraph3_2.setIndentationLeft(10);
        paragraph3_2.setSpacingBefore(4f); //设置段落上空白
        paragraph3_2.setSpacingAfter(4f); //设置段落下空白
        Paragraph paragraph3_3 = new Paragraph("诊断：" + prescription.getDiagnostic(), font_7);
        paragraph3_3.setIndentationLeft(10);
        paragraph3_3.setSpacingBefore(4f); //设置段落上空白
        paragraph3_3.setSpacingAfter(5f); //设置段落下空白
        Paragraph paragraph3_4 = new Paragraph("证型：" + prescription.getSyndromeType(), font_7);
        paragraph3_4.setIndentationLeft(10);
        paragraph3_4.setSpacingBefore(4f); //设置段落上空白
        paragraph3_4.setSpacingAfter(5f); //设置段落下空白

        paragraph3.add(paragraph3_0);
        paragraph3.add(paragraph3_1);
        paragraph3.add(paragraph3_5);
        paragraph3.add(paragraph3_2);
        paragraph3.add(paragraph3_3);
        paragraph3.add(paragraph3_4);
        paragraph3.add(grayLine);

        Paragraph paragraph4_1 = new Paragraph("Rp:", font_7);
        paragraph4_1.setIndentationLeft(10);
        paragraph4_1.setSpacingBefore(0f); //设置段落上空白
        paragraph4_1.setSpacingAfter(0f); //设置段落下空白
        paragraph4.add(paragraph4_1);

        // 医嘱行数
        int rpLineNum = 1;
        ChinesePrescriptionDTO instruction = prescription.getItems().get(0);
        int itemIndex = 0;
        int lineTextLength = 0;
        int lineItemCount = 0;
        for (; ; rpLineNum++) {
            String text = "";
            String decoctingMethod = "";
            for (; itemIndex < instruction.getItems().size(); itemIndex++) {
                ChinesePrescriptionItem item = instruction.getItems().get(itemIndex);
                if (lineItemCount == 5 || lineTextLength + item.getGeneralName().length() + item.getWeight().toString().length() / 2 > 18) {
                    lineTextLength = 0;
                    lineItemCount = 0;
                    break;
                }
                text += item.getGeneralName() + " " + item.getWeight() + item.getWeightUnit() + "      ";
                decoctingMethod += getStrWithSpaceLeft(item.getDecoctingMethod(), 16
                        + item.getGeneralName().length() * 8 // 药品名每个汉字，特殊用法后移8个位置
                        +  (lineTextLength == 0 ? 0 : 2) // 不是第一个位置的特殊用法，额外后移2个位置
                        + ((int)((item.getWeight().toString().length() - 1) * 3.5)) // 根据克重长度调整空格
                );
                BigDecimal price = item.getRetailPrice().multiply(item.getWeight());
                lineTextLength += item.getGeneralName().length() + item.getWeight().toString().length() / 2;
                lineItemCount ++;
            }
            Paragraph paragraph4_2 = new Paragraph(text, font_7);
            paragraph4_2.setIndentationLeft(10);
            paragraph4_2.setSpacingBefore(5f + (rpLineNum == 1 ? 0 : 15)); //设置段落上空白
            paragraph4.add(paragraph4_2);
            Paragraph paragraph4_3 = new Paragraph(decoctingMethod, font_4);
            paragraph4_3.setIndentationLeft(10);
            paragraph4_3.setSpacingBefore(-25f); //设置段落上空白
            paragraph4.add(paragraph4_3);

            if (itemIndex == instruction.getItems().size()) {
                break;
            }
        }
        for (int i = 0; i < 6 - rpLineNum; i++) {
            Paragraph paragraph4_2 = new Paragraph(" ", font_7);
            paragraph4_2.setIndentationLeft(10);
            paragraph4_2.setSpacingBefore(20f); //设置段落上空白
            paragraph4.add(paragraph4_2);
            Paragraph paragraph4_3 = new Paragraph(" ", font_4);
            paragraph4_3.setIndentationLeft(10);
            paragraph4_3.setSpacingBefore(-25f); //设置段落上空白
            paragraph4.add(paragraph4_3);
        }
        String method = instruction.getDosageForm()
                + "，共" + instruction.getTotalDose() + instruction.getTotalDoseUnit()
                + "，" + instruction.getWayTo()
                + "，" + instruction.getUseFrequency()
                + "，" + instruction.getDoseFrequency()
                + "，每次" + instruction.getEachDose() + instruction.getEachDoseUnit();
        Paragraph paragraph4_2 = new Paragraph(method, font_7);
        paragraph4_2.setIndentationLeft(10);
        paragraph4_2.setSpacingBefore(15f); //设置段落上空白
        paragraph4.add(paragraph4_2);
        Paragraph paragraph4_3 = new Paragraph(" ", font_7);
        paragraph4_3.setIndentationLeft(10);
        paragraph4_3.setSpacingBefore(5f); //设置段落上空白
        paragraph4.add(paragraph4_3);
        Paragraph paragraph4_4 = new Paragraph(" ", font_4);
        paragraph4_4.setIndentationLeft(10);
        paragraph4_4.setSpacingBefore(-25f); //设置段落上空白
        paragraph4.add(paragraph4_4);
        paragraph4.add(diagonalLineParagraph);
        paragraph4.add(paragraphKb);
        paragraph4.add(grayLine);

        Paragraph paragraph5_1 = new Paragraph(getStr("医师：", 50), font_7);
        //Paragraph paragraph5_1 = new Paragraph(getStr("医师：", 50) + "金额：" + prescription.getMedicalPrice().stripTrailingZeros().toPlainString() + "元", font_7);
        paragraph5_1.setIndentationLeft(10);
        paragraph5_1.setSpacingBefore(0f); //设置段落上空白
        paragraph5_1.setSpacingAfter(0f); //设置段落下空白
        Paragraph paragraph5_2 = new Paragraph(getStr("审核：", 50) + "复核：", font_7);
        paragraph5_2.setIndentationLeft(10);
        paragraph5_2.setSpacingBefore(5f); //设置段落上空白
        paragraph5_2.setSpacingAfter(0f); //设置段落下空白
        Paragraph paragraph5_3 = new Paragraph(getStr("调配：", 50) + "核对/发药：", font_7);
        paragraph5_3.setIndentationLeft(10);
        paragraph5_3.setSpacingBefore(5f); //设置段落上空白
        paragraph5_3.setSpacingAfter(0f); //设置段落下空白

        paragraph5.add(paragraph5_1);
        paragraph5.add(paragraph5_2);
        paragraph5.add(paragraph5_3);

        document.add(paragraph1);
        document.add(paragraph2);
        document.add(paragraph3);
        document.add(paragraph4);
        document.add(paragraph5);
    }

    public static void generatePrescriptionPDF(Document document, PrescriptionFileDTO<WesternPrescriptionItemDTO> prescription) throws Exception {
        Paragraph paragraph1 = new Paragraph(getStr("处方单号：" + prescription.getId(), 40) + getStr("日期：" + DateUtil.format(prescription.getCreateTime(), "yyyy-MM-dd"), 40) + "处方3日内有效", font_6);
        paragraph1.setAlignment(0); //设置文字居中 0靠左 1，居中 2，靠右
        paragraph1.setIndentationLeft(10); //设置左缩进
        paragraph1.setSpacingBefore(0f); //设置段落上空白
        paragraph1.setSpacingAfter(10f); //设置段落下空白

        Paragraph paragraph2 = new Paragraph();
        paragraph2.setAlignment(1); //设置文字居中 0靠左 1，居中 2，靠右
        paragraph2.setSpacingBefore(15f); //设置段落上空白
        paragraph2.setSpacingAfter(5f); //设置段落下空白

        Paragraph paragraph3 = new Paragraph();
        paragraph3.setAlignment(0); //设置文字居中 0靠左 1，居中 2，靠右
        paragraph3.setSpacingBefore(0f); //设置段落上空白
        paragraph3.setSpacingAfter(5f); //设置段落下空白

        Paragraph paragraph4 = new Paragraph();
        paragraph4.setAlignment(0); //设置文字居中 0靠左 1，居中 2，靠右
        paragraph4.setSpacingBefore(0f); //设置段落上空白
        paragraph4.setSpacingAfter(10f); //设置段落下空白

        Paragraph paragraph5 = new Paragraph();
        paragraph5.setAlignment(0); //设置文字居中 0靠左 1，居中 2，靠右
        paragraph5.setSpacingBefore(0f); //设置段落上空白
        paragraph5.setSpacingAfter(10f); //设置段落下空白

        Paragraph grayLine = new Paragraph();
        grayLine.setIndentationLeft(50);
        grayLine.setIndentationRight(50);
        LineSeparator line = new LineSeparator();
        line.setLineColor(new BaseColor(192, 192, 192));
        grayLine.add(new Chunk(line));

        Paragraph diagonalLineParagraph = new Paragraph();
        diagonalLineParagraph.setIndentationLeft(40);
        diagonalLineParagraph.setIndentationRight(40);
        diagonalLineParagraph.setSpacingBefore(15f); //设置段落上空白
        DiagonalLineSeparator diagonalLine = new DiagonalLineSeparator(5);
        diagonalLineParagraph.add(new Chunk(diagonalLine));

        Paragraph paragraphKb = new Paragraph("以下空白", font_4_color);
        paragraphKb.setIndentationLeft(10);
        paragraphKb.setAlignment(Element.ALIGN_CENTER);

        Chunk title = new Chunk("银川浩瀚众康互联网医院 处方笺", font_10);
        paragraph2.add(title);
        paragraph2.add(grayLine);

        Paragraph paragraph3_0 = new Paragraph(getStr("费别：自费", 50) + "门诊病历号："+prescription.getInterrogation().getOutpatientNo(), font_7);
        paragraph3_0.setIndentationLeft(10);
        paragraph3_0.setSpacingBefore(5f); //设置段落上空白
        paragraph3_0.setSpacingAfter(4f); //设置段落下空白
        Paragraph paragraph3_1 = new Paragraph(getStr("姓名：" + prescription.getPatient().getName(), 50)
                + getStr("性别：" + prescription.getPatient().obtainSexStr(), 30)
                + "年龄：" + prescription.getPatient().obtainAge(), font_7);
        paragraph3_1.setIndentationLeft(10);
        paragraph3_1.setSpacingBefore(4f); //设置段落上空白
        paragraph3_1.setSpacingAfter(4f); //设置段落下空白
        String idCard = "";
        if(StringUtils.isNotBlank(prescription.getPatient().getIdCard())){
            idCard = AesEncryptUtil.desEncrypt(prescription.getPatient().getIdCard());
        }
        Paragraph paragraph3_5 = new Paragraph("证件号：" + idCard, font_7);
        paragraph3_5.setIndentationLeft(10);
        paragraph3_5.setSpacingBefore(4f); //设置段落上空白
        paragraph3_5.setSpacingAfter(4f); //设置段落下空白
        Paragraph paragraph3_2 = new Paragraph("科室：" + prescription.getOrganization().getOrganizationName(), font_7);
        paragraph3_2.setIndentationLeft(10);
        paragraph3_2.setSpacingBefore(4f); //设置段落上空白
        paragraph3_2.setSpacingAfter(4f); //设置段落下空白
        Paragraph paragraph3_3 = new Paragraph("诊断：" + prescription.getDiagnostic(), font_7);
        paragraph3_3.setIndentationLeft(10);
        paragraph3_3.setSpacingBefore(4f); //设置段落上空白
        paragraph3_3.setSpacingAfter(5f); //设置段落下空白

        paragraph3.add(paragraph3_0);
        paragraph3.add(paragraph3_1);
        paragraph3.add(paragraph3_5);
        paragraph3.add(paragraph3_2);
        paragraph3.add(paragraph3_3);
        paragraph3.add(grayLine);

        Paragraph paragraph4_1 = new Paragraph("Rp:", font_7);
        paragraph4_1.setIndentationLeft(10);
        paragraph4_1.setSpacingBefore(0f); //设置段落上空白
        paragraph4_1.setSpacingAfter(0f); //设置段落下空白
        paragraph4.add(paragraph4_1);

        BigDecimal totalPrice = new BigDecimal("0");
        for (int i = 0; i < prescription.getItems().size(); i++) {
            WesternPrescriptionItemDTO item = prescription.getItems().get(i);
            Paragraph paragraph4_2 = new Paragraph(item.getGeneralName() + " " + item.getSpec() + " *" + item.getTotalDose() + (item.getUnit()==null?"":item.getUnit()), font_7_bold);
            paragraph4_2.setIndentationLeft(10);
            paragraph4_2.setSpacingBefore(3f); //设置段落上空白
            paragraph4.add(paragraph4_2);
            Paragraph paragraph4_3 = new Paragraph("用法用量：" + item.getWayTo() + " " + item.getSecondaryDose().stripTrailingZeros().toPlainString() + (item.getDoseUnit()==null?"":item.getDoseUnit()) + "/次 " + item.getUseFrequency() + " "+ item.getDays() +"天", font_7);
            paragraph4_3.setIndentationLeft(10);
            paragraph4_3.setSpacingAfter(0f); //设置段落下空白
            paragraph4.add(paragraph4_3);
            BigDecimal price = item.getRetailPrice().multiply(item.getTotalDose());
            totalPrice = totalPrice.add(price);
        }
        for (int i = 0; i < 5 - prescription.getItems().size(); i++) {
            Paragraph paragraph4_2 = new Paragraph(" ", font_7_bold);
            paragraph4_2.setIndentationLeft(10);
            paragraph4_2.setSpacingBefore(0f); //设置段落上空白
            paragraph4.add(paragraph4_2);
            Paragraph paragraph4_3 = new Paragraph(" ", font_7);
            paragraph4_3.setIndentationLeft(10);
            paragraph4_3.setSpacingAfter(0f); //设置段落下空白
            paragraph4.add(paragraph4_3);
        }
        paragraph4.add(diagonalLineParagraph);
        paragraph4.add(paragraphKb);
        paragraph4.add(grayLine);


        //Paragraph paragraph5_1 = new Paragraph(getStr("医师：", 50) + "金额：" + totalPrice.setScale(2, RoundingMode.HALF_UP).stripTrailingZeros().toPlainString() + "元", font_7);
        Paragraph paragraph5_1 = new Paragraph(getStr("医师：", 50), font_7);
        paragraph5_1.setIndentationLeft(10);
        paragraph5_1.setSpacingBefore(0f); //设置段落上空白
        paragraph5_1.setSpacingAfter(0f); //设置段落下空白
        Paragraph paragraph5_2 = new Paragraph(getStr("审核：", 50) + "复核：", font_7);
        paragraph5_2.setIndentationLeft(10);
        paragraph5_2.setSpacingBefore(5f); //设置段落上空白
        paragraph5_2.setSpacingAfter(0f); //设置段落下空白
        Paragraph paragraph5_3 = new Paragraph(getStr("调配：", 50) + "核对/发药：", font_7);
        paragraph5_3.setIndentationLeft(10);
        paragraph5_3.setSpacingBefore(5f); //设置段落上空白
        paragraph5_3.setSpacingAfter(0f); //设置段落下空白

        paragraph5.add(paragraph5_1);
        paragraph5.add(paragraph5_2);
        paragraph5.add(paragraph5_3);

        document.add(paragraph1);
        document.add(paragraph2);
        document.add(paragraph3);
        document.add(paragraph4);
        document.add(paragraph5);
    }

    private static String getStr(String content, int length) {
        if (content.getBytes(StandardCharsets.UTF_8).length >= length) {
            return content;
        } else {
            String fix = "";
            for (int i = 0; i < length - content.getBytes(StandardCharsets.UTF_8).length; i++) {
                fix += " ";
            }
            return content + fix;
        }
    }

    private static String getStrWithSpaceLeft(String content, int length) {
        if (StrUtil.isEmpty(content)) {
            content = "";
        }
        if (content.getBytes(StandardCharsets.UTF_8).length >= length) {
            return content;
        } else {
            String fix = "";
            for (int i = 0; i < length - content.getBytes(StandardCharsets.UTF_8).length; i++) {
                fix += " ";
            }
            if (StrUtil.isEmpty(content)) {
                content = "   ";
            }
            return fix + content;
        }
    }

    public static String inputStreamToBase64(InputStream in) {
        // 将图片文件转化为字节数组字符串，并对其进行Base64编码处理
        byte[] data = null;
        // 读取图片字节数组
        try {
            ByteArrayOutputStream swapStream = new ByteArrayOutputStream();
            byte[] buff = new byte[100];
            int rc = 0;
            while ((rc = in.read(buff, 0, 100)) > 0) {
                swapStream.write(buff, 0, rc);
            }
            data = swapStream.toByteArray();
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            if (in != null) {
                try {
                    in.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
        BASE64Encoder encoder = new BASE64Encoder();
        return encoder.encodeBuffer(data).trim();
    }

    public static String fileToBase64(String sourceFile) {
        BASE64Encoder encoder = new BASE64Encoder();
        FileInputStream fin = null;
        BufferedInputStream bin = null;
        ByteArrayOutputStream baos = null;
        BufferedOutputStream bout = null;
        File file = new File(FILE_PATH + File.separator + sourceFile);
        try {
            fin = new FileInputStream(file);
            bin = new BufferedInputStream(fin);
            baos = new ByteArrayOutputStream();
            bout = new BufferedOutputStream(baos);
            byte[] buffer = new byte[1024];
            int len = bin.read(buffer);
            while (len != -1) {
                bout.write(buffer, 0, len);
                len = bin.read(buffer);
            }
            //刷新此输出流并强制写出所有缓冲的输出字节
            bout.flush();
            byte[] bytes = baos.toByteArray();
            return encoder.encodeBuffer(bytes).trim();

        } catch (FileNotFoundException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            try {
                fin.close();
                bin.close();
                bout.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        return null;
    }

    public static String fileToBase64Zos(String fileUrl) {
        HttpURLConnection connection = null;
        BufferedInputStream bis = null;
        ByteArrayOutputStream baos = null;

        try {
            // 创建URL对象并打开连接
            URL url = new URL(fileUrl);
            connection = (HttpURLConnection) url.openConnection();

            // 设置请求头，模拟浏览器访问
            connection.setRequestMethod("GET");
            connection.setConnectTimeout(5000);
            connection.setReadTimeout(10000);
            connection.setRequestProperty("User-Agent", "Mozilla/5.0");

            // 检查响应状态码
            int responseCode = connection.getResponseCode();
            if (responseCode != HttpURLConnection.HTTP_OK) {
                throw new IOException("HTTP请求失败，状态码: " + responseCode);
            }

            // 读取文件内容
            bis = new BufferedInputStream(connection.getInputStream());
            baos = new ByteArrayOutputStream();

            byte[] buffer = new byte[1024];
            int bytesRead;
            while ((bytesRead = bis.read(buffer)) != -1) {
                baos.write(buffer, 0, bytesRead);
            }

            // 转换为Base64编码
            byte[] fileBytes = baos.toByteArray();
            return Base64.getEncoder().encodeToString(fileBytes);

        } catch (IOException e) {
            e.printStackTrace();
            return null;
        } finally {
            // 关闭资源
            try {
                if (baos != null) {
                    baos.close();
                }
                if (bis != null) {
                    bis.close();
                }
                if (connection != null) {
                    connection.disconnect();
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    public static String base64StringToPdf(String base64Content, String filePath) {
        BASE64Decoder decoder = new BASE64Decoder();
        BufferedInputStream bis = null;
        FileOutputStream fos = null;
        BufferedOutputStream bos = null;

        try {
            byte[] bytes = decoder.decodeBuffer(base64Content);//base64编码内容转换为字节数组
            ByteArrayInputStream byteInputStream = new ByteArrayInputStream(bytes);
            bis = new BufferedInputStream(byteInputStream);
            File file = new File(FILE_PATH + File.separator + PRESCRIPTION_PACKAGE + File.separator +  filePath);
            File path = file.getParentFile();
            if (!path.exists()) {
                path.mkdirs();
            }
            fos = new FileOutputStream(file);
            bos = new BufferedOutputStream(fos);

            byte[] buffer = new byte[1024];
            int length = bis.read(buffer);
            while (length != -1) {
                bos.write(buffer, 0, length);
                length = bis.read(buffer);
            }
            bos.flush();
            return PRESCRIPTION_PACKAGE + File.separator +  filePath;
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try {
                if (bos != null) {
                    bos.close();
                }
                if (fos != null) {
                    fos.close();
                }
                if (bis != null) {
                    bis.close();
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        return null;
    }




    public static String base64StringToPdfZos(String base64Content, String filePath) {
        try {
            // 1. 解码 Base64 内容为字节数组
            byte[] pdfBytes = Base64.getDecoder().decode(base64Content);

            // 2. 直接创建 MultipartFile 对象（无需临时文件）
            MultipartFile multipartFile = new MockMultipartFile(
                    "file",               // 表单字段名
                    filePath,             // 文件名（例如: "prescription.pdf"）
                    "application/pdf",    // MIME类型
                    pdfBytes              // 文件内容字节数组
            );

            // 3. 直接上传
            return ZosUtil.upload(multipartFile);

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * pdf转png
     * @param pdfPath pdf文件路径
     * @return png文件下载路径
     */
    public static String convertToPng(String pdfPath) {
        log.info("开始处理PDF转换：URL={}", pdfPath);
        PDDocument document = null;
        ByteArrayOutputStream pngOutputStream = null;

        try {
            // 1. 从网络URL下载PDF输入流
            URL url = new URL(pdfPath);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.setConnectTimeout(10_000); // 10秒连接超时
            connection.setReadTimeout(30_000);      // 30秒读取超时

            try (InputStream pdfInputStream = connection.getInputStream()) {
                // 2. 加载PDF文档
                document = PDDocument.load(pdfInputStream);
                PDFRenderer renderer = new PDFRenderer(document);

                // 3. 计算合并图像的尺寸（所有页面垂直拼接）
                int pageCount = document.getNumberOfPages();
                if (pageCount == 0) {
                    log.warn("PDF无内容，无法转换");
                    return null;
                }

                // 渲染第一页获取宽度（所有页面宽度一致）
                BufferedImage firstPageImage = renderer.renderImage(0, 2); // 缩放因子2（可调整清晰度）
                int totalWidth = firstPageImage.getWidth();
                int totalHeight = 0;

                // 遍历所有页面计算总高度
                for (int i = 0; i < pageCount; i++) {
                    BufferedImage pageImage = renderer.renderImage(i, 2);
                    totalHeight += pageImage.getHeight();
                }

                // 4. 创建合并后的PNG图像
                BufferedImage combinedImage = new BufferedImage(
                        totalWidth,
                        totalHeight,
                        BufferedImage.TYPE_INT_ARGB
                );
                Graphics2D g2d = combinedImage.createGraphics();
                // 抗锯齿
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int yOffset = 0;
                for (int i = 0; i < pageCount; i++) {
                    BufferedImage pageImage = renderer.renderImage(i, 2);
                    // 绘制当前页到合并图像
                    g2d.drawImage(pageImage, 0, yOffset, null);
                    // 偏移Y坐标
                    yOffset += pageImage.getHeight();
                }
                g2d.dispose(); // 释放绘图资源

                // 5. 将合并图像写入字节流（PNG格式）
                pngOutputStream = new ByteArrayOutputStream();
                ImageIO.write(combinedImage, "png", pngOutputStream);
                pngOutputStream.flush();

                // 6. 生成MultipartFile对象
                // 从URL提取文件名
                String fileName = extractFileNameFromUrl(pdfPath);
                // 替换扩展名
                fileName = fileName.replaceAll("\\.pdf$", ".png");

                // 使用Spring的MockMultipartFile替代FileItem
                MultipartFile multipartFile = new MockMultipartFile(
                        "file",
                        fileName,
                        "image/png",
                        pngOutputStream.toByteArray()
                );

                return ZosUtil.upload(multipartFile);

            } catch (IOException e) {
                log.error("PDF加载或渲染失败：{}", e.getMessage(), e);
                return null;
            }
        } catch (Exception e) {
            log.error("网络请求或转换过程失败：{}", e.getMessage(), e);
            return null;
        } finally {
            // 7. 释放资源
            try {
                if (document != null) {
                    document.close();
                }
                if (pngOutputStream != null) {
                    pngOutputStream.close();
                }
            } catch (IOException e) {
                log.error("资源关闭失败：{}", e.getMessage(), e);
            }
        }
    }
    /**
     * 从URL中提取文件名（例如：https://xxx.com/abc.pdf → abc.pdf）
     */
    private static String extractFileNameFromUrl(String url) {
        int lastSlashIndex = url.lastIndexOf('/');
        if (lastSlashIndex == -1 || lastSlashIndex == url.length() - 1) {
            return "unknown.pdf"; // 默认文件名
        }
        return url.substring(lastSlashIndex + 1);
    }

    /**
     * 创建FileItem对象（用于包装字节数据为MultipartFile）
     */
    private static FileItem createFileItem(byte[] content, String fileName) {
        FileItem fileItem = (FileItem) new DiskFileItem(
                "file",          // 表单字段名（可自定义）
                "image/png",     // MIME类型
                false,           // 是否为文件流
                fileName,        // 文件名
                content.length,  // 内容长度
                null             // 临时文件目录（使用默认）
        );
        try (OutputStream os = fileItem.getOutputStream()) {
            os.write(content);
        } catch (IOException e) {
            log.error("创建FileItem失败：{}", e.getMessage(), e);
        }
        return fileItem;
    }
}
