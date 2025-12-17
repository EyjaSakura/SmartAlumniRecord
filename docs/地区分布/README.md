# 地区城市管理模块

## 概述
基于2025年中国行政区划数据的地区城市管理模块，支持**省/市/区县/街道**四级结构的导入、分级查询和关键字搜索功能。

## 数据结构
- **第1级**：省/直辖市/自治区（如：内蒙古自治区）
- **第2级**：市/地区（如：呼和浩特市）
- **第3级**：区/县（如：新城区）
- **第4级**：街道/乡镇（如：海拉尔东路街道）

## 数据库建表

执行SQL文件：`docs/sql/tb_city.sql`

```sql
-- 地区城市表结构
CREATE TABLE `tb_city` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `code` VARCHAR(20) NOT NULL COMMENT '地区代码',
    `name` VARCHAR(100) NOT NULL COMMENT '地区名称',
    `post_code` VARCHAR(10) DEFAULT NULL COMMENT '邮政编码',
    `parent_code` VARCHAR(20) DEFAULT NULL COMMENT '父级地区代码',
    `level` TINYINT NOT NULL COMMENT '层级：1-省级, 2-市级, 3-区县级, 4-街道级',
    `full_path` VARCHAR(500) DEFAULT NULL COMMENT '完整路径',
    `sort_order` INT DEFAULT 0 COMMENT '排序号',
    -- 其他字段...
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_code` (`code`),
    KEY `idx_parent_code` (`parent_code`)
);
```

## API接口

### 1. 批量导入地区数据（管理接口）

**接口地址**：`POST /community/city/import`

**说明**：将ChinaCitys2025.json数据批量导入到数据库（会清空现有数据）

**请求体**：
```json
[
    {
        "name": "内蒙古自治区",
        "code": "150000000",
        "post_code": "000000",
        "citys": [
            {
                "name": "呼和浩特市",
                "code": "150100000",
                "post_code": "010000",
                "areas": [
                    {
                        "name": "新城区",
                        "code": "150102000",
                        "post_code": "010030",
                        "towns": [...]
                    }
                ]
            }
        ]
    }
]
```

**响应**：
```json
{
    "code": 200,
    "message": "成功",
    "data": 123456  // 导入的记录数
}
```

### 2. 分级查询地区（核心接口）

**接口地址**：`GET /community/city/children`

**说明**：根据父级代码查询下一级地区，只返回直接子级，避免数据量过大

**请求参数**：
- `parentCode`（可选）：父级地区代码
  - 不传或传空：查询所有省级地区
  - 传入具体代码：查询该地区的下一级

**示例**：
```bash
# 查询所有省级地区
GET /community/city/children

# 查询内蒙古自治区下的所有市
GET /community/city/children?parentCode=150000000

# 查询呼和浩特市下的所有区县
GET /community/city/children?parentCode=150100000

# 查询新城区下的所有街道
GET /community/city/children?parentCode=150102000
```

**响应**：
```json
{
    "code": 200,
    "message": "成功",
    "data": [
        {
            "id": 1,
            "code": "150000000",
            "name": "内蒙古自治区",
            "postCode": "000000",
            "parentCode": null,
            "level": 1,
            "fullPath": "150000000"
        }
    ]
}
```

### 3. 关键字搜索地区

**接口地址**：`GET /community/city/search`

**说明**：根据关键词模糊匹配地区名称或代码

**请求参数**：
- `keyword`（必填）：搜索关键词

**示例**：
```bash
# 搜索包含"呼和浩特"的地区
GET /community/city/search?keyword=呼和浩特

# 搜索代码包含"1501"的地区
GET /community/city/search?keyword=1501
```

**响应**：
```json
{
    "code": 200,
    "message": "成功",
    "data": [
        {
            "id": 2,
            "code": "150100000",
            "name": "呼和浩特市",
            "postCode": "010000",
            "parentCode": "150000000",
            "level": 2,
            "fullPath": "150000000/150100000"
        }
    ]
}
```

## 使用场景

### 场景1：前端级联选择器
```javascript
// 1. 初始化，加载省级列表
const provinces = await fetch('/community/city/children');

// 2. 用户选择省份后，加载该省的市级列表
const cities = await fetch(`/community/city/children?parentCode=${provinceCode}`);

// 3. 用户选择城市后，加载该市的区县列表
const areas = await fetch(`/community/city/children?parentCode=${cityCode}`);

// 4. 用户选择区县后，加载该区县的街道列表
const towns = await fetch(`/community/city/children?parentCode=${areaCode}`);
```

### 场景2：地区搜索和自动补全
```javascript
// 用户输入关键字，实时搜索
const results = await fetch(`/community/city/search?keyword=${userInput}`);
```

## 代码结构

```
├── components/component-common/
│   └── src/main/java/com/szu/alumni/component/common/
│       ├── entity/company/CityEntity.java          # 实体类
│       └── dto/city/
│           ├── request/CityImportRequest.java      # 导入请求DTO
│           └── response/CityResponse.java          # 响应DTO
│
├── components/component-repository/
│   └── src/main/java/com/szu/alumni/component/repository/
│       ├── mapper/CityMapper.java                  # MyBatis Mapper
│       └── dao/company/CityDao.java                # 数据访问层
│
└── application/application-community/
    └── src/main/java/com/szu/alumni/application/community/
        ├── controller/city/CityController.java     # 控制层
        └── service/city/
            ├── CityService.java                    # 服务接口
            └── impl/CityServiceImpl.java           # 服务实现

```

## 特性说明

✅ **分级查询**：只查询下一级，避免数据量过大  
✅ **关键字搜索**：支持名称和代码模糊查询  
✅ **树形结构扁平化**：使用parent_code和full_path快速查询  
✅ **批量导入**：支持JSON数据批量导入  
✅ **事务保证**：导入操作具有事务性  

## 注意事项

1. 导入接口已关闭，如需使用请在Controller中打开注释
2. 数据导入会清空现有数据，请谨慎操作
3. 建议在生产环境给导入接口添加权限控制
4. JSON数据文件较大（约200MB），导入需要一定时间

