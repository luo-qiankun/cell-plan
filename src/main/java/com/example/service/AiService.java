package com.example.service;

import com.alibaba.fastjson.JSONObject;
import com.coze.openapi.client.files.UploadFileReq;
import com.coze.openapi.client.files.model.FileInfo;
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
import com.example.dto.AiResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class AiService {

    private final AppConfig appConfig;

    public AiResponse analyzeHealthReport(List<String> fileIds, String style) throws Exception {
            String response = callAiApi(fileIds, style);
            return parseAiResponse(response);
    }

    public String analyzeTrend(String trend) throws Exception {
        String response = callAiApiTrend(trend);
        return parseAiResponseTrend(response);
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

    private String callAiApi(List<String> fileIds, String style) throws IOException {
        String token = getToken();
        TokenAuth authCli = new TokenAuth(token);
        CozeAPI coze =
                new CozeAPI.Builder()
                        .baseURL(appConfig.getCozeApiBase())
                        .auth(authCli)
                        .readTimeout(100000)
                        .build();

        String workflowID = getWorkflowIdByStyle(style);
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
        RetrieveRunHistoryResp historyResp = new RetrieveRunHistoryResp();
        WorkflowRunHistory history = null;
        while (!isFinished) {
            historyResp =
                    coze.workflows()
                            .runs()
                            .histories()
                            .retrieve(RetrieveRunHistoryReq.of(workflowID, executeID));
            //System.out.println(historyResp);
            if (historyResp == null || historyResp.getHistories() == null || historyResp.getHistories().isEmpty()) {
                log.warn("Workflow run history is empty, continue polling...");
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

        String outputResult = history != null ? history.getOutput() : null;
        if (outputResult == null) {
            throw new IllegalStateException("AI执行历史为空或未返回输出");
        }
        return outputResult;
    }

    private String callAiApiTrend(String trend) throws IOException {
        String token = getToken();
        TokenAuth authCli = new TokenAuth(token);
        CozeAPI coze =
                new CozeAPI.Builder()
                        .baseURL(appConfig.getCozeApiBase())
                        .auth(authCli)
                        .readTimeout(100000)
                        .build();

        String workflowID = appConfig.getWorkflowIDtrend();
        Map<String, Object> data = new HashMap<>();
        data.put("input", trend);
        RunWorkflowReq req = RunWorkflowReq.builder().workflowID(workflowID).isAsync(true).parameters(data).build();

        RunWorkflowResp resp = coze.workflows().runs().create(req);

        String executeID = resp.getExecuteID();
        boolean isFinished = false;
        RetrieveRunHistoryResp historyResp = new RetrieveRunHistoryResp();
        WorkflowRunHistory history = null;
        while (!isFinished) {
            historyResp =
                    coze.workflows()
                            .runs()
                            .histories()
                            .retrieve(RetrieveRunHistoryReq.of(workflowID, executeID));
            //System.out.println(historyResp);
            if (historyResp == null || historyResp.getHistories() == null || historyResp.getHistories().isEmpty()) {
                log.warn("Workflow run history is empty, continue polling...");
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

        String outputResult = history != null ? history.getOutput() : null;
        if (outputResult == null) {
            throw new IllegalStateException("AI执行历史为空或未返回输出");
        }
        return outputResult;
    }

    private String getWorkflowIdByStyle(String style) {
        if ("口语".equals(style)) {
            return appConfig.getWorkflowID1();
        }
        if ("幽默".equals(style)) {
            return appConfig.getWorkflowID2();
        }
        return appConfig.getWorkflowID();
    }

    public String uploadFile(MultipartFile file) throws IOException {
        String token = getToken();
        TokenAuth authCli = new TokenAuth(token);
        CozeAPI coze =
                new CozeAPI.Builder()
                        .baseURL(appConfig.getCozeApiBase())
                        .auth(authCli)
                        .readTimeout(10000)
                        .build();
        // *** 上传文件 ***//
        FileInfo fileInfo = coze.files().upload(UploadFileReq.of(file.getName(), file.getBytes())).getFileInfo();
        return fileInfo.getID();
    }

    private AiResponse parseAiResponse(String responseJson) throws IOException {
        // 解析 JSON 响应
        if (responseJson == null || responseJson.trim().isEmpty()) {
            throw new IllegalArgumentException("AI响应为空");
        }

        JSONObject jsonResponse = JSONObject.parseObject(responseJson);
        if (jsonResponse == null) {
            throw new IllegalArgumentException("AI响应不是有效JSON: " + responseJson);
        }

        String Output = jsonResponse.getString("Output");
        if (Output == null) {
            throw new IllegalArgumentException("AI响应缺少Output字段: " + responseJson);
        }

        JSONObject object = JSONObject.parseObject(Output);
        if (object == null) {
            throw new IllegalArgumentException("AI响应Output字段不是有效JSON: " + Output);
        }

        JSONObject output = object.getJSONObject("output");
        if (output == null) {
            throw new IllegalArgumentException("AI响应缺少output对象: " + object);
        }
        
        AiResponse response = new AiResponse();
        
        // 从 output 对象中提取各个字段
        response.setName(output.getString("name"));
        response.setAddress(output.getString("address"));
        response.setAge(output.getString("age"));
        response.setBloodPressure(output.getString("bloodPressure"));
        response.setContact(output.getString("contact"));
        response.setExaminationDate(output.getString("examinationDate"));
        response.setGender(output.getString("gender"));
        response.setHeight(output.getString("height"));
        response.setWeight(output.getString("weight"));
        
        // 设置markdownContent字段
        String markdownContent = output.getString("markdownContent");
        response.setMarkdownContent(markdownContent);

        // 设置nonInterventionConsequences字段（不干预的后果）
        String nonInterventionConsequences = output.getString("non_intervention_consequences");
        if (nonInterventionConsequences == null || nonInterventionConsequences.trim().isEmpty()) {
            // 兼容另一种可能的驼峰字段名
            nonInterventionConsequences = output.getString("nonInterventionConsequences");
        }
        response.setNonInterventionConsequences(nonInterventionConsequences);
        
        return response;
    }

    private String parseAiResponseTrend(String responseJson) throws IOException {
                // 解析 JSON 响应
                if (responseJson == null || responseJson.trim().isEmpty()) {
                    throw new IllegalArgumentException("AI响应为空");
                }
        
                JSONObject jsonResponse = JSONObject.parseObject(responseJson);
                if (jsonResponse == null) {
                    throw new IllegalArgumentException("AI响应不是有效JSON: " + responseJson);
                }
        
                String Output = jsonResponse.getString("Output");
                if (Output == null) {
                    throw new IllegalArgumentException("AI响应缺少Output字段: " + responseJson);
                }
        
                JSONObject object = JSONObject.parseObject(Output);
                if (object == null) {
                    throw new IllegalArgumentException("AI响应Output字段不是有效JSON: " + Output);
                }
        
                JSONObject output = object.getJSONObject("output");
                if (output == null) {
                    throw new IllegalArgumentException("AI响应缺少output对象: " + object);
                }
                return output.getString("health_trend");
    }
} 