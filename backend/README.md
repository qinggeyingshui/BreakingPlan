# 电梯监控系统后端

本项目是电梯监控系统的后端部分，基于Spring Boot实现，提供电梯数据的管理和监控功能。

## 技术栈

- Java 17
- Spring Boot 3.3.12
- MyBatis 3.0.4
- MySQL 8.0+

## 项目结构

```
src/main/java/com/example/back
├── BackApplication.java        # 应用程序入口
├── controller                  # 控制器层
│   └── ElevatorController.java # 电梯控制器
├── dto                         # 数据传输对象
│   └── ResponseResult.java     # 通用响应结果
├── entity                      # 实体类
│   └── Elevator.java           # 电梯实体
├── exception                   # 异常处理
│   └── GlobalExceptionHandler.java # 全局异常处理器
└── service                     # 服务层
    ├── ElevatorService.java    # 电梯服务接口
    └── impl                    # 服务实现
        └── ElevatorServiceImpl.java # 电梯服务实现
```

## 快速开始

### 环境要求

- JDK 17+
- Maven 3.6+
- MySQL 8.0+

### 数据库设置

1. 创建数据库和表结构

```sql
# 执行src/main/resources/db/elevator.sql脚本
```

### 配置

修改`application.yml`文件中的数据库连接信息：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/elevator?serverTimezone=GMT%2B8&characterEncoding=utf-8&useSSL=false
    username: root
    password: root
```

### 运行

```bash
# 使用Maven运行
mvn spring-boot:run

# 或者构建后运行
mvn clean package
java -jar target/back-0.0.1-SNAPSHOT.jar
```

## API文档

### 电梯管理API

#### 获取所有电梯列表

- **URL**: `/api/elevators`
- **方法**: GET
- **响应示例**:

```json
{
  "code": 200,
  "message": "操作成功",
  "data": [
    {
      "id": 1,
      "name": "电梯1",
      "serialNumber": "SN10001",
      "model": "标准电梯",
      "customer": "客户1",
      "gatewayStatus": "在线",
      "status": "正常"
    }
  ]
}
```

#### 获取电梯详情

- **URL**: `/api/elevators/{id}`
- **方法**: GET
- **参数**: 
  - `id`: 电梯ID
- **响应示例**:

```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "id": 1,
    "name": "电梯1",
    "serialNumber": "SN10001",
    "model": "标准电梯",
    "customer": "客户1",
    "gatewayStatus": "在线",
    "createdAt": "2023-01-01 12:00:00",
    "status": "正常",
    "installDate": "2021-01-01 00:00:00",
    "lastMaintenance": "2023-05-01 00:00:00",
    "currentSpeed": 1.5,
    "currentFloor": 6,
    "currentWeight": 320,
    "mechanical": {
      "inputPower": 2500.0,
      "outputTorque": 120.0,
      "rotationSpeed": 60.0,
      "temperature": 50.0,
      "vibration": 0.8
    },
    "thresholds": {
      "power": 2800.0,
      "torque": 140.0,
      "temperature": 65.0,
      "vibration": 1.2
    }
  }
}
```

#### 添加新电梯

- **URL**: `/api/elevators`
- **方法**: POST
- **请求体示例**:

```json
{
  "name": "新电梯",
  "serialNumber": "SN10011",
  "model": "高速电梯",
  "customer": "新客户",
  "gatewayStatus": "在线",
  "installDate": "2023-01-01 00:00:00"
}
```

#### 更新电梯传感器数据

- **URL**: `/api/elevators/{id}/sensor-data`
- **方法**: PUT
- **参数**: 
  - `id`: 电梯ID
- **请求体示例**:

```json
{
  "inputPower": 2600.0,
  "outputTorque": 125.0,
  "rotationSpeed": 62.0,
  "temperature": 55.0,
  "vibration": 0.9
}
```

#### 更新电梯状态

- **URL**: `/api/elevators/{id}/status`
- **方法**: PUT
- **参数**: 
  - `id`: 电梯ID
  - `status`: 新状态（正常、警告、维修中）

## 注意事项

- 本项目使用内存模拟数据库，重启后数据会丢失
- 实际生产环境中，应该实现真实的数据库持久化
- 可以根据需要扩展更多功能，如用户认证、权限控制等