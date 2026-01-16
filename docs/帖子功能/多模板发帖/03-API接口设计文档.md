# 多模板发帖 API 接口设计文档

## 一、接口概览

| 接口名称 | 请求方法 | 接口路径 | 说明 |
|---------|---------|---------|------|
| 发布帖子 | POST | /community/posts | 支持所有模板类型 |
| 分页查询帖子 | POST | /community/posts/page | 支持按模板类型筛选 |
| 查询帖子详情 | GET | /community/posts/{postId} | 返回模板扩展数据 |
| 编辑帖子 | PUT | /community/posts/{postId} | 支持修改模板数据 |

---

## 二、发布帖子接口

### 2.1 普通动态发布

**接口路径**：`POST /community/posts`

**请求示例**：

```json
{
  "title": "今天去深圳大学图书馆打卡",
  "cover": "https://example.com/cover.jpg",
  "contentBlocks": [
    {
      "type": "TEXT",
      "content": "今天天气真好，来图书馆学习啦！"
    },
    {
      "type": "IMAGE",
      "url": "https://example.com/image1.jpg"
    }
  ],
  "templateType": "NORMAL",
  "postType": "NORMAL",
  "location": "深圳大学图书馆",
  "longitude": 113.936644,
  "latitude": 22.534892,
  "tags": ["校园生活", "学习分享"]
}
```

**响应示例**：

```json
{
  "code": 200,
  "message": "发布成功",
  "data": 123456
}
```

---

### 2.2 闲置集市发布

**接口路径**：`POST /community/posts`

**请求示例（出售）**：

```json
{
  "title": "收自动化专业大一第二学期所有教材",
  "cover": "",
  "contentBlocks": [
    {
      "type": "TEXT",
      "content": "收自动化专业大一第二学期所有教材，有意者请联系！"
    },
    {
      "type": "IMAGE",
      "url": "https://example.com/book.jpg"
    }
  ],
  "templateType": "MARKET",
  "postType": "NORMAL",
  "location": "深圳大学",
  "tags": ["教材资料"],
  
  // 闲置集市特有字段
  "marketType": "BUY",
  "price": 999.00,
  "originalPrice": null,
  "contactMethod": "微信",
  "contactValue": "xiaoming123",
  "category": "教材资料",
  "condition": null,
  "campus": "粤海校区",
  "tradingMethod": "面交",
  "isNegotiable": true
}
```

**请求示例（免费赠送）**：

```json
{
  "title": "毕业大甩卖，8折出售全新台灯",
  "cover": "https://example.com/lamp.jpg",
  "contentBlocks": [
    {
      "type": "TEXT",
      "content": "全新台灯，原价299，现在只要199！"
    },
    {
      "type": "IMAGE",
      "url": "https://example.com/lamp.jpg"
    }
  ],
  "templateType": "MARKET",
  "postType": "NORMAL",
  
  // 闲置集市特有字段
  "marketType": "SELL",
  "price": 199.00,
  "originalPrice": 299.00,
  "contactMethod": "微信",
  "contactValue": "xiaoming123",
  "category": "生活用品",
  "condition": "全新",
  "campus": "粤海校区",
  "tradingMethod": "面交/邮寄",
  "isNegotiable": false
}
```

**字段说明**：

| 字段 | 类型 | 必填 | 说明 | 示例 |
|-----|------|------|------|------|
| marketType | String | 是 | 交易类型 | SELL-出售, BUY-求购, FREE-免费赠送 |
| price | BigDecimal | 否 | 价格（元） | 199.00 |
| originalPrice | BigDecimal | 否 | 原价（元） | 299.00 |
| contactMethod | String | 是 | 联系方式类型 | 微信/QQ/手机 |
| contactValue | String | 是 | 联系方式值 | xiaoming123 |
| category | String | 是 | 商品分类 | 教材资料/电子数码/生活用品/其他 |
| condition | String | 否 | 成色描述 | 全新/九成新/八成新 |
| campus | String | 否 | 所属校区 | 粤海校区/丽湖校区 |
| tradingMethod | String | 否 | 交易方式 | 面交/邮寄/自提 |
| isNegotiable | Boolean | 否 | 是否可议价 | true/false |

---

### 2.3 找搭子发布

**接口路径**：`POST /community/posts`

**请求示例（学习）**：

```json
{
  "title": "有国考过招的同学吗，想找一个搭子互相监督，练习面试",
  "cover": "",
  "contentBlocks": [
    {
      "type": "TEXT",
      "content": "有国考过招的同学吗，想找一个搭子互相监督，练习面试，我女生，在南区，一起练习"
    }
  ],
  "templateType": "PARTNER",
  "postType": "NORMAL",
  "tags": ["学习"],
  
  // 找搭子特有字段
  "partnerType": "STUDY",
  "activityTime": "2024-01-15 14:00:00",
  "activityEndTime": "2024-01-15 16:00:00",
  "activityLocation": "图书馆三楼自习室",
  "peopleNeeded": 1,
  "currentPeople": 1,
  "genderRequirement": "不限",
  "contactMethod": "微信",
  "contactValue": "xiaoming123",
  "description": "一起准备期末考试，互相监督",
  "campus": "粤海校区"
}
```

**请求示例（拼车）**：

```json
{
  "title": "有人明天下午一点一起去MIXC VILLA吗？万象港湾购物中心（缺2）一人房租",
  "cover": "",
  "contentBlocks": [
    {
      "type": "TEXT",
      "content": "有人明天下午一点一起去MIXC VILLA吗？万象港湾购物中心（缺2）一人房租，有意请联系！"
    }
  ],
  "templateType": "PARTNER",
  "postType": "NORMAL",
  "tags": ["拼车"],
  
  // 找搭子特有字段
  "partnerType": "CARPOOL",
  "activityTime": "2024-01-15 13:00:00",
  "activityLocation": "深圳大学南门",
  "peopleNeeded": 2,
  "currentPeople": 1,
  "genderRequirement": "不限",
  "contactMethod": "微信",
  "contactValue": "xiaoming123",
  "description": "一起拼车去万象港湾",
  "campus": "粤海校区"
}
```

**字段说明**：

| 字段 | 类型 | 必填 | 说明 | 示例 |
|-----|------|------|------|------|
| partnerType | String | 是 | 活动类型 | CARPOOL-拼车, GROUP_BUY-拼单, LEISURE-休闲, STUDY-学习, SPORTS-运动, MEAL-干饭, TRAVEL-旅行, OTHER-其他 |
| activityTime | DateTime | 是 | 活动时间 | 2024-01-15 14:00:00 |
| activityEndTime | DateTime | 否 | 结束时间 | 2024-01-15 16:00:00 |
| activityLocation | String | 是 | 活动地点 | 图书馆三楼自习室 |
| peopleNeeded | Integer | 是 | 需要人数 | 2 |
| currentPeople | Integer | 否 | 当前人数 | 1 |
| genderRequirement | String | 否 | 性别要求 | 不限/男/女 |
| contactMethod | String | 是 | 联系方式类型 | 微信/QQ/手机 |
| contactValue | String | 是 | 联系方式值 | xiaoming123 |
| description | String | 否 | 活动说明 | 一起准备期末考试 |
| campus | String | 否 | 所属校区 | 粤海校区/丽湖校区 |

---

### 2.4 失物招领发布

**接口路径**：`POST /community/posts`

**请求示例（失物招领-我捡到了）**：

```json
{
  "title": "在丽湖图书馆捡到一块黑色表盘，零一一",
  "cover": "https://example.com/watch.jpg",
  "contentBlocks": [
    {
      "type": "TEXT",
      "content": "在丽湖图书馆到了一块黑色表盘，零一一..."
    },
    {
      "type": "IMAGE",
      "url": "https://example.com/watch.jpg"
    }
  ],
  "templateType": "LOST_FOUND",
  "postType": "NORMAL",
  "tags": ["失物招领"],
  
  // 失物招领特有字段
  "lostFoundType": "LOST",
  "itemCategory": "数码产品",
  "itemName": "黑色智能手表",
  "lostLocation": "图书馆二楼",
  "lostTime": "2024-01-10 15:30:00",
  "campus": "粤海校区",
  "contactMethod": "微信",
  "contactValue": "xiaoming123",
  "features": "卡片右上角有划痕",
  "reward": null
}
```

**请求示例（寻物启事-我丢失了）**：

```json
{
  "title": "寻找丢失的校园卡",
  "cover": "",
  "contentBlocks": [
    {
      "type": "TEXT",
      "content": "今天在操场丢失了校园卡，卡号77024247186205，如有捡到请联系我，万分感谢！"
    }
  ],
  "templateType": "LOST_FOUND",
  "postType": "NORMAL",
  "tags": ["寻物启事"],
  
  // 失物招领特有字段
  "lostFoundType": "FOUND",
  "itemCategory": "校卡",
  "itemName": "深圳大学学生卡",
  "lostLocation": "体育场",
  "lostTime": "2024-01-10 16:00:00",
  "campus": "粤海校区",
  "contactMethod": "微信",
  "contactValue": "xiaoming123",
  "features": "卡号77024247186205",
  "reward": "现金酬谢50元"
}
```

**字段说明**：

| 字段 | 类型 | 必填 | 说明 | 示例 |
|-----|------|------|------|------|
| lostFoundType | String | 是 | 类型 | LOST-失物招领（我捡到了）, FOUND-寻物启事（我丢失了） |
| itemCategory | String | 是 | 物品类别 | 校卡/身份证/数码产品/生活用品/学习用品/其他 |
| itemName | String | 是 | 物品名称 | 深圳大学学生卡 |
| lostLocation | String | 是 | 丢失/拾取地点 | 图书馆二楼 |
| lostTime | DateTime | 是 | 丢失/拾取时间 | 2024-01-10 15:30:00 |
| campus | String | 否 | 所属校区 | 粤海校区/丽湖校区 |
| contactMethod | String | 是 | 联系方式类型 | 微信/QQ/手机 |
| contactValue | String | 是 | 联系方式值 | xiaoming123 |
| features | String | 否 | 物品特征 | 卡片右上角有划痕 |
| reward | String | 否 | 酬谢说明 | 现金酬谢50元 |

---

## 三、查询接口

### 3.1 分页查询帖子列表

**接口路径**：`POST /community/posts/page`

**请求参数**：

```json
{
  "pageNum": 1,
  "pageSize": 10,
  "sortBy": "CREATE_TIME",
  "templateType": "MARKET",  // 可选，按模板类型筛选
  "tags": ["教材资料"],       // 可选，按标签筛选
  "keyword": "教材"          // 可选，关键词搜索
}
```

**响应示例**：

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "records": [
      {
        "postId": 123456,
        "userId": 1001,
        "nickname": "小明",
        "avatar": "https://example.com/avatar.jpg",
        "title": "收自动化专业大一第二学期所有教材",
        "cover": "",
        "contentPreview": "收自动化专业大一第二学期所有教材，有意者请联系！",
        "templateType": "MARKET",
        "extraData": {
          "marketType": "BUY",
          "price": 999.00,
          "category": "教材资料",
          "contactMethod": "微信",
          "campus": "粤海校区"
        },
        "location": "深圳大学",
        "tags": ["教材资料"],
        "viewCount": 256,
        "likeCount": 42,
        "commentCount": 13,
        "shareCount": 5,
        "isLiked": false,
        "createTime": "2024-01-15 10:30:00"
      }
    ],
    "total": 100,
    "pageNum": 1,
    "pageSize": 10
  }
}
```

---

### 3.2 查询帖子详情

**接口路径**：`GET /community/posts/{postId}`

**响应示例（闲置集市）**：

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "postId": 123456,
    "userId": 1001,
    "nickname": "小明",
    "avatar": "https://example.com/avatar.jpg",
    "userType": "STUDENT",
    "title": "收自动化专业大一第二学期所有教材",
    "cover": "",
    "content": "收自动化专业大一第二学期所有教材，有意者请联系！",
    "contentBlocks": [
      {
        "type": "TEXT",
        "content": "收自动化专业大一第二学期所有教材，有意者请联系！"
      }
    ],
    "templateType": "MARKET",
    "extraData": {
      "marketType": "BUY",
      "price": 999.00,
      "originalPrice": null,
      "contactMethod": "微信",
      "contactValue": "xiaoming123",
      "category": "教材资料",
      "condition": null,
      "campus": "粤海校区",
      "tradingMethod": "面交",
      "isNegotiable": true
    },
    "postType": "NORMAL",
    "location": "深圳大学",
    "tags": ["教材资料"],
    "viewCount": 256,
    "likeCount": 42,
    "commentCount": 13,
    "shareCount": 5,
    "isLiked": false,
    "isAuthor": false,
    "canEdit": false,
    "canDelete": false,
    "status": "NORMAL",
    "createTime": "2024-01-15 10:30:00",
    "updateTime": "2024-01-15 10:30:00"
  }
}
```

**响应示例（找搭子）**：

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "postId": 123457,
    "userId": 1002,
    "nickname": "小红",
    "avatar": "https://example.com/avatar2.jpg",
    "title": "有国考过招的同学吗",
    "templateType": "PARTNER",
    "extraData": {
      "partnerType": "STUDY",
      "activityTime": "2024-01-15 14:00:00",
      "activityEndTime": "2024-01-15 16:00:00",
      "activityLocation": "图书馆三楼自习室",
      "peopleNeeded": 1,
      "currentPeople": 1,
      "genderRequirement": "不限",
      "contactMethod": "微信",
      "contactValue": "xiaohong456",
      "description": "一起准备期末考试，互相监督",
      "campus": "粤海校区"
    },
    // ... 其他字段同上
  }
}
```

---

## 四、前端对接说明

### 4.1 发布流程

1. **选择模板**：用户选择发布类型（普通动态/闲置集市/找搭子/失物招领）
2. **填写表单**：根据 `templateType` 展示对应的表单字段
3. **提交数据**：将所有字段（包括扩展字段）提交到 `/community/posts` 接口
4. **后端处理**：后端根据 `templateType` 将扩展字段存入 `extraData`

### 4.2 展示流程

1. **获取数据**：调用查询接口，获取帖子数据
2. **判断模板**：根据 `templateType` 判断帖子类型
3. **渲染卡片**：根据模板类型渲染对应的卡片样式
4. **展示扩展数据**：从 `extraData` 中取出特有字段展示

### 4.3 模板类型映射

| templateType | 中文名称 | 图标 |
|-------------|---------|------|
| NORMAL | 普通动态 | 🏃 跑腿 |
| MARKET | 闲置集市 | 🏪 闲置集市 |
| PARTNER | 找搭子 | 😊 找搭子 |
| LOST_FOUND | 失物招领 | ❓ 失物招领 |

---

## 五、错误码说明

| 错误码 | 说明 |
|-------|------|
| 40001 | 参数校验失败 |
| 40002 | 模板类型不支持 |
| 40003 | 扩展字段缺失 |
| 40004 | 联系方式格式错误 |
| 40005 | 价格格式错误 |
| 40006 | 时间格式错误 |
