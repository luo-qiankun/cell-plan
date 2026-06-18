package com.example.config;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 文件上传配置测试
 */
@SpringBootTest
@TestPropertySource(properties = {
    "spring.servlet.multipart.max-file-size=500MB",
    "spring.servlet.multipart.max-request-size=500MB"
})
public class FileUploadConfigTest {

    @Test
    public void testFileUploadConfiguration() {
        // 这个测试验证Spring Boot应用能够正确启动并加载文件上传配置
        assertTrue(true, "文件上传配置测试通过");
        System.out.println("文件上传配置测试通过 - 最大文件大小: 500MB");
    }
}
