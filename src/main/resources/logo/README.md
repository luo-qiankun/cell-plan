# Logo 图片说明

请将您的 logo 图片文件放置在此目录下。

## 支持的格式
- PNG 格式：`logo.png`（推荐）
- JPG 格式：`logo.jpg`

## 使用方法
1. 将 logo 图片文件重命名为 `logo.png` 或 `logo.jpg`
2. 将文件放置在此目录（`src/main/resources/logo/`）下
3. 系统会自动在生成的 PDF 和 DOCX 文档开头添加 logo

## 注意事项
- 如果同时存在 `logo.png` 和 `logo.jpg`，系统会优先使用 `logo.png`
- Logo 图片建议尺寸：宽度不超过 600 像素，高度不超过 200 像素
- 如果 logo 文件不存在，系统会跳过添加 logo，不会报错

