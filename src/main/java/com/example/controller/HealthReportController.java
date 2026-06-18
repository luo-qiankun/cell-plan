package com.example.controller;

import com.example.dto.AiResponse;
import com.example.entity.HealthReport;
import com.example.service.AiService;
import com.example.service.DocService;
import com.example.service.FileService;
import com.example.service.HealthReportDbService;
import com.example.service.PdfService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import com.example.security.AppUserDetails;
import com.example.security.SecurityUtils;

import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
@Controller
@RequiredArgsConstructor
public class HealthReportController {

    private final FileService fileService;
    private final AiService aiService;
    private final PdfService pdfService;
    private final DocService docService;
    private final HealthReportDbService healthReportDbService;

    /**
     * 对文件名进行URL编码，解决中文文件名在HTTP头中的问题
     */
    private String encodeFileName(String fileName) {
        try {
            return URLEncoder.encode(fileName, StandardCharsets.UTF_8.toString());
        } catch (Exception e) {
            log.warn("文件名编码失败，使用原始文件名: {}", fileName, e);
            return fileName;
        }
    }
    
    /**
     * 获取当前登录用户的ID
     */
    private Long getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof AppUserDetails) {
            AppUserDetails userDetails = (AppUserDetails) authentication.getPrincipal();
            return userDetails.getUser().getId();
        }
        throw new IllegalStateException("用户未登录或无法获取用户信息");
    }

    @GetMapping("/")
    public String index(@RequestParam(required = false) String pdfUrl, Model model) {
        if (pdfUrl != null && !pdfUrl.isEmpty()) {
            model.addAttribute("pdfUrl", pdfUrl);
        }
        // 添加管理员标识，用于控制用户列表链接显示
        model.addAttribute("isAdmin", com.example.security.SecurityUtils.isAdmin());
        return "index";
    }

    /**
     * 从URL下载文件并分析
     */
    @PostMapping("/upload-from-url")
    @ResponseBody
    public ResponseEntity<?> uploadAndAnalyzeFromUrl(
            @RequestParam("pdfUrl") String pdfUrl,
            @RequestParam(value = "style", defaultValue = "正式") String style) {
        
        try {
            log.info("开始从URL下载文件: {}", pdfUrl);
            
            // 从URL下载文件
            URL url = new URL(pdfUrl);
            MultipartFile file = downloadFileFromUrl(url);
            
            if (file == null || file.isEmpty()) {
                return ResponseEntity.badRequest().body("下载的文件为空");
            }

            // 上传文件
            String fileId = aiService.uploadFile(file);
            
            // 将单个文件ID包装成列表，以兼容新的多文件分析接口
            List<String> fileIds = new ArrayList<>();
            fileIds.add(fileId);

            // AI分析（传入文件ID列表）
            AiResponse analysisResult = aiService.analyzeHealthReport(fileIds, style);
            
            // 获取当前用户ID
            Long userId = getCurrentUserId();
            
            // 保存到数据库（不生成PDF，只保存分析结果）
            HealthReport savedReport = healthReportDbService.saveHealthReport(
                userId, file.getOriginalFilename(), fileId, null, analysisResult);
            
            log.info("体检报告分析完成，已保存到数据库，ID: {}", savedReport.getId().toString());
            
            // 返回分析结果给前端显示
            return ResponseEntity.ok(savedReport);
                    
        } catch (java.net.MalformedURLException e) {
            log.error("URL格式错误", e);
            return ResponseEntity.badRequest().body("URL格式错误：" + e.getMessage());
        } catch (IOException e) {
            log.error("下载或处理文件失败", e);
            return ResponseEntity.badRequest().body("下载或处理文件失败：" + e.getMessage());
        } catch (org.springframework.web.multipart.MaxUploadSizeExceededException e) {
            log.error("文件大小超限", e);
            return ResponseEntity.status(HttpStatus.PAYLOAD_TOO_LARGE)
                    .body("文件大小超出限制，请选择小于500MB的文件");
        } catch (Exception e) {
            log.error("系统错误", e);
            return ResponseEntity.badRequest().body("系统错误：" + e.getMessage());
        }
    }

    @PostMapping("/upload")
    @ResponseBody
    public ResponseEntity<?> uploadAndAnalyze(
            @RequestParam("files") List<MultipartFile> files,
            @RequestParam(value = "style", defaultValue = "正式") String style) {
        
        try {
            // 验证文件列表
            if (files == null || files.isEmpty()) {
                return ResponseEntity.badRequest().body("请至少上传一个文件");
            }

            List<String> fileIds = new ArrayList<>();
            
            // 上传所有文件
            for (MultipartFile file : files) {
                String fileId = aiService.uploadFile(file);
                fileIds.add(fileId);
            }

            // AI分析（传入多个文件ID）
            AiResponse analysisResult = aiService.analyzeHealthReport(fileIds, style);
            
            // 获取当前用户ID
            Long userId = getCurrentUserId();
            
            // 保存到数据库（使用第一个文件名作为报告名称）
            String reportName = files.stream()
                    .map(MultipartFile::getOriginalFilename)
                    .collect(Collectors.joining(", "));
            
            HealthReport savedReport = healthReportDbService.saveHealthReport(
                userId, reportName, fileIds.get(0), null, analysisResult);
            
            log.info("体检报告分析完成，已保存到数据库，ID: {}, 文件数: {}", savedReport.getId().toString(), files.size());
            
            // 返回分析结果给前端显示
            return ResponseEntity.ok(savedReport);
                    
        } catch (IOException e) {
            log.error("处理文件失败", e);
            return ResponseEntity.badRequest().body("处理文件失败：" + e.getMessage());
        } catch (org.springframework.web.multipart.MaxUploadSizeExceededException e) {
            log.error("文件大小超限", e);
            return ResponseEntity.status(HttpStatus.PAYLOAD_TOO_LARGE)
                    .body("文件大小超出限制，请选择小于500MB的文件");
        } catch (Exception e) {
            log.error("系统错误", e);
            return ResponseEntity.badRequest().body("系统错误：" + e.getMessage());
        }
    }

    /**
     * 从URL下载文件并转换为MultipartFile
     */
    private MultipartFile downloadFileFromUrl(URL url) throws IOException {
        try (InputStream inputStream = url.openStream()) {
            // 读取文件内容到字节数组
            java.io.ByteArrayOutputStream buffer = new java.io.ByteArrayOutputStream();
            byte[] data = new byte[8192];
            int nRead;
            while ((nRead = inputStream.read(data, 0, data.length)) != -1) {
                buffer.write(data, 0, nRead);
            }
            byte[] fileBytes = buffer.toByteArray();
            
            // 从URL中提取文件名
            String extractedFileName = "report.pdf";
            String path = url.getPath();
            if (path != null && !path.isEmpty()) {
                String[] pathParts = path.split("/");
                if (pathParts.length > 0) {
                    String name = pathParts[pathParts.length - 1];
                    // 移除查询参数
                    if (name.contains("?")) {
                        name = name.split("\\?")[0];
                    }
                    // URL解码文件名
                    try {
                        name = java.net.URLDecoder.decode(name, StandardCharsets.UTF_8.toString());
                    } catch (Exception e) {
                        log.warn("文件名URL解码失败，使用原始名称", e);
                    }
                    if (name.endsWith(".pdf")) {
                        extractedFileName = name;
                    }
                }
            }
            
            final String fileName = extractedFileName;
            
            // 创建MultipartFile对象
            return new MultipartFile() {
                @Override
                public String getName() {
                    return "file";
                }

                @Override
                public String getOriginalFilename() {
                    return fileName;
                }

                @Override
                public String getContentType() {
                    return "application/pdf";
                }

                @Override
                public boolean isEmpty() {
                    return fileBytes.length == 0;
                }

                @Override
                public long getSize() {
                    return fileBytes.length;
                }

                @Override
                public byte[] getBytes() {
                    return fileBytes;
                }

                @Override
                public InputStream getInputStream() {
                    return new java.io.ByteArrayInputStream(fileBytes);
                }

                @Override
                public void transferTo(java.io.File dest) throws IOException {
                    try (java.io.FileOutputStream fos = new java.io.FileOutputStream(dest)) {
                        fos.write(fileBytes);
                    }
                }
            };
        }
    }

    /**
     * 更新markdown内容
     */
    @PostMapping("/report/{id}/update-markdown")
    @ResponseBody
    public ResponseEntity<?> updateMarkdownContent(
            @PathVariable Long id,
            @RequestParam("markdownContent") String markdownContent) {
        try {
            HealthReport updatedReport = healthReportDbService.updateMarkdownContent(id, markdownContent);
            if (updatedReport != null) {
                
                // 创建AiResponse对象用于文件更新
                AiResponse aiResponse = new AiResponse();
                aiResponse.setName(updatedReport.getName());
                aiResponse.setGender(updatedReport.getGender());
                aiResponse.setAge(updatedReport.getAge());
                aiResponse.setHeight(updatedReport.getHeight());
                aiResponse.setWeight(updatedReport.getWeight());
                aiResponse.setBloodPressure(updatedReport.getBloodPressure());
                aiResponse.setContact(updatedReport.getContact());
                aiResponse.setAddress(updatedReport.getAddress());
                aiResponse.setExaminationDate(updatedReport.getExaminationDate());
                aiResponse.setMarkdownContent(updatedReport.getMarkdownContent());
                aiResponse.setNonInterventionConsequences(updatedReport.getNonInterventionConsequences());
                
                // 检查是否存在PDF文件，如果存在则更新
                boolean pdfUpdated = false;
                if (updatedReport.getReportFileName() != null && !updatedReport.getReportFileName().isEmpty()) {
                    try {
                        // 生成新的PDF文件
                        String newPdfFileName = pdfService.generatePdfReport(aiResponse);
                        
                        // 更新数据库中的PDF文件名
                        healthReportDbService.updatePdfFileName(id, newPdfFileName);
                        
                        pdfUpdated = true;
                        log.info("PDF文件已更新，报告ID: {}, 新文件名: {}", id, newPdfFileName);
                        
                    } catch (Exception pdfException) {
                        log.warn("更新PDF文件失败，但markdown内容已保存，报告ID: {}, 错误: {}", id, pdfException.getMessage());
                    }
                }
                
                // 检查是否存在DOC文件，如果存在则更新
                boolean docUpdated = false;
                if (updatedReport.getDocFileName() != null && !updatedReport.getDocFileName().isEmpty()) {
                    try {
                        // 生成新的DOC文件
                        String newDocFileName = docService.generateDocReport(aiResponse);
                        
                        // 更新数据库中的DOC文件名
                        healthReportDbService.updateDocFileName(id, newDocFileName);
                        
                        docUpdated = true;
                        log.info("DOC文件已更新，报告ID: {}, 新文件名: {}", id, newDocFileName);
                        
                    } catch (Exception docException) {
                        log.warn("更新DOC文件失败，但markdown内容已保存，报告ID: {}, 错误: {}", id, docException.getMessage());
                    }
                }
                
                // 构建响应，包含PDF和DOC更新状态
                java.util.Map<String, Object> response = new java.util.HashMap<>();
                response.put("report", updatedReport);
                response.put("pdfUpdated", pdfUpdated);
                response.put("docUpdated", docUpdated);
                
                return ResponseEntity.ok(response);
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            log.error("更新markdown内容失败", e);
            return ResponseEntity.badRequest().body("更新失败：" + e.getMessage());
        }
    }

    /**
     * 根据markdown内容生成DOC并下载
     */
    @PostMapping("/report/{id}/generate-doc")
    @ResponseBody
    public ResponseEntity<?> generateDocFromMarkdown(@PathVariable Long id) {
        try {
            Optional<HealthReport> reportOpt = healthReportDbService.getHealthReportById(id);
            if (!reportOpt.isPresent()) {
                return ResponseEntity.notFound().build();
            }
            
            HealthReport report = reportOpt.get();
            
            // 创建AiResponse对象用于DOC生成
            AiResponse aiResponse = new AiResponse();
            aiResponse.setName(report.getName());
            aiResponse.setGender(report.getGender());
            aiResponse.setAge(report.getAge());
            aiResponse.setHeight(report.getHeight());
            aiResponse.setWeight(report.getWeight());
            aiResponse.setBloodPressure(report.getBloodPressure());
            aiResponse.setContact(report.getContact());
            aiResponse.setAddress(report.getAddress());
            aiResponse.setExaminationDate(report.getExaminationDate());
            aiResponse.setMarkdownContent(report.getMarkdownContent());
            aiResponse.setNonInterventionConsequences(report.getNonInterventionConsequences());
            
            // 生成DOC文件并获取文件名
            String docFileName = docService.generateDocReport(aiResponse);
            
            // 更新数据库中的DOC文件名
            healthReportDbService.updateDocFileName(id, docFileName);
            
            // 生成DOC字节数组用于下载
            byte[] docBytes = docService.generateDocBytes(aiResponse);
            
            // 生成文件名
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
            String fileName = String.format("%s_细胞健康管理方案_%s.docx",
                report.getName() != null ? report.getName() : "unknown", timestamp);
            
            log.info("DOC报告生成成功，ID: {}, 文件名: {}", id, docFileName);
            
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + encodeFileName(fileName) + "\"")
                    .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.wordprocessingml.document"))
                    .body(docBytes);
                    
        } catch (Exception e) {
            log.error("生成DOC失败", e);
            return ResponseEntity.badRequest().body("生成DOC失败：" + e.getMessage());
        }
    }

    /**
     * 根据markdown内容生成PDF并下载
     */
    @PostMapping("/report/{id}/generate-pdf")
    @ResponseBody
    public ResponseEntity<?> generatePdfFromMarkdown(@PathVariable Long id) {
        try {
            Optional<HealthReport> reportOpt = healthReportDbService.getHealthReportById(id);
            if (!reportOpt.isPresent()) {
                return ResponseEntity.notFound().build();
            }
            
            HealthReport report = reportOpt.get();
            
            // 创建AiResponse对象用于PDF生成
            AiResponse aiResponse = new AiResponse();
            aiResponse.setName(report.getName());
            aiResponse.setGender(report.getGender());
            aiResponse.setAge(report.getAge());
            aiResponse.setHeight(report.getHeight());
            aiResponse.setWeight(report.getWeight());
            aiResponse.setBloodPressure(report.getBloodPressure());
            aiResponse.setContact(report.getContact());
            aiResponse.setAddress(report.getAddress());
            aiResponse.setExaminationDate(report.getExaminationDate());
            aiResponse.setMarkdownContent(report.getMarkdownContent());
            aiResponse.setNonInterventionConsequences(report.getNonInterventionConsequences());
            
            // 生成PDF文件并获取文件名
            String pdfFileName = pdfService.generatePdfReport(aiResponse);
            
            // 更新数据库中的PDF文件名
            healthReportDbService.updatePdfFileName(id, pdfFileName);
            
            // 生成PDF字节数组用于下载
            byte[] pdfBytes = pdfService.generatePdfBytes(aiResponse);
            
            // 生成文件名
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
            String fileName = String.format("%s_细胞健康管理方案_%s.pdf",
                report.getName() != null ? report.getName() : "unknown", timestamp);
            
            log.info("PDF报告生成成功，ID: {}, 文件名: {}", id, pdfFileName);
            
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + encodeFileName(fileName) + "\"")
                    .contentType(MediaType.APPLICATION_PDF)
                    .body(pdfBytes);
                    
        } catch (Exception e) {
            log.error("生成PDF失败", e);
            return ResponseEntity.badRequest().body("生成PDF失败：" + e.getMessage());
        }
    }

    @GetMapping("/download-doc/{id}")
    public ResponseEntity<?> downloadDocReport(@PathVariable Long id) {
        try {
            // 根据ID查找体检报告
            Optional<HealthReport> reportOpt = healthReportDbService.getHealthReportById(id);
            if (!reportOpt.isPresent()) {
                return ResponseEntity.notFound().build();
            }
            
            HealthReport report = reportOpt.get();
            
            // 检查是否有DOC文件名和文件是否存在
            Path filePath = null;
            String docFileName = report.getDocFileName();
            
            if (docFileName != null && !docFileName.isEmpty()) {
                filePath = Paths.get("./output/" + docFileName);
            }
            
            // 如果DOC文件不存在，则生成DOC
            if (filePath == null || !Files.exists(filePath)) {
                log.info("DOC文件不存在，开始生成DOC，ID: {}", id);
                
                // 创建AiResponse对象用于DOC生成
                AiResponse aiResponse = new AiResponse();
                aiResponse.setName(report.getName());
                aiResponse.setGender(report.getGender());
                aiResponse.setAge(report.getAge());
                aiResponse.setHeight(report.getHeight());
                aiResponse.setWeight(report.getWeight());
                aiResponse.setBloodPressure(report.getBloodPressure());
                aiResponse.setContact(report.getContact());
                aiResponse.setAddress(report.getAddress());
                aiResponse.setExaminationDate(report.getExaminationDate());
                aiResponse.setMarkdownContent(report.getMarkdownContent());
                aiResponse.setNonInterventionConsequences(report.getNonInterventionConsequences());
                
                // 生成DOC文件并获取文件名
                docFileName = docService.generateDocReport(aiResponse);
                
                // 更新数据库中的DOC文件名
                healthReportDbService.updateDocFileName(id, docFileName);
                
                // 更新文件路径
                filePath = Paths.get("./output/" + docFileName);
                
                log.info("DOC文件生成成功，ID: {}, 文件名: {}", id, docFileName);
            }
            
            // 再次检查文件是否存在
            if (!Files.exists(filePath)) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("DOC文件生成失败");
            }
            
            // 生成下载文件名
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
            String downloadFileName = String.format("%s_细胞健康管理方案_%s.docx",
                report.getName() != null ? report.getName() : "unknown", 
                timestamp);
            
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + encodeFileName(downloadFileName) + "\"")
                    .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.wordprocessingml.document"))
                    .body(Files.readAllBytes(filePath));
                    
        } catch (IOException e) {
            log.error("下载DOC文件失败，ID: {}", id, e);
            return ResponseEntity.badRequest().body("下载DOC文件失败：" + e.getMessage());
        } catch (Exception e) {
            log.error("下载DOC文件时发生错误，ID: {}", id, e);
            return ResponseEntity.badRequest().body("下载DOC文件失败：" + e.getMessage());
        }
    }

    @GetMapping("/download/{id}")
    public ResponseEntity<?> downloadReport(@PathVariable Long id) {
        try {
            // 根据ID查找体检报告
            Optional<HealthReport> reportOpt = healthReportDbService.getHealthReportById(id);
            if (!reportOpt.isPresent()) {
                return ResponseEntity.notFound().build();
            }
            
            HealthReport report = reportOpt.get();
            
            // 检查是否有PDF文件名和文件是否存在
            Path filePath = null;
            String pdfFileName = report.getReportFileName();
            
            if (pdfFileName != null && !pdfFileName.isEmpty()) {
                filePath = Paths.get("./output/" + pdfFileName);
            }
            
            // 如果PDF文件不存在，则生成PDF
            if (filePath == null || !Files.exists(filePath)) {
                log.info("PDF文件不存在，开始生成PDF，ID: {}", id);
                
                // 创建AiResponse对象用于PDF生成
                AiResponse aiResponse = new AiResponse();
                aiResponse.setName(report.getName());
                aiResponse.setGender(report.getGender());
                aiResponse.setAge(report.getAge());
                aiResponse.setHeight(report.getHeight());
                aiResponse.setWeight(report.getWeight());
                aiResponse.setBloodPressure(report.getBloodPressure());
                aiResponse.setContact(report.getContact());
                aiResponse.setAddress(report.getAddress());
                aiResponse.setExaminationDate(report.getExaminationDate());
                aiResponse.setMarkdownContent(report.getMarkdownContent());
                aiResponse.setNonInterventionConsequences(report.getNonInterventionConsequences());
                
                // 生成PDF文件并获取文件名
                pdfFileName = pdfService.generatePdfReport(aiResponse);
                
                // 更新数据库中的PDF文件名
                healthReportDbService.updatePdfFileName(id, pdfFileName);
                
                // 更新文件路径
                filePath = Paths.get("./output/" + pdfFileName);
                
                log.info("PDF文件生成成功，ID: {}, 文件名: {}", id, pdfFileName);
            }
            
            // 再次检查文件是否存在
            if (!Files.exists(filePath)) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("PDF文件生成失败");
            }
            
            // 生成下载文件名
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
            String downloadFileName = String.format("%s_细胞健康管理方案_%s.pdf",
                report.getName() != null ? report.getName() : "unknown", 
                timestamp);
            
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + encodeFileName(downloadFileName) + "\"")
                    .contentType(MediaType.APPLICATION_PDF)
                    .body(Files.readAllBytes(filePath));
                    
        } catch (IOException e) {
            log.error("下载文件失败，ID: {}", id, e);
            return ResponseEntity.badRequest().body("下载文件失败：" + e.getMessage());
        } catch (Exception e) {
            log.error("下载文件时发生错误，ID: {}", id, e);
            return ResponseEntity.badRequest().body("下载文件失败：" + e.getMessage());
        }
    }

    /**
     * 获取历史记录页面
     */
    @GetMapping("/history")
    public String historyPage(Model model,
                            @RequestParam(defaultValue = "0") int page,
                            @RequestParam(defaultValue = "10") int size,
                            @RequestParam(required = false) String name,
                            @RequestParam(required = false) String startDate,
                            @RequestParam(required = false) String endDate) {
        
        try {
            Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
            Page<HealthReport> reports;
            
            // 解析日期参数
            LocalDateTime startTime = null;
            LocalDateTime endTime = null;
            
            if (startDate != null && !startDate.isEmpty()) {
                startTime = LocalDateTime.parse(startDate + " 00:00:00", 
                    DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
            }
            if (endDate != null && !endDate.isEmpty()) {
                endTime = LocalDateTime.parse(endDate + " 23:59:59", 
                    DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
            }
            
            // 权限控制：顾问只能查看自己的数据，管理员和专家可以查看所有数据
            if (SecurityUtils.isConsultant()) {
                // 顾问只能查看自己的数据
                Long userId = SecurityUtils.getCurrentUserId()
                    .orElseThrow(() -> new IllegalStateException("未登录用户无法访问"));
                if (startTime != null || endTime != null) {
                    // 有时间范围，使用日期范围查询
                    reports = healthReportDbService.searchHealthReportsByUserIdAndDateRange(
                        userId, startTime, endTime, pageable);
                    // 如果有姓名过滤，在内存中过滤（简单实现，生产环境建议在数据库层实现）
                    if (name != null && !name.isEmpty()) {
                        // 这里简化处理，实际应该用数据库查询
                        reports = healthReportDbService.searchHealthReportsByUserIdAndName(userId, name, pageable);
                    }
                } else if (name != null && !name.isEmpty()) {
                    // 只有姓名过滤
                    reports = healthReportDbService.searchHealthReportsByUserIdAndName(userId, name, pageable);
                } else {
                    // 无过滤条件
                    reports = healthReportDbService.getHealthReportsByUserId(userId, pageable);
                }
            } else {
                // 管理员和专家可以查看所有数据
                if ((name != null && !name.isEmpty()) || startTime != null || endTime != null) {
                    reports = healthReportDbService.searchHealthReports(name, startTime, endTime, pageable);
                } else {
                    reports = healthReportDbService.getAllHealthReports(pageable);
                }
            }
            
            model.addAttribute("reports", reports);
            model.addAttribute("currentPage", page);
            model.addAttribute("totalPages", reports.getTotalPages());
            model.addAttribute("totalElements", reports.getTotalElements());
            model.addAttribute("size", size);
            model.addAttribute("name", name);
            model.addAttribute("startDate", startDate);
            model.addAttribute("endDate", endDate);
            
            return "history";
            
        } catch (Exception e) {
            log.error("获取历史记录失败", e);
            model.addAttribute("error", "获取历史记录失败：" + e.getMessage());
            return "history";
        }
    }

    /**
     * 获取体检报告详情
     */
    @GetMapping("/report/{id}")
    public String reportDetail(@PathVariable Long id, Model model) {
        try {
            Optional<HealthReport> report = healthReportDbService.getHealthReportById(id);
            if (report.isPresent()) {
                model.addAttribute("report", report.get());
                return "report-detail";
            } else {
                model.addAttribute("error", "未找到指定的体检报告");
                return "error";
            }
        } catch (Exception e) {
            log.error("获取体检报告详情失败", e);
            model.addAttribute("error", "获取体检报告详情失败：" + e.getMessage());
            return "error";
        }
    }

    /**
     * 删除体检报告
     */
    @PostMapping("/report/{id}/delete")
    @ResponseBody
    public ResponseEntity<?> deleteReport(@PathVariable Long id) {
        try {
            healthReportDbService.deleteHealthReport(id);
            return ResponseEntity.ok().body("删除成功");
        } catch (Exception e) {
            log.error("删除体检报告失败", e);
            return ResponseEntity.badRequest().body("删除失败：" + e.getMessage());
        }
    }

    /**
     * 获取最新的体检报告（API接口）
     */
    @GetMapping("/api/reports/latest")
    @ResponseBody
    public ResponseEntity<?> getLatestReports(@RequestParam(defaultValue = "10") int limit) {
        try {
            List<HealthReport> reports = healthReportDbService.getLatestHealthReports();
            return ResponseEntity.ok(reports);
        } catch (Exception e) {
            log.error("获取最新体检报告失败", e);
            return ResponseEntity.badRequest().body("获取最新体检报告失败：" + e.getMessage());
        }
    }

    /**
     * 获取体检报告统计信息
     */
    @GetMapping("/api/reports/stats")
    @ResponseBody
    public ResponseEntity<?> getReportStats() {
        try {
            long totalCount = healthReportDbService.getTotalCount();
            List<HealthReport> latestReports = healthReportDbService.getLatestHealthReports();
            
            // 构建统计信息
            java.util.Map<String, Object> stats = new java.util.HashMap<>();
            stats.put("totalCount", totalCount);
            stats.put("latestCount", latestReports.size());
            
            return ResponseEntity.ok(stats);
        } catch (Exception e) {
            log.error("获取统计信息失败", e);
            return ResponseEntity.badRequest().body("获取统计信息失败：" + e.getMessage());
        }
    }
} 