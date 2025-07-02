# DeepSeek API 集成说明

## 概述

本项目已集成 DeepSeek API，为乡村职业助手提供智能问答功能。系统会根据用户的霍兰德职业兴趣代码提供个性化的乡村职业发展建议。

## 配置步骤

### 1. 获取 DeepSeek API Key

1. 访问 [DeepSeek 官网](https://www.deepseek.com/)
2. 注册账号并登录
3. 在控制台中创建 API Key
4. 复制生成的 API Key

### 2. 配置环境变量

#### 方式一：设置系统环境变量
```bash
# Windows
set DEEPSEEK_API_KEY=your_actual_api_key_here

# Linux/Mac
export DEEPSEEK_API_KEY=your_actual_api_key_here
```

#### 方式二：直接修改配置文件
编辑 `src/main/resources/application.yml` 文件：
```yaml
deepseek:
  api-key: your_actual_api_key_here  # 替换为实际的API Key
```

### 3. 启动应用

```bash
# 启动后端服务
mvn spring-boot:run

# 或者使用IDE直接运行 BackApplication.java
```

## API 接口说明

### 发送聊天消息

**接口地址：** `POST /api/chat/send`

**请求参数：**
```json
{
  "message": "适合我的乡村职业有哪些？",
  "hollandCode": "RIA"  // 可选，用户的霍兰德代码
}
```

**响应格式：**
```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "message": "根据您的霍兰德代码，推荐以下乡村职业...",
    "success": true,
    "errorMessage": null
  }
}
```

### 健康检查

**接口地址：** `GET /api/chat/health`

**响应格式：**
```json
{
  "code": 200,
  "message": "操作成功",
  "data": "Chat service is running"
}
```

## 功能特性

### 1. 智能提示词系统

系统会根据用户的霍兰德职业兴趣代码自动构建个性化的提示词，包括：

- **R(实用型)**：推荐技术性、操作性的乡村职业
- **I(研究型)**：推荐研究性、学术性的乡村职业
- **A(艺术型)**：推荐创意性、表达性的乡村职业
- **S(社会型)**：推荐服务性、教育性的乡村职业
- **E(企业型)**：推荐管理性、销售性的乡村职业
- **C(常规型)**：推荐事务性、规范性的乡村职业

### 2. 专业领域限制

系统只回答与以下领域相关的问题：
- 乡村职业发展
- 农业技术
- 创业指导
- 技能培训
- 乡村振兴政策

对于无关问题，系统会礼貌地引导用户回到相关话题。

### 3. 错误处理

- API 调用失败时，前端会自动降级到本地模拟回复
- 提供详细的错误信息和日志记录
- 支持重试机制

## 前端集成

前端 `QASystem.vue` 已经集成了 API 调用功能：

```javascript
// 发送消息到后端API
const response = await axios.post('http://localhost:8888/api/chat/send', {
  message: message,
  hollandCode: hollandCode.value ? hollandCode.value.join('') : null
});
```

## 注意事项

1. **API Key 安全**：请勿将 API Key 提交到版本控制系统中
2. **请求频率**：注意 DeepSeek API 的调用频率限制
3. **网络连接**：确保服务器能够访问 DeepSeek API 服务
4. **错误监控**：建议在生产环境中添加详细的日志和监控

## 故障排除

### 常见问题

1. **API Key 无效**
   - 检查 API Key 是否正确配置
   - 确认 API Key 是否有效且未过期

2. **网络连接失败**
   - 检查服务器网络连接
   - 确认防火墙设置允许访问外部API

3. **请求超时**
   - 检查网络延迟
   - 考虑增加请求超时时间

### 日志查看

查看应用日志以获取详细的错误信息：
```bash
# 查看应用日志
tail -f logs/application.log
```

## 扩展功能

可以考虑添加的功能：

1. **对话历史记录**：保存用户的聊天历史
2. **多轮对话支持**：支持上下文相关的对话
3. **个性化推荐**：基于用户行为优化推荐算法
4. **语音交互**：集成语音识别和语音合成
5. **知识库集成**：结合本地知识库提供更准确的答案