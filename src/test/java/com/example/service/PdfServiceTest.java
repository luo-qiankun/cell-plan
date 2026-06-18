package com.example.service;

import com.example.dto.AiResponse;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;

/**
 * PDF服务测试
 */
@SpringBootTest
public class PdfServiceTest {

    @Test
    public void testGenerateMarkdownContent() throws IOException {
        PdfService pdfService = new PdfService();
        
        // 创建测试数据
        AiResponse testResponse = new AiResponse();
        testResponse.setName("张三");
        testResponse.setGender("男");
        testResponse.setAge("35");
        testResponse.setHeight("175cm");
        testResponse.setWeight("70kg");
        testResponse.setBloodPressure("120/80mmHg");
        testResponse.setContact("13800138000");
        testResponse.setAddress("北京市朝阳区");
        testResponse.setExaminationDate("2024-12-01");
        
        // 测试markdown内容
        String markdownContent = "## 体检分析结果\n\n### 血压分析\n血压正常，建议保持良好生活习惯\n\n### 血脂分析\n血脂略高，建议低脂饮食";
        testResponse.setMarkdownContent(markdownContent);
        
        // 生成PDF
        String pdfPath = pdfService.generatePdfReport(testResponse);
        
        // 验证PDF文件是否生成
        assertNotNull(pdfPath);
        assertTrue(pdfPath.endsWith(".pdf"));
        
        System.out.println("PDF生成成功: " + pdfPath);
    }
    
    @Test
    public void testGeneratePdfBytes() throws IOException {
        PdfService pdfService = new PdfService();
        
        // 创建测试数据
        AiResponse testResponse = new AiResponse();
        testResponse.setName("李四");
        testResponse.setGender("女");
        testResponse.setAge("28");
        testResponse.setHeight("165cm");
        testResponse.setWeight("55kg");
        testResponse.setBloodPressure("110/70mmHg");
        testResponse.setContact("13900139000");
        testResponse.setAddress("上海市浦东新区");
        testResponse.setExaminationDate("2024-12-02");
        
        // 测试markdown内容
        String markdownContent = "## 体检分析结果\n\n### 血压分析\n血压偏低，注意营养补充\n\n### 血脂分析\n血脂正常";
        testResponse.setMarkdownContent(markdownContent);
        
        // 生成PDF字节数组
        byte[] pdfBytes = pdfService.generatePdfBytes(testResponse);
        
        // 验证PDF字节数组是否生成
        assertNotNull(pdfBytes);
        assertTrue(pdfBytes.length > 0);
        
        System.out.println("PDF字节数组生成成功，大小: " + pdfBytes.length + " bytes");
    }
    
    @Test
    public void testGeneratePdfWithChineseContent() throws IOException {
        PdfService pdfService = new PdfService();
        
        // 创建包含复杂中文内容的测试数据
        AiResponse testResponse = new AiResponse();
        testResponse.setName("郑自姣");
        testResponse.setGender("女");
        testResponse.setAge("30岁");
        testResponse.setHeight("152.9cm");
        testResponse.setWeight("50.7kg");
        testResponse.setBloodPressure("105/75");
        testResponse.setContact("18818693496");
        testResponse.setAddress("广东省深圳市");
        testResponse.setExaminationDate("20250921");
        
        // 测试复杂的中文markdown内容
        String markdownContent = "## **尊敬的先生/女士：**\n" +
            "*感谢您对北科生物的信任，选择我们为您提供专业的健康管理服务。您现在阅读的健康报告是根据您的体检资料经由北科医学专家综合汇总、分析、审核确认做出的综合建议，并结合您整体健康情况、针对主要健康问题为您制定的细胞健康保健方案，希望能对您的日常保健起到提示和指导作用。*\n\n" +
            "## **一、基本信息**\n\n" +
            "| 项目 | 内容 |\n" +
            "|:--|:--|\n" +
            "|**姓名**|郑自姣|\n" +
            "|**性别**|女|\n" +
            "|**年龄**|30岁|\n" +
            "|**身高**|152.9cm|\n" +
            "|**体重**|50.7kg|\n\n" +
            "## **二、体检报告分析**\n\n" +
            "### **2.1 主要异常问题**\n\n" +
            "| 检查项目 | 结果 | 参考值 | 异常程度 |\n" +
            "|:---|:--|:--|:--|\n" +
            "|**血脂四项**|总胆固醇(CHOL)5.74mmol/L、甘油三酯(TG)1.73mmol/L、低密度脂蛋白(LDL)3.72mmol/L|总胆固醇<5.18mmol/L、甘油三酯<1.7mmol/L、低密度脂蛋白（低危）<3.40mmol/L|偏高|\n" +
            "|**尿常规**|白细胞(尿)【WBC(u)】3+|阴性（-）|3+|\n" +
            "|**白带常规+TCT（宫颈液基细胞学）**|念珠菌阳性（+）、清洁度Ⅳ度；TCT查见真菌（形态符合念珠菌属）|念珠菌阴性（-）、清洁度Ⅰ-Ⅱ度；TCT无真菌|阳性/Ⅳ度|\n\n" +
            "## **三、健康异常项目解读**\n" +
            "根据您的健康状况概要，接下来我们将和您一起仔细分析您的体检数据，为您解读每一项异常指标、解答您的健康疑问，帮助您更好地理解您目前的健康状态。但需要向您说明的是，体检报告中检查结果数值不在参考值范围内（偏高或偏低），并不代表您患有某种疾病，通常还需要结合多项指标以及病史、临床症状、体征才能诊断，同时未见异常并不代表没有疾病，如您有不适症状，请及时到医院就诊。\n\n" +
            "### **1、内分泌与代谢系统**\n" +
            "#### **1.1、血脂四项：总胆固醇(CHOL)偏高、甘油三酯(TG)偏高、低密度脂蛋白(LDL)偏高**\n" +
            "血脂是血液中脂质成分的总称，总胆固醇、甘油三酯及低密度脂蛋白（LDL）升高是代谢异常的典型表现。其核心原因包括**摄入与消耗失衡**（长期进食高脂高糖食物如动物内脏、油炸食品，同时缺乏有氧运动导致热量堆积）、**脂肪代谢紊乱**（如胰岛素抵抗使肝脏脂质合成增加），部分疾病（糖尿病、甲减）或药物（糖皮质激素）也会加重脂质异常。";
        
        testResponse.setMarkdownContent(markdownContent);
        
        // 生成PDF字节数组
        byte[] pdfBytes = pdfService.generatePdfBytes(testResponse);
        
        // 验证PDF字节数组是否生成
        assertNotNull(pdfBytes);
        assertTrue(pdfBytes.length > 0);
        
        System.out.println("包含复杂中文内容的PDF生成成功，大小: " + pdfBytes.length + " bytes");
        
        // 可选：将PDF保存到文件进行手动检查
        try {
            java.nio.file.Files.write(
                java.nio.file.Paths.get("./output/test_chinese_content.pdf"), 
                pdfBytes
            );
            System.out.println("测试PDF已保存到: ./output/test_chinese_content.pdf");
        } catch (Exception e) {
            System.out.println("保存测试PDF失败: " + e.getMessage());
        }
    }
    
    @Test
    public void testGeneratePdfWithoutCssImportError() throws IOException {
        PdfService pdfService = new PdfService();
        
        // 创建简单的测试数据
        AiResponse testResponse = new AiResponse();
        testResponse.setName("测试用户");
        testResponse.setGender("男");
        testResponse.setAge("25岁");
        testResponse.setHeight("180cm");
        testResponse.setWeight("75kg");
        testResponse.setBloodPressure("120/80");
        testResponse.setContact("13800138000");
        testResponse.setAddress("北京市");
        testResponse.setExaminationDate("2024-12-01");
        
        // 简单的markdown内容
        String markdownContent = "## 测试报告\n\n" +
            "### 基本信息\n" +
            "这是一个测试报告，用于验证PDF生成功能。\n\n" +
            "### 检查结果\n" +
            "| 项目 | 结果 | 参考值 |\n" +
            "|:--|:--|:--|\n" +
            "| 血压 | 120/80 | <140/90 |\n" +
            "| 血糖 | 5.5 | 3.9-6.1 |\n\n" +
            "### 建议\n" +
            "保持健康的生活方式，定期体检。";
        
        testResponse.setMarkdownContent(markdownContent);
        
        // 生成PDF字节数组
        byte[] pdfBytes = pdfService.generatePdfBytes(testResponse);
        
        // 验证PDF字节数组是否生成
        assertNotNull(pdfBytes);
        assertTrue(pdfBytes.length > 0);
        
        System.out.println("修复后的PDF生成成功，大小: " + pdfBytes.length + " bytes");
        
        // 保存测试PDF
        try {
            java.nio.file.Files.write(
                java.nio.file.Paths.get("./output/test_fixed_pdf.pdf"), 
                pdfBytes
            );
            System.out.println("修复后的测试PDF已保存到: ./output/test_fixed_pdf.pdf");
        } catch (Exception e) {
            System.out.println("保存测试PDF失败: " + e.getMessage());
        }
    }
    
    @Test
    public void testMarkdownTableParsing() throws IOException {
        PdfService pdfService = new PdfService();
        
        // 创建测试数据
        AiResponse testResponse = new AiResponse();
        testResponse.setName("表格测试");
        testResponse.setGender("男");
        testResponse.setAge("30岁");
        testResponse.setHeight("175cm");
        testResponse.setWeight("70kg");
        testResponse.setBloodPressure("120/80");
        testResponse.setContact("13800138000");
        testResponse.setAddress("北京市");
        testResponse.setExaminationDate("2024-12-01");
        
        // 测试包含表格的markdown内容
        String markdownContent = "## 基本信息\n\n" +
            "| 项目 | 内容 |\n" +
            "|:--|:--|\n" +
            "|**姓名**|郑自姣|\n" +
            "|**性别**|女|\n" +
            "|**年龄**|30岁|\n" +
            "|**身高**|152.9cm|\n" +
            "|**体重**|50.7kg|\n\n" +
            "## 体检报告分析\n\n" +
            "### 2.1 主要异常问题\n\n" +
            "| 检查项目 | 结果 | 参考值 | 异常程度 |\n" +
            "|:---|:--|:--|:--|\n" +
            "|**血脂四项**|总胆固醇(CHOL)5.74mmol/L、甘油三酯(TG)1.73mmol/L、低密度脂蛋白(LDL)3.72mmol/L|总胆固醇<5.18mmol/L、甘油三酯<1.7mmol/L、低密度脂蛋白（低危）<3.40mmol/L|偏高|\n" +
            "|**尿常规**|白细胞(尿)【WBC(u)】3+|阴性（-）|3+|\n" +
            "|**白带常规+TCT**|念珠菌阳性（+）、清洁度Ⅳ度|念珠菌阴性（-）、清洁度Ⅰ-Ⅱ度|阳性/Ⅳ度|\n\n" +
            "## 健康建议\n" +
            "根据检查结果，建议您：\n" +
            "1. 控制饮食，减少高脂食物摄入\n" +
            "2. 增加运动量\n" +
            "3. 定期复查";
        
        testResponse.setMarkdownContent(markdownContent);
        
        // 生成PDF字节数组
        byte[] pdfBytes = pdfService.generatePdfBytes(testResponse);
        
        // 验证PDF字节数组是否生成
        assertNotNull(pdfBytes);
        assertTrue(pdfBytes.length > 0);
        
        System.out.println("表格解析测试PDF生成成功，大小: " + pdfBytes.length + " bytes");
        
        // 保存测试PDF
        try {
            java.nio.file.Files.write(
                java.nio.file.Paths.get("./output/test_table_parsing.pdf"), 
                pdfBytes
            );
            System.out.println("表格解析测试PDF已保存到: ./output/test_table_parsing.pdf");
        } catch (Exception e) {
            System.out.println("保存测试PDF失败: " + e.getMessage());
        }
    }
}
