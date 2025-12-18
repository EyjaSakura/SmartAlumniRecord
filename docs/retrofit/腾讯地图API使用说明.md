# 腾讯地图 API 使用说明

## 一、概述

本文档说明如何使用已集成的腾讯地图行政区划API，包括获取省市区列表、获取下级行政区划、行政区划搜索等功能。

## 二、配置

### 2.1 添加依赖

在需要使用的应用模块 `pom.xml` 中添加：

```xml
<dependency>
    <groupId>com.szu.alumni</groupId>
    <artifactId>component-retrofit</artifactId>
</dependency>
```

### 2.2 配置 API Key

在 `application.yml` 或 Nacos 配置中心添加：

```yaml
tencent:
  map:
    # 腾讯地图API基础URL（可选，默认：https://apis.map.qq.com）
    base-url: https://apis.map.qq.com
    # 腾讯地图API密钥（必填）
    api-key: YOUR_TENCENT_MAP_API_KEY
```

**获取 API Key 步骤：**
1. 访问 [腾讯位置服务控制台](https://lbs.qq.com/console/mykey.html)
2. 注册/登录账号
3. 创建应用并获取 Key
4. 启用「WebServiceAPI」服务

## 三、快速开始

### 3.1 注入客户端

```java
@Service
public class DistrictService {

    @Resource
    private TencentMapClient tencentMapClient;
    
    // 使用方法见下文
}
```

### 3.2 获取全国省级列表

```java
/**
 * 获取全国省级列表
 */
public List<DistrictInfo> getProvinceList() {
    return tencentMapClient.getProvinceList();
}
```

### 3.3 获取指定省份的城市列表

```java
/**
 * 获取广东省的城市列表
 */
public List<DistrictInfo> getGuangdongCities() {
    // 广东省的adcode是440000
    return tencentMapClient.getDistrictChildren("440000");
}
```

### 3.4 搜索行政区划

```java
/**
 * 根据关键词搜索
 */
public List<DistrictInfo> searchByKeyword() {
    return tencentMapClient.searchDistrict("深圳");
}

/**
 * 根据adcode查询
 */
public List<DistrictInfo> searchByAdcode() {
    return tencentMapClient.searchDistrict("440300");
}
```

## 四、完整API说明

### 4.1 获取省市区列表

**方法签名：**

```java
// 完整版：自定义参数
List<DistrictInfo> getDistrictList(DistrictListRequest request);

// 简化版：使用默认参数（返回三级省市区列表）
List<DistrictInfo> getDistrictList();
```

**使用示例：**

```java
// 简化版
List<DistrictInfo> districts = tencentMapClient.getDistrictList();

// 完整版
DistrictListRequest request = DistrictListRequest.builder()
        .structType("1")  // 1:新结构（省市区实际归属嵌套）
        .output("json")
        .build();
List<DistrictInfo> districts = tencentMapClient.getDistrictList(request);
```

### 4.2 获取下级行政区划

**方法签名：**

```java
// 完整版：自定义参数
List<DistrictInfo> getDistrictChildren(DistrictChildrenRequest request);

// 简化版：只传父级ID
List<DistrictInfo> getDistrictChildren(String parentId);

// 特殊版：获取全国省级列表
List<DistrictInfo> getProvinceList();
```

**使用示例：**

```java
// 获取省级列表
List<DistrictInfo> provinces = tencentMapClient.getProvinceList();

// 获取广东省的城市列表
List<DistrictInfo> cities = tencentMapClient.getDistrictChildren("440000");

// 获取深圳市的区县列表
List<DistrictInfo> districts = tencentMapClient.getDistrictChildren("440300");

// 完整版：获取带轮廓的区县列表
DistrictChildrenRequest request = DistrictChildrenRequest.builder()
        .id("440300")         // 深圳市
        .getPolygon(2)        // 2:支持多种抽稀粒度
        .maxOffset(1000)      // 1000米抽稀精度
        .output("json")
        .build();
List<DistrictInfo> districtsWithPolygon = tencentMapClient.getDistrictChildren(request);
```

### 4.3 行政区划搜索

**方法签名：**

```java
// 完整版：自定义参数
List<DistrictInfo> searchDistrict(DistrictSearchRequest request);

// 简化版：只传关键词
List<DistrictInfo> searchDistrict(String keyword);

// 批量查询：传入多个adcode（逗号分隔）
List<DistrictInfo> getDistrictsByAdcodes(String adcodes);

// 获取单个行政区划（含轮廓）
DistrictInfo getDistrictWithPolygon(String adcode, Integer getPolygon, Integer maxOffset);
```

**使用示例：**

```java
// 简化版：关键词搜索
List<DistrictInfo> results1 = tencentMapClient.searchDistrict("深圳");
List<DistrictInfo> results2 = tencentMapClient.searchDistrict("440300");

// 批量查询：查询多个城市
String adcodes = "110000,310000,440300";  // 北京、上海、深圳
List<DistrictInfo> cities = tencentMapClient.getDistrictsByAdcodes(adcodes);

// 获取带轮廓的行政区划
DistrictInfo shenzhen = tencentMapClient.getDistrictWithPolygon(
    "440300",   // 深圳市adcode
    2,          // 支持多种抽稀粒度
    1000        // 1000米抽稀精度
);

// 完整版：自定义搜索
DistrictSearchRequest request = DistrictSearchRequest.builder()
        .keyword("深圳")
        .getPolygon(0)       // 0:不返回轮廓
        .output("json")
        .build();
List<DistrictInfo> results = tencentMapClient.searchDistrict(request);
```

## 五、数据结构说明

### 5.1 DistrictInfo（行政区划信息）

```java
{
    "id": "440300",                      // 行政区划唯一标识（adcode）
    "name": "深圳",                      // 简称
    "fullName": "深圳市",                // 全称
    "level": 2,                          // 级别：1-省级，2-市级，3-区县级，4-乡镇/街道
    "location": {                        // 中心点坐标
        "lat": 22.543099,                // 纬度
        "lng": 114.057868                // 经度
    },
    "pinyin": ["shen", "zhen"],         // 拼音
    "cidx": [0, 1, 2],                  // 子级行政区划在下级数组中的下标位置
    "districts": [...],                  // 下级行政区划列表（新版API）
    "polygon": [[...], [...]],          // 行政区划轮廓点串
    "address": "广东省深圳市"            // 完整区划信息（仅搜索接口返回）
}
```

### 5.2 行政区划代码（adcode）规则

代码共 6 位，前两位代表省（一级）、中间两位为市/地区（二级），最后两位为区县（三级）

**示例：**
- **省级**：前两位有值，后4位置0
  - 河北省：`130000`
  
- **市/地区**：前4位有值，最后两位置0
  - 河北省保定市：`130600`
  
- **区县**：6位全有值
  - 河北省保定市涿州市：`130681`
  
- **直辖市、香港、澳门**：同省级
  - 北京：`110000`
  - 东城区：`110101`（直接为区级，没有二级填充）
  
- **省直辖县**：第3、4位为90
  - 示例：`469001`
  
- **特殊城市**：东莞市、中山市、儋州市、嘉峪关市因其下无区县级，增加了末位为99的同名子级
  - 东莞市：`441900`
  - 东莞市（子级）：`441999`

## 六、实战示例

### 6.1 构建省市区三级联动数据

```java
@Service
public class DistrictService {

    @Resource
    private TencentMapClient tencentMapClient;

    /**
     * 获取省市区三级联动数据
     */
    public List<DistrictInfo> getCascadeData() {
        // 方式1：使用list接口（推荐，数据完整）
        return tencentMapClient.getDistrictList();
        
        // 方式2：逐级获取
        // List<DistrictInfo> provinces = tencentMapClient.getProvinceList();
        // for (DistrictInfo province : provinces) {
        //     List<DistrictInfo> cities = tencentMapClient.getDistrictChildren(province.getId());
        //     // ... 继续获取区县
        // }
    }
}
```

### 6.2 根据用户输入搜索城市

```java
/**
 * 智能搜索城市
 */
public List<DistrictInfo> searchCity(String keyword) {
    // 搜索关键词可以是：
    // 1. 中文名称：深圳、深圳市、广东省深圳市
    // 2. adcode：440300
    List<DistrictInfo> results = tencentMapClient.searchDistrict(keyword);
    
    // 过滤出市级行政区划
    return results.stream()
            .filter(d -> d.getLevel() != null && d.getLevel() == 2)
            .collect(Collectors.toList());
}
```

### 6.3 获取指定城市的区县边界

```java
/**
 * 获取深圳市各区的边界数据（用于地图展示）
 */
public List<DistrictInfo> getShenzhenDistrictsWithBoundary() {
    DistrictChildrenRequest request = DistrictChildrenRequest.builder()
            .id("440300")         // 深圳市adcode
            .getPolygon(2)        // 2:支持多种抽稀粒度
            .maxOffset(500)       // 500米抽稀精度
            .output("json")
            .build();
    
    return tencentMapClient.getDistrictChildren(request);
}
```

### 6.4 地址解析：从完整地址提取行政区划

```java
/**
 * 从地址中提取行政区划信息
 */
public DistrictInfo extractDistrictFromAddress(String address) {
    // 地址示例："广东省深圳市南山区科技园"
    
    // 尝试匹配关键词
    String[] keywords = {"深圳", "南山"};
    
    for (String keyword : keywords) {
        List<DistrictInfo> results = tencentMapClient.searchDistrict(keyword);
        if (!results.isEmpty()) {
            // 返回最匹配的结果
            return results.get(0);
        }
    }
    
    return null;
}
```

## 七、最佳实践

### 7.1 错误处理

```java
@Service
public class DistrictService {

    @Resource
    private TencentMapClient tencentMapClient;

    public List<DistrictInfo> getProvinceListSafe() {
        try {
            return tencentMapClient.getProvinceList();
        } catch (BusinessException e) {
            log.error("获取省级列表失败：{}", e.getMessage());
            // 返回空列表或缓存数据
            return Collections.emptyList();
        }
    }
}
```

### 7.2 结果缓存

```java
@Service
public class DistrictService {

    @Resource
    private TencentMapClient tencentMapClient;
    
    @Cacheable(value = "district:list", key = "'all'", unless = "#result == null")
    public List<DistrictInfo> getDistrictListCached() {
        return tencentMapClient.getDistrictList();
    }
    
    @Cacheable(value = "district:children", key = "#parentId", unless = "#result == null")
    public List<DistrictInfo> getDistrictChildrenCached(String parentId) {
        return tencentMapClient.getDistrictChildren(parentId);
    }
}
```

### 7.3 数据转换

```java
/**
 * 将DistrictInfo转换为前端需要的格式
 */
public List<CascaderOption> convertToCascaderOptions(List<DistrictInfo> districts) {
    return districts.stream()
            .map(d -> CascaderOption.builder()
                    .value(d.getId())
                    .label(d.getName())
                    .children(d.getDistricts() != null ? 
                            convertToCascaderOptions(d.getDistricts()) : null)
                    .build())
            .collect(Collectors.toList());
}

@Data
@Builder
static class CascaderOption {
    private String value;
    private String label;
    private List<CascaderOption> children;
}
```

## 八、常见问题

### Q1: 如何获取四级乡镇/街道数据？

使用 `getDistrictChildren` 接口，传入三级区县的adcode：

```java
// 获取南山区的街道列表
List<DistrictInfo> streets = tencentMapClient.getDistrictChildren("440305");
```

### Q2: 如何处理直辖市的数据结构？

直辖市（北京、上海、重庆、天津）在数据结构中直接为区级，没有二级填充：

```java
// 北京的adcode是110000
List<DistrictInfo> beijingDistricts = tencentMapClient.getDistrictChildren("110000");
// 返回：东城区、西城区等
```

### Q3: 轮廓数据如何使用？

轮廓数据是经纬度点串，可用于地图绘制行政区划边界：

```java
DistrictInfo district = tencentMapClient.getDistrictWithPolygon("440300", 2, 1000);
List<List<Double>> polygon = district.getPolygon();
// polygon格式：[[lng1,lat1,lng2,lat2,...], [...]]
// 每个内层数组是一个多边形的点串
```

### Q4: 如何判断返回的数据版本？

检查响应中的 `dataVersion` 字段：

```java
// 如果需要直接访问响应对象，使用HTTP客户端
TencentMapResponse<List<DistrictInfo>> response = 
    tencentMapHttpClient.getDistrictList(apiKey, "1", "json", null);
Integer dataVersion = response.getDataVersion();
```

## 九、参考链接

- [腾讯位置服务官网](https://lbs.qq.com/)
- [行政区划API文档](https://lbs.qq.com/service/webService/webServiceGuide/webServiceDistrict)
- [控制台](https://lbs.qq.com/console/mykey.html)

---

**文档版本**: v1.0  
**更新日期**: 2025-12-17  
**维护者**: SZU Alumni Team

