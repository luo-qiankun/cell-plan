package com.example.service;

import com.example.dto.AiResponse;
import com.vladsch.flexmark.ast.*;
import com.vladsch.flexmark.ext.tables.TablesExtension;
import com.vladsch.flexmark.ext.tables.TableBlock;
import com.vladsch.flexmark.ext.tables.TableBody;
import com.vladsch.flexmark.ext.tables.TableCell;
import com.vladsch.flexmark.ext.tables.TableHead;
import com.vladsch.flexmark.ext.tables.TableRow;
import com.vladsch.flexmark.parser.Parser;
import com.vladsch.flexmark.util.ast.Node;
import com.vladsch.flexmark.util.data.MutableDataSet;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.util.Units;
import org.apache.poi.xwpf.usermodel.*;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.*;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import org.springframework.util.StreamUtils;

import java.math.BigInteger;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Word文档生成服务
 */
@Slf4j
@Service
public class DocService {

    private static final String DEFAULT_FONT = "宋体";
    private static final int DEFAULT_FONT_SIZE = 12;
    private static final int HEADING1_SIZE = 24;
    private static final int HEADING2_SIZE = 20;
    private static final int HEADING3_SIZE = 16;

    /**
     * 根据AI响应生成Word文档
     */
    public String generateDocReport(AiResponse analysisResult) throws IOException {
        try {
            // 创建输出目录
            Path outputDir = Paths.get("./output");
            if (!Files.exists(outputDir)) {
                Files.createDirectories(outputDir);
            }

            // 生成文件名
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
            String fileName = String.format("%s_细胞健康管理方案_%s.docx",
                analysisResult.getName() != null ? analysisResult.getName() : "unknown", timestamp);
            Path outputPath = outputDir.resolve(fileName);

            // 生成Markdown内容
            String markdownContent = generateMarkdownContent(analysisResult);
            
            // 创建Word文档
            XWPFDocument document = new XWPFDocument();
            
            // 设置文档默认样式
            setDocumentDefaults(document);
            
            // 添加Logo到文档开头
            addLogoToDocument(document);
            
            // 将Markdown转换为Word文档
            markdownToWord(document, markdownContent);
            
            // 保存文档
            try (FileOutputStream out = new FileOutputStream(outputPath.toFile())) {
                document.write(out);
            }
            
            document.close();
            
            log.info("Word文档生成成功: {}", outputPath);
            return fileName;
            
        } catch (Exception e) {
            log.error("生成Word文档失败", e);
            throw new IOException("生成Word文档失败: " + e.getMessage(), e);
        }
    }

    /**
     * 设置文档默认样式
     */
    private void setDocumentDefaults(XWPFDocument document) {
        // 设置文档默认字体
        CTDocument1 ctDocument = document.getDocument();
        CTBody body = ctDocument.getBody();
        if (body != null && body.getSectPr() == null) {
            body.addNewSectPr();
        }
    }

    /**
     * 添加Logo图片到文档开头
     */
    private void addLogoToDocument(XWPFDocument document) {
        try {
            // 尝试加载logo图片
            ClassPathResource logoResource = new ClassPathResource("logo/logo.png");
            byte[] logoBytes = null;
            int pictureType = XWPFDocument.PICTURE_TYPE_PNG;
            
            if (logoResource.exists()) {
                logoBytes = StreamUtils.copyToByteArray(logoResource.getInputStream());
            } else {
                // 尝试jpg格式
                ClassPathResource logoJpg = new ClassPathResource("logo/logo.jpg");
                if (logoJpg.exists()) {
                    logoBytes = StreamUtils.copyToByteArray(logoJpg.getInputStream());
                    pictureType = XWPFDocument.PICTURE_TYPE_JPEG;
                }
            }
            
            if (logoBytes != null && logoBytes.length > 0) {
                // 创建段落并居中
                XWPFParagraph paragraph = document.createParagraph();
                paragraph.setAlignment(ParagraphAlignment.CENTER);
                
                // 创建运行并添加图片
                XWPFRun run = paragraph.createRun();
                
                // 设置图片尺寸（宽度300像素，高度按比例）
                int width = Units.toEMU(300); // 300像素
                int height = Units.toEMU(80); // 高度80像素（可根据实际logo调整）
                
                run.addPicture(
                    new ByteArrayInputStream(logoBytes),
                    pictureType,
                    "logo",
                    width,
                    height
                );
                
                // 添加段落间距
                paragraph.setSpacingAfter(400);
                
                log.info("成功添加Logo到Word文档");
            } else {
                log.warn("Logo图片不存在，跳过添加Logo");
            }
        } catch (Exception e) {
            log.warn("添加Logo到Word文档失败: {}", e.getMessage());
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
     * 将Markdown转换为Word文档
     */
    private void markdownToWord(XWPFDocument document, String markdown) {
        MutableDataSet options = new MutableDataSet();
        
        // 启用表格扩展
        options.set(Parser.EXTENSIONS, java.util.Arrays.asList(
            TablesExtension.create()
        ));
        
        // 配置表格选项
        options.set(TablesExtension.COLUMN_SPANS, false)
               .set(TablesExtension.APPEND_MISSING_COLUMNS, true)
               .set(TablesExtension.DISCARD_EXTRA_COLUMNS, true)
               .set(TablesExtension.HEADER_SEPARATOR_COLUMN_MATCH, true);
        
        // 配置解析器
        Parser parser = Parser.builder(options).build();
        
        // 解析Markdown
        Node documentNode = parser.parse(markdown);
        
        // 遍历AST节点并转换为Word元素
        processNode(document, documentNode);
    }

    /**
     * 处理Markdown AST节点
     */
    private void processNode(XWPFDocument document, Node node) {
        Node child = node.getFirstChild();
        while (child != null) {
            if (child instanceof Heading) {
                processHeading(document, (Heading) child);
            } else if (child instanceof Paragraph) {
                processParagraph(document, (Paragraph) child);
            } else if (child instanceof BulletList) {
                processBulletList(document, (BulletList) child);
            } else if (child instanceof OrderedList) {
                processOrderedList(document, (OrderedList) child);
            } else if (child instanceof TableBlock) {
                processTable(document, (TableBlock) child);
            } else if (child instanceof ThematicBreak) {
                processThematicBreak(document);
            } else if (child instanceof BlockQuote) {
                processBlockQuote(document, (BlockQuote) child);
            } else if (child instanceof CodeBlock) {
                processCodeBlock(document, (CodeBlock) child);
            } else if (child instanceof HardLineBreak) {
                // 处理硬换行
                XWPFParagraph paragraph = document.createParagraph();
                XWPFRun run = paragraph.createRun();
                run.addBreak();
            } else if (child instanceof SoftLineBreak) {
                // 处理软换行，在段落内添加换行
                // 这个会在processParagraph中处理
            } else {
                // 递归处理子节点
                processNode(document, child);
            }
            child = child.getNext();
        }
    }

    /**
     * 处理标题
     */
    private void processHeading(XWPFDocument document, Heading heading) {
        XWPFParagraph paragraph = document.createParagraph();
        
        // 设置标题样式
        int level = heading.getLevel();
        int fontSize;
        switch (level) {
            case 1:
                paragraph.setStyle("Heading1");
                fontSize = HEADING1_SIZE;
                break;
            case 2:
                paragraph.setStyle("Heading2");
                fontSize = HEADING2_SIZE;
                break;
            case 3:
                paragraph.setStyle("Heading3");
                fontSize = HEADING3_SIZE;
                break;
            default:
                fontSize = 14;
                break;
        }
        
        // 处理标题内容（支持行内格式）
        processInlineNodes(paragraph, heading, fontSize, true);
        
        // 设置段落间距
        paragraph.setSpacingBefore(200);
        paragraph.setSpacingAfter(150);
    }

    /**
     * 处理段落
     */
    private void processParagraph(XWPFDocument document, Paragraph paragraph) {
        // 检查段落是否有内容
        String text = extractText(paragraph).trim();
        if (text.isEmpty() && paragraph.getFirstChild() == null) {
            // 空段落，添加一个空行
            XWPFParagraph docParagraph = document.createParagraph();
            docParagraph.setSpacingAfter(100);
            return;
        }
        
        XWPFParagraph docParagraph = document.createParagraph();
        
        // 处理段落内容（支持行内格式）
        if (paragraph.getFirstChild() != null) {
            processInlineNodes(docParagraph, paragraph, DEFAULT_FONT_SIZE, false);
        } else if (!text.isEmpty()) {
            XWPFRun run = docParagraph.createRun();
            run.setText(text);
            run.setFontFamily(DEFAULT_FONT);
            run.setFontSize(DEFAULT_FONT_SIZE);
        }
        
        // 设置段落间距
        docParagraph.setSpacingAfter(120);
        docParagraph.setAlignment(ParagraphAlignment.LEFT);
    }

    /**
     * 处理行内节点（文本、粗体、斜体等）
     */
    private void processInlineNodes(XWPFParagraph docParagraph, Node node, int fontSize, boolean isBold) {
        Node child = node.getFirstChild();
        while (child != null) {
            if (child instanceof Text) {
                XWPFRun run = docParagraph.createRun();
                String text = ((Text) child).getChars().toString();
                run.setText(text);
                run.setFontFamily(DEFAULT_FONT);
                run.setFontSize(fontSize);
                if (isBold) {
                    run.setBold(true);
                }
            } else if (child instanceof StrongEmphasis) {
                XWPFRun run = docParagraph.createRun();
                String text = extractText(child);
                run.setText(text);
                run.setBold(true);
                run.setFontFamily(DEFAULT_FONT);
                run.setFontSize(fontSize);
            } else if (child instanceof Emphasis) {
                XWPFRun run = docParagraph.createRun();
                String text = extractText(child);
                run.setText(text);
                run.setItalic(true);
                run.setFontFamily(DEFAULT_FONT);
                run.setFontSize(fontSize);
            } else if (child instanceof Code) {
                XWPFRun run = docParagraph.createRun();
                String text = extractText(child);
                run.setText(text);
                run.setFontFamily("Courier New");
                run.setFontSize(fontSize - 1);
                run.setColor("333333");
                // 设置背景色
                run.getCTR().addNewRPr().addNewShd().setFill("F1F2F6");
            } else if (child instanceof HardLineBreak) {
                XWPFRun run = docParagraph.createRun();
                run.addBreak();
            } else if (child instanceof SoftLineBreak) {
                XWPFRun run = docParagraph.createRun();
                run.addBreak();
            } else if (child instanceof Link) {
                XWPFRun run = docParagraph.createRun();
                String text = extractText(child);
                run.setText(text);
                run.setFontFamily(DEFAULT_FONT);
                run.setFontSize(fontSize);
                run.setColor("0000FF");
                run.setUnderline(UnderlinePatterns.SINGLE);
            } else {
                // 递归处理
                processInlineNodes(docParagraph, child, fontSize, isBold);
            }
            child = child.getNext();
        }
    }

    /**
     * 处理无序列表
     */
    private void processBulletList(XWPFDocument document, BulletList list) {
        Node item = list.getFirstChild();
        while (item != null) {
            if (item instanceof ListItem) {
                XWPFParagraph paragraph = document.createParagraph();
                
                // 设置列表样式（使用CTP设置缩进）
                if (paragraph.getCTP().getPPr() == null) {
                    paragraph.getCTP().addNewPPr();
                }
                CTInd ind = paragraph.getCTP().getPPr().addNewInd();
                ind.setLeft(BigInteger.valueOf(720)); // 0.5英寸
                ind.setHanging(BigInteger.valueOf(360)); // 0.25英寸
                
                // 添加项目符号
                XWPFRun run = paragraph.createRun();
                run.setText("• ");
                run.setFontFamily(DEFAULT_FONT);
                run.setFontSize(DEFAULT_FONT_SIZE);
                
                // 处理列表项内容
                processInlineNodes(paragraph, item, DEFAULT_FONT_SIZE, false);
                
                paragraph.setSpacingAfter(80);
            }
            item = item.getNext();
        }
    }

    /**
     * 处理有序列表
     */
    private void processOrderedList(XWPFDocument document, OrderedList list) {
        int index = 1;
        Node item = list.getFirstChild();
        while (item != null) {
            if (item instanceof ListItem) {
                XWPFParagraph paragraph = document.createParagraph();
                
                // 设置列表样式（使用CTP设置缩进）
                if (paragraph.getCTP().getPPr() == null) {
                    paragraph.getCTP().addNewPPr();
                }
                CTInd ind = paragraph.getCTP().getPPr().addNewInd();
                ind.setLeft(BigInteger.valueOf(720)); // 0.5英寸
                ind.setHanging(BigInteger.valueOf(360)); // 0.25英寸
                
                // 添加序号
                XWPFRun run = paragraph.createRun();
                run.setText(index + ". ");
                run.setFontFamily(DEFAULT_FONT);
                run.setFontSize(DEFAULT_FONT_SIZE);
                
                // 处理列表项内容
                processInlineNodes(paragraph, item, DEFAULT_FONT_SIZE, false);
                
                paragraph.setSpacingAfter(80);
                index++;
            }
            item = item.getNext();
        }
    }

    /**
     * 处理表格
     */
    private void processTable(XWPFDocument document, TableBlock tableBlock) {
        TableHead tableHead = null;
        TableBody tableBody = null;
        
        // 查找表头和表体
        Node child = tableBlock.getFirstChild();
        while (child != null) {
            if (child instanceof TableHead) {
                tableHead = (TableHead) child;
            } else if (child instanceof TableBody) {
                tableBody = (TableBody) child;
            }
            child = child.getNext();
        }
        
        // 计算列数
        int colCount = 0;
        List<String[]> headerRows = new ArrayList<>();
        List<List<String[]>> bodyRows = new ArrayList<>();
        
        if (tableHead != null) {
            Node row = tableHead.getFirstChild();
            while (row != null) {
                if (row instanceof TableRow) {
                    String[] cells = extractTableRowCells((TableRow) row);
                    if (cells.length > 0) {
                        headerRows.add(cells);
                        colCount = Math.max(colCount, cells.length);
                    }
                }
                row = row.getNext();
            }
        }
        
        if (tableBody != null) {
            Node row = tableBody.getFirstChild();
            while (row != null) {
                if (row instanceof TableRow) {
                    String[] cells = extractTableRowCells((TableRow) row);
                    if (cells.length > 0) {
                        List<String[]> rowData = new ArrayList<>();
                        rowData.add(cells);
                        bodyRows.add(rowData);
                        colCount = Math.max(colCount, cells.length);
                    }
                }
                row = row.getNext();
            }
        }
        
        if (colCount == 0) {
            return;
        }
        
        // 创建表格（这会创建一个初始行，我们需要删除它）
        XWPFTable table = document.createTable();
        table.setWidth("100%");
        
        // 删除createTable()创建的初始行
        if (table.getRows().size() > 0) {
            table.removeRow(0);
        }
        
        // 处理表头
        for (String[] headerRow : headerRows) {
            XWPFTableRow tableRow = table.createRow();
            for (int i = 0; i < colCount; i++) {
                XWPFTableCell cell = tableRow.getCell(i);
                if (cell == null) {
                    cell = tableRow.createCell();
                }
                
                // 清空默认段落
                cell.removeParagraph(0);
                
                XWPFParagraph cellParagraph = cell.addParagraph();
                cellParagraph.setAlignment(ParagraphAlignment.CENTER);
                
                String cellText = (i < headerRow.length) ? headerRow[i] : "";
                XWPFRun run = cellParagraph.createRun();
                run.setText(cellText);
                run.setFontFamily(DEFAULT_FONT);
                run.setFontSize(11);
                run.setBold(true);
                
                // 设置单元格背景色
                cell.setColor("F8F9FA");
                
                // 设置单元格边框
                setTableCellBorders(cell);
            }
        }
        
        // 处理表体
        for (List<String[]> rowData : bodyRows) {
            for (String[] dataRow : rowData) {
                XWPFTableRow tableRow = table.createRow();
                for (int i = 0; i < colCount; i++) {
                    XWPFTableCell cell = tableRow.getCell(i);
                    if (cell == null) {
                        cell = tableRow.createCell();
                    }
                    
                    // 清空默认段落
                    cell.removeParagraph(0);
                    
                    String cellText = (i < dataRow.length) ? dataRow[i] : "";
                    
                    XWPFParagraph cellParagraph = cell.addParagraph();
                    cellParagraph.setAlignment(ParagraphAlignment.LEFT);
                    
                    // 设置首行缩进（2字符，约420 twips）
                    if (cellParagraph.getCTP().getPPr() == null) {
                        cellParagraph.getCTP().addNewPPr();
                    }
                    CTInd ind = cellParagraph.getCTP().getPPr().addNewInd();
                    ind.setFirstLine(BigInteger.valueOf(420)); // 首行缩进2字符
                    
                    // 处理单元格文本（可能包含换行符）
                    if (cellText != null && !cellText.trim().isEmpty()) {
                        String[] lines = cellText.split("\n");
                        for (int lineIndex = 0; lineIndex < lines.length; lineIndex++) {
                            if (lineIndex > 0) {
                                // 添加换行符
                                XWPFRun breakRun = cellParagraph.createRun();
                                breakRun.addBreak();
                            }
                            XWPFRun run = cellParagraph.createRun();
                            run.setText(lines[lineIndex]);
                            run.setFontFamily(DEFAULT_FONT);
                            run.setFontSize(11);
                        }
                    } else {
                        // 空单元格
                        XWPFRun run = cellParagraph.createRun();
                        run.setText(" ");
                        run.setFontFamily(DEFAULT_FONT);
                        run.setFontSize(11);
                    }
                    
                    // 设置单元格边框
                    setTableCellBorders(cell);
                }
            }
        }
        
        // 添加表格后间距
        XWPFParagraph spacingParagraph = document.createParagraph();
        spacingParagraph.setSpacingAfter(200);
    }

    /**
     * 提取表格行单元格
     */
    private String[] extractTableRowCells(TableRow row) {
        List<String> cells = new ArrayList<>();
        Node cell = row.getFirstChild();
        while (cell != null) {
            if (cell instanceof TableCell) {
                String text = extractText(cell).trim();
                cells.add(text);
            }
            cell = cell.getNext();
        }
        return cells.toArray(new String[0]);
    }

    /**
     * 设置表格单元格边框
     */
    private void setTableCellBorders(XWPFTableCell cell) {
        CTTcPr tcPr = cell.getCTTc().getTcPr();
        if (tcPr == null) {
            tcPr = cell.getCTTc().addNewTcPr();
        }
        
        CTTcBorders borders = tcPr.getTcBorders();
        if (borders == null) {
            borders = tcPr.addNewTcBorders();
        }
        
        // 设置所有边框
        CTBorder border = borders.addNewTop();
        border.setVal(STBorder.SINGLE);
        border.setSz(BigInteger.valueOf(4));
        border.setColor("000000");
        
        border = borders.addNewBottom();
        border.setVal(STBorder.SINGLE);
        border.setSz(BigInteger.valueOf(4));
        border.setColor("000000");
        
        border = borders.addNewLeft();
        border.setVal(STBorder.SINGLE);
        border.setSz(BigInteger.valueOf(4));
        border.setColor("000000");
        
        border = borders.addNewRight();
        border.setVal(STBorder.SINGLE);
        border.setSz(BigInteger.valueOf(4));
        border.setColor("000000");
    }

    /**
     * 处理分隔线
     */
    private void processThematicBreak(XWPFDocument document) {
        XWPFParagraph paragraph = document.createParagraph();
        
        // 使用CTP设置边框
        if (paragraph.getCTP().getPPr() == null) {
            paragraph.getCTP().addNewPPr();
        }
        if (paragraph.getCTP().getPPr().getPBdr() == null) {
            paragraph.getCTP().getPPr().addNewPBdr();
        }
        CTBorder bottom = paragraph.getCTP().getPPr().getPBdr().addNewBottom();
        bottom.setVal(STBorder.SINGLE);
        bottom.setSz(BigInteger.valueOf(12));
        bottom.setColor("E0E0E0");
        
        paragraph.setSpacingBefore(150);
        paragraph.setSpacingAfter(150);
    }

    /**
     * 处理引用块
     */
    private void processBlockQuote(XWPFDocument document, BlockQuote blockQuote) {
        XWPFParagraph paragraph = document.createParagraph();
        
        // 使用CTP设置缩进
        if (paragraph.getCTP().getPPr() == null) {
            paragraph.getCTP().addNewPPr();
        }
        CTInd ind = paragraph.getCTP().getPPr().addNewInd();
        ind.setLeft(BigInteger.valueOf(720)); // 0.5英寸
        
        // 使用CTP设置左边框
        if (paragraph.getCTP().getPPr().getPBdr() == null) {
            paragraph.getCTP().getPPr().addNewPBdr();
        }
        CTBorder left = paragraph.getCTP().getPPr().getPBdr().addNewLeft();
        left.setVal(STBorder.SINGLE);
        left.setSz(BigInteger.valueOf(8));
        left.setColor("3498DB");
        
        // 处理引用内容
        processInlineNodes(paragraph, blockQuote, DEFAULT_FONT_SIZE, false);
        
        // 设置斜体
        for (XWPFRun run : paragraph.getRuns()) {
            run.setItalic(true);
            run.setColor("666666");
        }
        
        paragraph.setSpacingAfter(120);
    }

    /**
     * 处理代码块
     */
    private void processCodeBlock(XWPFDocument document, CodeBlock codeBlock) {
        XWPFParagraph paragraph = document.createParagraph();
        
        // 使用CTP设置缩进
        if (paragraph.getCTP().getPPr() == null) {
            paragraph.getCTP().addNewPPr();
        }
        CTInd ind = paragraph.getCTP().getPPr().addNewInd();
        ind.setLeft(BigInteger.valueOf(360)); // 0.25英寸
        ind.setRight(BigInteger.valueOf(360)); // 0.25英寸
        
        paragraph.setSpacingBefore(100);
        paragraph.setSpacingAfter(100);
        
        // 处理代码内容（可能包含多行）
        String codeText = codeBlock.getChars().toString();
        String[] lines = codeText.split("\n");
        
        for (int i = 0; i < lines.length; i++) {
            if (i > 0) {
                XWPFRun run = paragraph.createRun();
                run.addBreak();
            }
            XWPFRun run = paragraph.createRun();
            run.setText(lines[i]);
            run.setFontFamily("Courier New");
            run.setFontSize(10);
            run.setColor("333333");
        }
        
        // 设置背景色（使用CTP设置底纹）
        if (paragraph.getCTP().getPPr().getShd() == null) {
            paragraph.getCTP().getPPr().addNewShd();
        }
        paragraph.getCTP().getPPr().getShd().setFill("F1F2F6");
        paragraph.getCTP().getPPr().getShd().setVal(STShd.SOLID);
    }

    /**
     * 提取节点文本内容
     */
    private String extractText(Node node) {
        StringBuilder text = new StringBuilder();
        Node child = node.getFirstChild();
        while (child != null) {
            if (child instanceof Text) {
                text.append(((Text) child).getChars());
            } else if (child instanceof HardLineBreak || child instanceof SoftLineBreak) {
                text.append("\n");
            } else {
                text.append(extractText(child));
            }
            child = child.getNext();
        }
        return text.toString();
    }

    /**
     * 生成Word文档字节数组（用于直接下载）
     */
    public byte[] generateDocBytes(AiResponse analysisResult) throws IOException {
        try {
            // 生成Markdown内容
            String markdownContent = generateMarkdownContent(analysisResult);
            
            // 创建Word文档
            XWPFDocument document = new XWPFDocument();
            
            // 设置文档默认样式
            setDocumentDefaults(document);
            
            // 添加Logo到文档开头
            addLogoToDocument(document);
            
            // 将Markdown转换为Word文档
            markdownToWord(document, markdownContent);
            
            // 转换为字节数组
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            document.write(outputStream);
            document.close();
            
            return outputStream.toByteArray();
            
        } catch (Exception e) {
            log.error("生成Word文档字节数组失败", e);
            throw new IOException("生成Word文档字节数组失败: " + e.getMessage(), e);
        }
    }
}
