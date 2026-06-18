package com.example.service;

import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.JSONArray;
import com.coze.openapi.client.files.UploadFileReq;
import com.coze.openapi.client.workflows.run.RetrieveRunHistoryReq;
import com.coze.openapi.client.workflows.run.RetrieveRunHistoryResp;
import com.coze.openapi.client.workflows.run.RunWorkflowReq;
import com.coze.openapi.client.workflows.run.RunWorkflowResp;
import com.coze.openapi.client.workflows.run.model.WorkflowExecuteStatus;
import com.coze.openapi.client.workflows.run.model.WorkflowRunHistory;
import com.coze.openapi.service.auth.JWTOAuthClient;
import com.coze.openapi.service.auth.TokenAuth;
import com.coze.openapi.service.service.CozeAPI;
import com.example.config.AppConfig;
import com.example.entity.FileInfo;
import com.example.entity.HealthCheck;
import com.example.entity.User;
import com.example.entity.DiseaseType;
import com.example.repository.FileInfoRepository;
import com.example.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 文件处理服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class FileProcessService {
    
    private final FileInfoRepository fileInfoRepository;
    private final com.example.service.MinioService minioService;
    private final AppConfig appConfig;

    private final HealthCheckService healthCheckService;
    private final UserRepository userRepository;
    
    
    /**
     * 处理未处理的文件，按业务ID分组
     * 
     * @return 按业务ID分组的文件列表
     */
    @Transactional(readOnly = true)
    public Map<String, List<FileInfo>> getUnprocessedFilesGroupedByBusinessId() {
        // 查询所有“待处理”状态的文件（processStatus=1）
        List<FileInfo> unprocessedFiles = fileInfoRepository.findByProcessStatus(1);
        
        log.info("查询到 {} 个未处理的文件", unprocessedFiles.size());
        
        // 按业务ID分组
        Map<String, List<FileInfo>> groupedFiles = unprocessedFiles.stream()
                .collect(Collectors.groupingBy(
                        file -> file.getBusinessId() != null ? file.getBusinessId() : "未分类"
                ));
        
        log.info("按业务ID分组后，共有 {} 个分组", groupedFiles.size());
        
        return groupedFiles;
    }
    
    /**
     * 处理业务逻辑（待实现）
     * 
     * @param businessId 业务ID
     * @param files 该业务ID下的文件列表
     */
    public void processBusinessFiles(String businessId, List<FileInfo> files) {
        log.info("开始处理业务ID: {} 下的 {} 个文件", businessId, files.size());

        try {
            // 根据 files 从 MinIO 下载文件并封装为 MultipartFile 列表
            List<MultipartFile> downloadedFiles = new ArrayList<>();
            for (FileInfo file : files) {
                try (InputStream inputStream = minioService.downloadFile(file.getObjectName())) {
                    // 兼容 Java 8：手动读取 InputStream 到 byte[]
                    java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();
                    byte[] buffer = new byte[8192];
                    int len;
                    while ((len = inputStream.read(buffer)) != -1) {
                        baos.write(buffer, 0, len);
                    }
                    byte[] bytes = baos.toByteArray();

                    MultipartFile multipartFile = new MultipartFile() {
                        @Override
                        public String getName() {
                            return file.getOriginalFilename() != null
                                    ? file.getOriginalFilename()
                                    : file.getObjectName();
                        }

                        @Override
                        public String getOriginalFilename() {
                            return file.getOriginalFilename();
                        }

                        @Override
                        public String getContentType() {
                            return file.getContentType();
                        }

                        @Override
                        public boolean isEmpty() {
                            return bytes.length == 0;
                        }

                        @Override
                        public long getSize() {
                            return bytes.length;
                        }

                        @Override
                        public byte[] getBytes() {
                            return bytes;
                        }

                        @Override
                        public InputStream getInputStream() {
                            return new ByteArrayInputStream(bytes);
                        }

                        @Override
                        public void transferTo(java.io.File dest) throws IOException {
                            try (java.io.FileOutputStream fos = new java.io.FileOutputStream(dest)) {
                                fos.write(bytes);
                            }
                        }
                    };

                    downloadedFiles.add(multipartFile);
                }
            }

            // 上传到 Coze，得到文件 ID 列表
            List<String> fileIds = uploadFiles(downloadedFiles);

            // 调用 AI 工作流（如果后续需要用结果，可以在这里解析）
            String aiResultJson = callAiApi(fileIds);
            HealthParseResult parseResult = parseAiResponse(aiResultJson);
            List<HealthCheck> healthChecks = parseResult.getHealthChecks();

            String businessCrmId = files.get(0).getBusinessId();
            // 通过业务ID（CRM ID）查询实际的用户ID，避免把CRM字符串当成数字
            User user = userRepository.findByCrmId(businessCrmId)
                    .orElseThrow(() -> new IllegalStateException("未找到业务ID对应的用户, businessId=" + businessCrmId));
            Long userId = user.getId();

            // 根据 AI 返回的疾病类型标签，更新用户的疾病类型集合
            Set<DiseaseType> aiDiseaseTypes = parseResult.getDiseaseTypes();
            if (aiDiseaseTypes != null && !aiDiseaseTypes.isEmpty()) {
                if (user.getDiseaseTypes() == null) {
                    user.setDiseaseTypes(new HashSet<>());
                }
                // Set.addAll 本身就会去重：已存在的不变，只新增新的疾病类型
                boolean changed = user.getDiseaseTypes().addAll(aiDiseaseTypes);
                if (changed) {
                    userRepository.save(user);
                }
            }

            for (HealthCheck healthCheck : healthChecks) {
                healthCheck.setUserId(userId);
                healthCheckService.saveHealthCheck(healthCheck);
            }
            log.info("业务ID: {} 的 AI 处理结果: {}", businessId, aiResultJson);

            // 处理成功后，将所有文件状态标记为已处理并保存
            for (FileInfo file : files) {
                file.setIsProcessed(true);
                file.setProcessStatus(2);
                fileInfoRepository.save(file);
            }
            log.info("业务ID: {} 下的 {} 个文件已标记为已处理", businessId, files.size());

        } catch (Exception e) {
            log.error("处理业务ID: {} 的文件时发生异常", businessId, e);
            // 处理失败，将所有文件状态重置为未处理
            for (FileInfo file : files) {
                file.setIsProcessed(false);
                file.setProcessStatus(0);
                fileInfoRepository.save(file);
            }
            log.warn("业务ID: {} 下的 {} 个文件因处理失败已重置为未处理状态", businessId, files.size());
        }

        log.info("业务ID: {} 的文件处理完成", businessId);
    }



    private String getToken(){

        String cozeAPIBase = appConfig.getCozeApiBase();
        if (cozeAPIBase == null || cozeAPIBase.isEmpty()) {
            cozeAPIBase = "api.coze.cn";
        }
        String jwtOauthClientID = appConfig.getJwtOauthClientID();
        String jwtOauthPrivateKey = appConfig.getJwtOauthPrivateKey();
        String jwtOauthPublicKeyID = appConfig.getJwtOauthPublicKeyID();
        JWTOAuthClient oauth;
        try {
            oauth = new JWTOAuthClient.JWTOAuthBuilder()
                    .clientID(jwtOauthClientID)
                    .privateKey(jwtOauthPrivateKey)
                    .publicKey(jwtOauthPublicKeyID)
                    .baseURL(cozeAPIBase)
                    .build();
        } catch (Exception e) {
            log.error("创建OAuth客户端失败", e);
            throw new RuntimeException("创建OAuth客户端失败", e);
        }

        return oauth.getAccessToken().getAccessToken();
    }

    private String callAiApi(List<String> fileIds) throws IOException {
        String token = getToken();
        TokenAuth authCli = new TokenAuth(token);
        CozeAPI coze =
                new CozeAPI.Builder()
                        .baseURL(appConfig.getCozeApiBase())
                        .auth(authCli)
                        .readTimeout(100000)
                        .build();

        String workflowID = appConfig.getWorkflowIDcheck();
        Map<String, Object> data = new HashMap<>();
        List<String> input = new ArrayList<>();
        for (String fileId : fileIds) {      
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("file_id", fileId);
            input.add(jsonObject.toJSONString());
        }
        data.put("input", input);
        RunWorkflowReq req = RunWorkflowReq.builder().workflowID(workflowID).isAsync(true).parameters(data).build();

        RunWorkflowResp resp = coze.workflows().runs().create(req);

        String executeID = resp.getExecuteID();
        boolean isFinished = false;
        RetrieveRunHistoryResp historyResp = null;
        WorkflowRunHistory history = null;
        while (!isFinished) {
            historyResp = coze.workflows()
                    .runs()
                    .histories()
                    .retrieve(RetrieveRunHistoryReq.of(workflowID, executeID));
            //System.out.println(historyResp);

            if (historyResp == null || historyResp.getHistories() == null || historyResp.getHistories().isEmpty()) {
                System.out.println("Workflow run history is empty, continue polling...");
                try {
                    TimeUnit.SECONDS.sleep(1);
                } catch (Exception e) {
                    e.printStackTrace();
                }
                continue;
            }

            history = historyResp.getHistories().get(0);
            if (history.getExecuteStatus().equals(WorkflowExecuteStatus.FAIL)) {
                System.out.println("Workflow run failed, reason:" + history.getErrorMessage());
                isFinished = true;
                break;
            } else if (history.getExecuteStatus().equals(WorkflowExecuteStatus.RUNNING)) {
                //System.out.println("Workflow run is running");
                try {
                    TimeUnit.SECONDS.sleep(1);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            } else {
                System.out.println("Workflow run success" + history.getOutput());
                isFinished = true;
                break;
            }
        }

        return history != null ? history.getOutput() : "";
    }


    /**
     * 上传多个文件，返回文件ID列表
     *
     * @param files 要上传的文件列表
     * @return 上传后得到的文件ID列表
     */
    public List<String> uploadFiles(List<MultipartFile> files) throws IOException {
        if (files == null || files.isEmpty()) {
            return new ArrayList<>();
        }

        String token = getToken();
        TokenAuth authCli = new TokenAuth(token);
        CozeAPI coze =
                new CozeAPI.Builder()
                        .baseURL(appConfig.getCozeApiBase())
                        .auth(authCli)
                        .readTimeout(10000)
                        .build();

        List<String> fileIds = new ArrayList<>();
        for (MultipartFile file : files) {
            if (file == null || file.isEmpty()) {
                continue;
            }
            // *** 上传文件 ***//
            com.coze.openapi.client.files.model.FileInfo fileInfo =
                    coze.files()
                            .upload(UploadFileReq.of(file.getName(), file.getBytes()))
                            .getFileInfo();
            fileIds.add(fileInfo.getID());
        }

        return fileIds;
    }

    /**
     * 解析 AI 返回结果，转换为体检结果列表，并提取疾病类型标签
     */
    private HealthParseResult parseAiResponse(String responseJson) throws IOException {
        System.out.println(responseJson);
        System.out.println("--------------------------------");
        // 解析 JSON 响应
        JSONObject jsonResponse = JSONObject.parseObject(responseJson);
        String Output = jsonResponse.getString("Output");
        JSONObject object = JSONObject.parseObject(Output);
        JSONArray output = object.getJSONArray("output");
        List<HealthCheck> healthChecks = new ArrayList<>();
        Set<DiseaseType> diseaseTypes = new HashSet<>();
        for (int i = 0; i < output.size(); i++) {
            JSONObject healthCheckObject = output.getJSONObject(i);
            HealthCheck healthCheck = new HealthCheck();

            // 基本体征
            healthCheck.setHeight(healthCheckObject.getString("height"));
            healthCheck.setWeight(healthCheckObject.getString("weight"));
            healthCheck.setBmi(healthCheckObject.getString("BMI"));
            healthCheck.setSystolicBp(healthCheckObject.getString("systolicBloodPressure"));
            healthCheck.setDiastolicBp(healthCheckObject.getString("diastolicBloodPressure"));
            healthCheck.setPulse(healthCheckObject.getString("pulse"));

            // 血常规
            healthCheck.setWbc(healthCheckObject.getString("WBC"));
            healthCheck.setRbc(healthCheckObject.getString("RBC"));
            healthCheck.setHgb(healthCheckObject.getString("HGB"));
            healthCheck.setPlt(healthCheckObject.getString("PLT"));
            healthCheck.setHct(healthCheckObject.getString("HCT"));

            // 尿常规
            healthCheck.setProteinuria(healthCheckObject.getString("proteinuria"));
            healthCheck.setGlucoseInUrine(healthCheckObject.getString("glucoseInUrine"));
            healthCheck.setOccultBloodUrine(healthCheckObject.getString("occultBloodInUrine"));
            healthCheck.setKetoneBodies(healthCheckObject.getString("ketoneBodies"));

            // 肝肾功能、血脂、血糖
            healthCheck.setAlt(healthCheckObject.getString("ALT"));
            healthCheck.setAst(healthCheckObject.getString("AST"));
            healthCheck.setTbil(healthCheckObject.getString("TBIL"));
            healthCheck.setAlb(healthCheckObject.getString("ALB"));
            healthCheck.setTp(healthCheckObject.getString("TP"));
            healthCheck.setCrea(healthCheckObject.getString("CREA"));
            healthCheck.setBun(healthCheckObject.getString("BUN"));
            healthCheck.setUa(healthCheckObject.getString("UA"));
            healthCheck.setTc(healthCheckObject.getString("TC"));
            healthCheck.setTg(healthCheckObject.getString("TG"));
            healthCheck.setHdlC(healthCheckObject.getString("HDL_C"));
            healthCheck.setLdlC(healthCheckObject.getString("LDL_C"));
            healthCheck.setFpg(healthCheckObject.getString("FPG"));
            healthCheck.setHba1c(healthCheckObject.getString("HbA1c"));

            // 影像和超声
            healthCheck.setEcg(healthCheckObject.getString("ECG"));
            healthCheck.setThyroidUs(healthCheckObject.getString("thyroid_US"));
            healthCheck.setAbdomenUs(healthCheckObject.getString("abdomen_US"));
            healthCheck.setEcho(healthCheckObject.getString("echo"));
            healthCheck.setCarotidUs(healthCheckObject.getString("carotid_US"));
            healthCheck.setChestCt(healthCheckObject.getString("chest_CT"));

            // 肿瘤标志物等
            healthCheck.setAfp(healthCheckObject.getString("AFP"));
            healthCheck.setCea(healthCheckObject.getString("CEA"));
            healthCheck.setPsa(healthCheckObject.getString("PSA"));
            healthCheck.setCa125(healthCheckObject.getString("CA125"));
            healthCheck.setCa199(healthCheckObject.getString("CA19_9"));
            healthCheck.setTct(healthCheckObject.getString("TCT"));
            healthCheck.setHpv(healthCheckObject.getString("HPV"));

            // 甲状腺功能
            healthCheck.setT4(healthCheckObject.getString("T4"));
            healthCheck.setFt4(healthCheckObject.getString("FT4"));
            healthCheck.setT3(healthCheckObject.getString("T3"));
            healthCheck.setFt3(healthCheckObject.getString("FT3"));
            healthCheck.setTsh(healthCheckObject.getString("TSH"));
            healthCheck.setTpoAb(healthCheckObject.getString("TPOAb"));
            healthCheck.setTgAb(healthCheckObject.getString("TGAb"));

            // 其他检验指标
            healthCheck.setHcy(healthCheckObject.getString("HCY"));
            healthCheck.setDdm(healthCheckObject.getString("DDM"));
            healthCheck.setLpa(healthCheckObject.getString("Lpa"));
            
            // 乙肝五项
            healthCheck.setHbsAg(healthCheckObject.getString("HBsAg"));
            healthCheck.setHbsAb(healthCheckObject.getString("HBsAb"));
            healthCheck.setHbeAg(healthCheckObject.getString("HBeAg"));
            healthCheck.setHbeAb(healthCheckObject.getString("HBeAb"));
            healthCheck.setHbcAb(healthCheckObject.getString("HBcAb"));
            
            // 其他传染病抗体
            healthCheck.setHcvAb(healthCheckObject.getString("HCV_Ab") != null ? 
                healthCheckObject.getString("HCV_Ab") : healthCheckObject.getString("HCV-Ab"));
            healthCheck.setHivAb(healthCheckObject.getString("HIV_Ab") != null ? 
                healthCheckObject.getString("HIV_Ab") : healthCheckObject.getString("HIV-Ab"));
            healthCheck.setTpAb(healthCheckObject.getString("TP_Ab") != null ? 
                healthCheckObject.getString("TP_Ab") : healthCheckObject.getString("TP-Ab"));
            
            // 免疫球蛋白和补体
            healthCheck.setIga(healthCheckObject.getString("IgA"));
            healthCheck.setIgg(healthCheckObject.getString("IgG"));
            healthCheck.setIgm(healthCheckObject.getString("IgM"));
            healthCheck.setC3(healthCheckObject.getString("C3"));
            healthCheck.setC4(healthCheckObject.getString("C4"));
            
            // 炎症指标
            healthCheck.setCrp(healthCheckObject.getString("CRP"));
            healthCheck.setEsr(healthCheckObject.getString("ESR"));
            healthCheck.setPct(healthCheckObject.getString("PCT"));
            healthCheck.setAso(healthCheckObject.getString("ASO"));
            
            // 其他
            healthCheck.setFer(healthCheckObject.getString("FER"));

            // 报告时间（如果有）
            healthCheck.setReportTime(healthCheckObject.getString("reportTime"));

            // 疾病类型标签（AI 输出中返回的字段：diseaseType，为数组）
            // 例如: "diseaseType": ["高血压", "糖尿病"]
            JSONArray diseaseTypeArray = healthCheckObject.getJSONArray("diseaseType");
            if (diseaseTypeArray != null) {
                for (int j = 0; j < diseaseTypeArray.size(); j++) {
                    String diseaseTypeStr = diseaseTypeArray.getString(j);
                    DiseaseType diseaseType = parseDiseaseType(diseaseTypeStr);
                    if (diseaseType != null) {
                        diseaseTypes.add(diseaseType);
                    }
                }
            }

            healthChecks.add(healthCheck);
        }

        return new HealthParseResult(healthChecks, diseaseTypes);
    }

    /**
     * 将 AI 返回的疾病类型字符串映射为枚举
     * 可根据实际返回内容补充/调整映射规则
     */
    private DiseaseType parseDiseaseType(String value) {
        if (value == null) {
            return null;
        }
        String v = value.trim();
        if (v.isEmpty()) {
            return null;
        }
        String upper = v.toUpperCase();
        switch (upper) {
            case "HYPERTENSION":
                return DiseaseType.HYPERTENSION;
            case "DIABETES":
                return DiseaseType.DIABETES;
            case "CORONARY_HEART_DISEASE":
                return DiseaseType.CORONARY_HEART_DISEASE;
            case "HYPERLIPIDEMIA":
                return DiseaseType.HYPERLIPIDEMIA;
            case "OBESITY":
                return DiseaseType.OBESITY;
            case "CHRONIC_KIDNEY_DISEASE":
            case "CKD":
                return DiseaseType.CHRONIC_KIDNEY_DISEASE;
            case "CHRONIC_LIVER_DISEASE":
                return DiseaseType.CHRONIC_LIVER_DISEASE;
            case "CHRONIC_OBSTRUCTIVE_PULMONARY_DISEASE":
            case "COPD":
                return DiseaseType.CHRONIC_OBSTRUCTIVE_PULMONARY_DISEASE;
            case "ASTHMA":
                return DiseaseType.ASTHMA;
            case "STROKE":
                return DiseaseType.STROKE;
            case "FATTY_LIVER":
                return DiseaseType.FATTY_LIVER;
            case "GOUT":
                return DiseaseType.GOUT;
            case "OSTEOPOROSIS":
                return DiseaseType.OSTEOPOROSIS;
            case "ANEMIA":
                return DiseaseType.ANEMIA;
            case "HEPATITIS_B":
                return DiseaseType.HEPATITIS_B;
            case "HEPATITIS_C":
                return DiseaseType.HEPATITIS_C;
            default:
                log.warn("未知疾病类型字符串: {}", value);
                return null;
        }
    }

    /**
     * AI 解析结果封装类，包含体检结果列表和疾病类型集合
     */
    private static class HealthParseResult {
        private final List<HealthCheck> healthChecks;
        private final Set<DiseaseType> diseaseTypes;

        private HealthParseResult(List<HealthCheck> healthChecks, Set<DiseaseType> diseaseTypes) {
            this.healthChecks = healthChecks;
            this.diseaseTypes = diseaseTypes;
        }

        private List<HealthCheck> getHealthChecks() {
            return healthChecks;
        }

        private Set<DiseaseType> getDiseaseTypes() {
            return diseaseTypes;
        }
    }
}

