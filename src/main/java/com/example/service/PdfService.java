package com.example.service;

import com.example.dto.AiResponse;
import com.itextpdf.html2pdf.HtmlConverter;
import com.itextpdf.html2pdf.ConverterProperties;
import com.itextpdf.kernel.font.PdfFont;
import com.itextpdf.kernel.font.PdfFontFactory;
import com.itextpdf.layout.font.FontProvider;
import com.vladsch.flexmark.html.HtmlRenderer;
import com.vladsch.flexmark.parser.Parser;
import com.vladsch.flexmark.util.ast.Node;
import com.vladsch.flexmark.util.data.MutableDataSet;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import org.springframework.util.StreamUtils;

import java.io.ByteArrayOutputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Base64;

/**
 * PDF生成服务
 */
@Slf4j
@Service
public class PdfService {

    /**
     * 根据AI响应生成PDF报告
     */
    public String generatePdfReport(AiResponse analysisResult) throws IOException {
        try {
            // 创建输出目录
            Path outputDir = Paths.get("./output");
            if (!Files.exists(outputDir)) {
                Files.createDirectories(outputDir);
            }

            // 生成文件名
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
            String fileName = String.format("%s_细胞健康管理方案_%s.pdf",
                analysisResult.getName() != null ? analysisResult.getName() : "unknown", timestamp);
            Path outputPath = outputDir.resolve(fileName);

            // 生成Markdown内容
            String markdownContent = generateMarkdownContent(analysisResult);
            
            // 将Markdown转换为HTML
            String htmlContent = markdownToHtml(markdownContent);
            
            // 添加CSS样式
            String styledHtml = addCssStyles(htmlContent);
            
            // 配置转换属性以支持中文字体
            ConverterProperties converterProperties = new ConverterProperties();
            FontProvider fontProvider = new FontProvider();
            
            // 添加标准字体
            fontProvider.addStandardPdfFonts();
            
            // 添加中文字体支持（使用iText Asian字体包）
            try {
                // STSong-Light：简体中文宋体
                PdfFont stsong = PdfFontFactory.createFont("STSong-Light", "UniGB-UCS2-H", PdfFontFactory.EmbeddingStrategy.PREFER_NOT_EMBEDDED);
                fontProvider.addFont(stsong.getFontProgram(), "UniGB-UCS2-H");
                
                log.info("成功加载中文字体：STSong-Light");
            } catch (Exception fontException) {
                log.error("加载中文字体失败，PDF可能无法正确显示中文: {}", fontException.getMessage());
                // 尝试备用字体
                try {
                    PdfFont stsongStd = PdfFontFactory.createFont("STSongStd-Light", "UniGB-UCS2-H", PdfFontFactory.EmbeddingStrategy.PREFER_NOT_EMBEDDED);
                    fontProvider.addFont(stsongStd.getFontProgram(), "UniGB-UCS2-H");
                    log.info("成功加载备用中文字体：STSongStd-Light");
                } catch (Exception e) {
                    log.error("加载备用中文字体也失败: {}", e.getMessage());
                }
            }
            
            converterProperties.setFontProvider(fontProvider);
            
            // 将HTML转换为PDF
            HtmlConverter.convertToPdf(styledHtml, new FileOutputStream(outputPath.toFile()), converterProperties);
            
            log.info("PDF报告生成成功: {}", outputPath);
            return fileName;
            
        } catch (Exception e) {
            log.error("生成PDF报告失败", e);
            throw new IOException("生成PDF报告失败: " + e.getMessage(), e);
        }
    }

    /**
     * 生成Markdown格式的内容
     */
    private String generateMarkdownContent(AiResponse analysisResult) {
        StringBuilder markdown = new StringBuilder();
        
        // 标题
        markdown.append("# 体检报告分析\n\n");
        
        
        // 如果有markdownContent，直接使用
        if (analysisResult.getMarkdownContent() != null && !analysisResult.getMarkdownContent().trim().isEmpty()) {
            markdown.append(analysisResult.getMarkdownContent()).append("\n\n");
        } else {
            markdown.append("暂无分析结果\n\n");
        }
        
        // 生成时间
        markdown.append("---\n\n");
        markdown.append("*报告生成时间: ").append(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))).append("*\n");
        
        return markdown.toString();
    }

    /**
     * 将Markdown转换为HTML
     */
    private String markdownToHtml(String markdown) {
        MutableDataSet options = new MutableDataSet();
        
        // 启用表格扩展
        options.set(Parser.EXTENSIONS, java.util.Arrays.asList(
            com.vladsch.flexmark.ext.tables.TablesExtension.create()
        ));
        
        // 配置表格选项
        options.set(com.vladsch.flexmark.ext.tables.TablesExtension.COLUMN_SPANS, false)
               .set(com.vladsch.flexmark.ext.tables.TablesExtension.APPEND_MISSING_COLUMNS, true)
               .set(com.vladsch.flexmark.ext.tables.TablesExtension.DISCARD_EXTRA_COLUMNS, true)
               .set(com.vladsch.flexmark.ext.tables.TablesExtension.HEADER_SEPARATOR_COLUMN_MATCH, true);
        
        // 配置解析器
        Parser parser = Parser.builder(options).build();
        
        // 配置HTML渲染器
        HtmlRenderer renderer = HtmlRenderer.builder(options).build();
        
        // 解析Markdown
        Node document = parser.parse(markdown);
        
        // 渲染为HTML
        return renderer.render(document);
    }

    /**
     * 加载Logo图片并转换为Base64
     */
    private String loadLogoAsBase64() {
        try {
            ClassPathResource logoResource = new ClassPathResource("logo/logo.png");
            if (logoResource.exists()) {
                byte[] logoBytes = StreamUtils.copyToByteArray(logoResource.getInputStream());
                String base64Logo = Base64.getEncoder().encodeToString(logoBytes);
                return "data:image/png;base64," + base64Logo;
            } else {
                // 尝试其他格式
                ClassPathResource logoJpg = new ClassPathResource("logo/logo.jpg");
                if (logoJpg.exists()) {
                    byte[] logoBytes = StreamUtils.copyToByteArray(logoJpg.getInputStream());
                    String base64Logo = Base64.getEncoder().encodeToString(logoBytes);
                    return "data:image/jpeg;base64," + base64Logo;
                }
            }
        } catch (Exception e) {
            log.warn("加载Logo图片失败: {}", e.getMessage());
        }
        return null;
    }

    /**
     * 添加CSS样式
     */
    private String addCssStyles(String html) {
        // 加载Logo
        String logoBase64 = loadLogoAsBase64();
        String logoHtml = "";
        if (logoBase64 != null) {
            logoHtml = "<div class='brand-logo'>" +
                       "<img src='" + logoBase64 + "' alt='Logo' />" +
                       "</div>";
        }
        
        String css = "<style>" +
            "@page {" +
            "    size: A4;" +
            "    margin: 18mm 15mm;" +
            "}" +
            "html {" +
            "    background-color: #eef8f5;" +
            "}" +
            "body {" +
            "    font-family: 'STSong-Light', 'STSongStd-Light', 'SimSun', 'Microsoft YaHei', Arial, sans-serif;" +
            "    line-height: 1.78;" +
            "    color: #233a3f;" +
            "    margin: 0 auto;" +
            "    padding: 0;" +
            "    font-size: 14px;" +
            "    background-color: #eef8f5;" +
            "    background-image: linear-gradient(145deg, #edf8f4 0%, #f7fbff 45%, #fdf9ef 100%);" +
            "}" +
            ".pdf-page {" +
            "    max-width: 800px;" +
            "    margin: 0 auto;" +
            "    padding: 28px 34px 34px;" +
            "    background-color: #ffffff;" +
            "    border: 1px solid #d7eee7;" +
            "    border-radius: 18px;" +
            "}" +
            ".report-header-bg {" +
            "    margin: -28px -34px 24px;" +
            "    padding: 24px 34px 16px;" +
            "    background-color: #e8f7f2;" +
            "    background-image: linear-gradient(90deg, #d8f3ec 0%, #eaf7ff 55%, #fff4d9 100%);" +
            "    border-radius: 18px 18px 0 0;" +
            "}" +
            ".brand-logo {" +
            "    text-align: center;" +
            "    margin: 0 0 24px;" +
            "    padding: 8px 0 2px;" +
            "}" +
            ".brand-logo img {" +
            "    max-width: 260px;" +
            "    height: auto;" +
            "}" +
            ".report-content {" +
            "    background-color: #ffffff;" +
            "}" +
            "h1 {" +
            "    color: #0f766e;" +
            "    border-bottom: 3px solid #6ad3bd;" +
            "    padding: 0 0 12px;" +
            "    margin: 0 0 24px;" +
            "    font-size: 26px;" +
            "    font-weight: 700;" +
            "    text-align: center;" +
            "    letter-spacing: 1px;" +
            "}" +
            "h2 {" +
            "    color: #106b63;" +
            "    background-color: #edf9f5;" +
            "    border-left: 6px solid #28b89f;" +
            "    border-bottom: 1px solid #cbeee5;" +
            "    padding: 9px 12px;" +
            "    margin-top: 28px;" +
            "    margin-bottom: 14px;" +
            "    border-radius: 0 10px 10px 0;" +
            "    font-size: 20px;" +
            "    font-weight: 600;" +
            "}" +
            "h3 {" +
            "    color: #237a74;" +
            "    margin-top: 22px;" +
            "    margin-bottom: 10px;" +
            "    font-size: 16px;" +
            "    font-weight: 600;" +
            "}" +
            "h4 {" +
            "    color: #3b7d77;" +
            "    margin-top: 18px;" +
            "    font-size: 14px;" +
            "    font-weight: 600;" +
            "}" +
            "table {" +
            "    width: 100%;" +
            "    border-collapse: collapse;" +
            "    margin: 18px 0;" +
            "    font-size: 12.5px;" +
            "    background-color: #ffffff;" +
            "    border-radius: 10px;" +
            "    overflow: hidden;" +
            "}" +
            "th, td {" +
            "    border: 1px solid #cfe8e2;" +
            "    padding: 8px 10px;" +
            "    text-align: left;" +
            "    vertical-align: top;" +
            "}" +
            "th {" +
            "    background-color: #dff5ef;" +
            "    font-weight: bold;" +
            "    color: #105f58;" +
            "}" +
            "tr:nth-child(even) {" +
            "    background-color: #f6fbfa;" +
            "}" +
            "p {" +
            "    margin: 10px 0;" +
            "    text-align: justify;" +
            "}" +
            "ul, ol {" +
            "    margin: 10px 0;" +
            "    padding-left: 28px;" +
            "}" +
            "li {" +
            "    margin: 5px 0;" +
            "}" +
            "blockquote {" +
            "    border-left: 5px solid #28b89f;" +
            "    margin: 18px 0;" +
            "    padding: 10px 18px;" +
            "    background-color: #f0faf7;" +
            "    color: #34565a;" +
            "    font-style: italic;" +
            "    border-radius: 0 10px 10px 0;" +
            "}" +
            "code {" +
            "    background-color: #eef7f5;" +
            "    padding: 2px 4px;" +
            "    border-radius: 3px;" +
            "    font-family: 'Courier New', monospace;" +
            "    font-size: 12px;" +
            "}" +
            "pre {" +
            "    background-color: #eef7f5;" +
            "    padding: 15px;" +
            "    border-radius: 8px;" +
            "    overflow-x: auto;" +
            "    font-size: 12px;" +
            "}" +
            "hr {" +
            "    border: none;" +
            "    border-top: 2px solid #d6ede7;" +
            "    margin: 30px 0;" +
            "}" +
            "strong {" +
            "    font-weight: 600;" +
            "    color: #155e57;" +
            "}" +
            ".analysis-result {" +
            "    background-color: #f0faf7;" +
            "    padding: 15px;" +
            "    border-radius: 10px;" +
            "    margin: 10px 0;" +
            "    border-left: 4px solid #28b89f;" +
            "}" +
            "</style>";
        
        return "<!DOCTYPE html>\n<html>\n<head>\n<meta charset='UTF-8'>\n<meta name='viewport' content='width=device-width, initial-scale=1.0'>\n" + css + "</head>\n<body>\n<div class='pdf-page'><div class='report-header-bg'>" + logoHtml + "</div><div class='report-content'>" + html + "</div></div>\n</body>\n</html>";
    }

    /**
     * 生成PDF字节数组（用于直接下载）
     */
    public byte[] generatePdfBytes(AiResponse analysisResult) throws IOException {
        try {
            // 生成Markdown内容
            String markdownContent = generateMarkdownContent(analysisResult);
            
            // 将Markdown转换为HTML
            String htmlContent = markdownToHtml(markdownContent);
            
            // 添加CSS样式
            String styledHtml = addCssStyles(htmlContent);
            
            // 配置转换属性以支持中文字体
            ConverterProperties converterProperties = new ConverterProperties();
            FontProvider fontProvider = new FontProvider();
            
            // 添加标准字体
            fontProvider.addStandardPdfFonts();
            
            // 添加中文字体支持（使用iText Asian字体包）
            try {
                // STSong-Light：简体中文宋体
                PdfFont stsong = PdfFontFactory.createFont("STSong-Light", "UniGB-UCS2-H", PdfFontFactory.EmbeddingStrategy.PREFER_NOT_EMBEDDED);
                fontProvider.addFont(stsong.getFontProgram(), "UniGB-UCS2-H");
                
                log.info("成功加载中文字体：STSong-Light");
            } catch (Exception fontException) {
                log.error("加载中文字体失败，PDF可能无法正确显示中文: {}", fontException.getMessage());
                // 尝试备用字体
                try {
                    PdfFont stsongStd = PdfFontFactory.createFont("STSongStd-Light", "UniGB-UCS2-H", PdfFontFactory.EmbeddingStrategy.PREFER_NOT_EMBEDDED);
                    fontProvider.addFont(stsongStd.getFontProgram(), "UniGB-UCS2-H");
                    log.info("成功加载备用中文字体：STSongStd-Light");
                } catch (Exception e) {
                    log.error("加载备用中文字体也失败: {}", e.getMessage());
                }
            }
            
            converterProperties.setFontProvider(fontProvider);
            
            // 将HTML转换为PDF字节数组
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            HtmlConverter.convertToPdf(styledHtml, outputStream, converterProperties);
            
            return outputStream.toByteArray();
            
        } catch (Exception e) {
            log.error("生成PDF字节数组失败", e);
            throw new IOException("生成PDF字节数组失败: " + e.getMessage(), e);
        }
    }
}
