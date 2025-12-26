# 帖子功能 - API接口设计文档

## 📋 文档信息
- **创建时间**：2025-11-27
- **文档版本**：v1.0
- **维护团队**：SmartAlumniRecord
- **API基础路径**：`/api/v1/community`

---

## 一、接口概览

### 1.1 接口列表

| 序号 | 接口名称 | 请求方法 | 路径 | 权限 | 优先级 |
|-----|---------|---------|------|------|-------|
| 1 | 发布帖子 | POST | `/posts` | 登录用户 | P0 |
| 2 | 帖子列表查询 | GET | `/posts` | 公开 | P0 |
| 3 | 帖子详情查询 | GET | `/posts/{postId}` | 公开 | P0 |
| 4 | 编辑帖子 | PUT | `/posts/{postId}` | 帖子作者 | P0 |
| 5 | 删除帖子 | DELETE | `/posts/{postId}` | 帖子作者 | P0 |
| 6 | 帖子置顶 | PUT | `/posts/{postId}/top` | 班级档长 | P1 |
| 7 | 取消置顶 | PUT | `/posts/{postId}/untop` | 班级档长 | P1 |
| 8 | 点赞帖子 | POST | `/posts/{postId}/like` | 登录用户 | P0 |
| 9 | 取消点赞 | DELETE | `/posts/{postId}/like` | 登录用户 | P0 |
| 10 | 我的点赞列表 | GET | `/posts/liked` | 登录用户 | P1 |
| 11 | 发布评论 | POST | `/posts/{postId}/comments` | 登录用户 | P0 |
| 12 | 评论列表 | GET | `/posts/{postId}/comments` | 公开 | P0 |
| 13 | 删除评论 | DELETE | `/comments/{commentId}` | 评论作者 | P0 |
| 14 | 评论点赞 | POST | `/comments/{commentId}/like` | 登录用户 | P1 |
| 15 | 分享帖子 | POST | `/posts/{postId}/share` | 登录用户 | P1 |

---

## 二、通用规范

### 2.1 统一响应格式

#### 成功响应
```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    // 业务数据
  },
  "timestamp": 1704067200000
}
```

#### 失败响应
```json
{
  "code": 400,
  "message": "参数错误：标题不能为空",
  "data": null,
  "timestamp": 1704067200000
}
```

### 2.2 分页响应格式

```json
{
  "code": 200,
  "message": "查询成功",
  "data": {
    "records": [
      // 数据列表
    ],
    "total": 100,
    "pageNum": 1,
    "pageSize": 10,
    "pages": 10,
    "hasNextPage": true
  },
  "timestamp": 1704067200000
}
```

### 2.3 错误码定义

| 错误码 | 说明 | 处理建议 |
|-------|------|---------|
| 200 | 成功 | - |
| 400 | 参数错误 | 检查请求参数 |
| 401 | 未登录 | 跳转登录页 |
| 403 | 无权限 | 提示权限不足 |
| 404 | 资源不存在 | 提示资源未找到 |
| 500 | 服务器错误 | 稍后重试 |

---

## 三、帖子相关接口

### 3.1 发布帖子

#### 基本信息
- **接口路径**：`POST /api/v1/community/posts`
- **接口说明**：发布新帖子，支持图文混排
- **权限要求**：登录用户

#### 请求参数

**Header：**
```
Authorization: Bearer {token}
Content-Type: application/json
```

**Body（JSON）：**
```json
{
  "title": "今天去深圳大学图书馆打卡",
  "contentBlocks": [
    {
      "type": "text",
      "order": 1,
      "content": "今天天气真好，来图书馆学习啦！"
    },
    {
      "type": "image",
      "order": 2,
      "url": "https://cdn.example.com/images/abc123.jpg",
      "thumbnail": "https://cdn.example.com/images/abc123_thumb.jpg",
      "width": 1080,
      "height": 1920,
      "fileSize": 2048576
    },
    {
      "type": "text",
      "order": 3,
      "content": "图书馆的氛围真的很棒！"
    }
  ],
  "classId": 1,
  "postType": 1,
  "location": "深圳大学图书馆",
  "longitude": 113.936644,
  "latitude": 22.534892
}
```

**参数说明：**

| 字段 | 类型 | 必填 | 说明 | 示例 |
|-----|------|------|------|------|
| title | string | ⭕ | 帖子标题，最大100字符 | "今天去图书馆打卡" |
| contentBlocks | array | ✅ | 内容块数组，至少1个 | 见示例 |
| classId | long | ⭕ | 所属班级ID，为空表示个人动态 | 1 |
| postType | int | ⭕ | 帖子类型：1-普通动态，2-班级动态，3-通知公告 | 1 |
| location | string | ⭕ | 发帖地点 | "深圳大学图书馆" |
| longitude | decimal | ⭕ | 经度 | 113.936644 |
| latitude | decimal | ⭕ | 纬度 | 22.534892 |

**contentBlocks 校验规则：**
- 数组长度：1-20个元素
- 每个元素必须包含 type 和 order 字段
- order 必须从1开始连续递增
- type 为 text 时，content 必填，最大5000字符
- type 为 image 时，url 必填
- type 为 video 时，url 必填
- 图片数量限制：0-9张
- 视频数量限制：0-3个

#### 响应结果

**成功响应（200）：**
```json
{
  "code": 200,
  "message": "发布成功",
  "data": {
    "postId": 123456,
    "userId": 1,
    "createTime": "2025-11-27 10:30:00"
  },
  "timestamp": 1704067200000
}
```

**失败响应示例：**

```json
// 参数校验失败
{
  "code": 400,
  "message": "内容块不能为空",
  "data": null,
  "timestamp": 1704067200000
}

// 图片数量超限
{
  "code": 400,
  "message": "图片数量不能超过9张",
  "data": null,
  "timestamp": 1704067200000
}

// 未登录
{
  "code": 401,
  "message": "请先登录",
  "data": null,
  "timestamp": 1704067200000
}
```

---

### 3.2 帖子列表查询

#### 基本信息
- **接口路径**：`GET /api/v1/community/posts`
- **接口说明**：分页查询帖子列表，支持多种筛选和排序
- **权限要求**：公开（未登录也可访问）

#### 请求参数

**Query参数：**

| 字段 | 类型 | 必填 | 说明 | 默认值 | 示例 |
|-----|------|------|------|-------|------|
| pageNum | int | ⭕ | 页码，从1开始 | 1 | 1 |
| pageSize | int | ⭕ | 每页大小，最大100 | 10 | 10 |
| sortBy | string | ⭕ | 排序字段：time-时间，hot-热度，follow-关注 | time | hot |
| classId | long | ⭕ | 班级ID筛选 | - | 1 |
| userId | long | ⭕ | 用户ID筛选（查某人的帖子） | - | 123 |
| postType | int | ⭕ | 帖子类型筛选 | - | 1 |
| keyword | string | ⭕ | 搜索关键词（标题+内容） | - | "图书馆" |
| hasImage | boolean | ⭕ | 只看有图片的帖子 | false | true |
| hasVideo | boolean | ⭕ | 只看有视频的帖子 | false | true |
| longitude | decimal | ⭕ | 当前位置经度（附近帖子） | - | 113.936644 |
| latitude | decimal | ⭕ | 当前位置纬度（附近帖子） | - | 22.534892 |
| distance | int | ⭕ | 附近范围（千米） | 10 | 5 |

**示例请求：**
```
GET /api/v1/community/posts?pageNum=1&pageSize=10&sortBy=hot&hasImage=true
```

#### 响应结果

**成功响应（200）：**
```json
{
  "code": 200,
  "message": "查询成功",
  "data": {
    "records": [
      {
        "postId": 123456,
        "userId": 1,
        "userInfo": {
          "userId": 1,
          "username": "张三",
          "nickname": "三哥",
          "avatar": "https://cdn.example.com/avatars/1.jpg"
        },
        "classId": 1,
        "classInfo": {
          "classId": 1,
          "className": "2020级计算机科学与技术1班"
        },
        "title": "今天去深圳大学图书馆打卡",
        "contentPreview": "今天天气真好，来图书馆学习啦！图书馆的氛围真的很棒！",
        "firstImage": "https://cdn.example.com/images/abc123_thumb.jpg",
        "imageCount": 2,
        "videoCount": 0,
        "location": "深圳大学图书馆",
        "postType": 1,
        "isTop": false,
        "viewCount": 256,
        "likeCount": 42,
        "commentCount": 13,
        "shareCount": 5,
        "isLiked": true,
        "createTime": "2025-11-27 10:30:00"
      }
    ],
    "total": 100,
    "pageNum": 1,
    "pageSize": 10,
    "pages": 10,
    "hasNextPage": true
  },
  "timestamp": 1704067200000
}
```

**字段说明：**

| 字段 | 类型 | 说明 |
|-----|------|------|
| contentPreview | string | 内容摘要，最多100字符 |
| firstImage | string | 第一张图片缩略图，用于列表展示 |
| imageCount | int | 图片数量统计 |
| videoCount | int | 视频数量统计 |
| isLiked | boolean | 当前用户是否已点赞（未登录为false） |

---

### 3.3 帖子详情查询

#### 基本信息
- **接口路径**：`GET /api/v1/community/posts/{postId}`
- **接口说明**：查询帖子完整信息，包含完整内容块
- **权限要求**：公开

#### 请求参数

**Path参数：**
- postId：帖子ID（必填）

**Header：**
```
Authorization: Bearer {token}  // 可选，未登录也可访问
```

#### 响应结果

**成功响应（200）：**
```json
{
  "code": 200,
  "message": "查询成功",
  "data": {
    "postId": 123456,
    "userId": 1,
    "userInfo": {
      "userId": 1,
      "username": "张三",
      "nickname": "三哥",
      "avatar": "https://cdn.example.com/avatars/1.jpg",
      "realName": "张三",
      "major": "计算机科学与技术"
    },
    "classId": 1,
    "classInfo": {
      "classId": 1,
      "className": "2020级计算机科学与技术1班",
      "grade": 2020
    },
    "title": "今天去深圳大学图书馆打卡",
    "contentBlocks": [
      {
        "type": "text",
        "order": 1,
        "content": "今天天气真好，来图书馆学习啦！"
      },
      {
        "type": "image",
        "order": 2,
        "url": "https://cdn.example.com/images/abc123.jpg",
        "thumbnail": "https://cdn.example.com/images/abc123_thumb.jpg",
        "width": 1080,
        "height": 1920,
        "fileSize": 2048576
      },
      {
        "type": "text",
        "order": 3,
        "content": "图书馆的氛围真的很棒，推荐大家来！"
      },
      {
        "type": "video",
        "order": 4,
        "url": "https://cdn.example.com/videos/abc123.mp4",
        "coverUrl": "https://cdn.example.com/videos/abc123_cover.jpg",
        "width": 1920,
        "height": 1080,
        "duration": 30,
        "fileSize": 10485760
      }
    ],
    "location": "深圳大学图书馆",
    "longitude": 113.936644,
    "latitude": 22.534892,
    "postType": 1,
    "isTop": false,
    "topTime": null,
    "viewCount": 256,
    "likeCount": 42,
    "commentCount": 13,
    "shareCount": 5,
    "imageCount": 1,
    "videoCount": 1,
    "status": 1,
    "isLiked": true,
    "isAuthor": false,
    "canEdit": false,
    "canDelete": false,
    "createTime": "2025-11-27 10:30:00",
    "updateTime": "2025-11-27 10:30:00"
  },
  "timestamp": 1704067200000
}
```

**失败响应：**

```json
// 帖子不存在
{
  "code": 404,
  "message": "帖子不存在或已被删除",
  "data": null,
  "timestamp": 1704067200000
}

// 帖子已被屏蔽
{
  "code": 403,
  "message": "该帖子已被屏蔽",
  "data": null,
  "timestamp": 1704067200000
}
```

---

### 3.4 编辑帖子

#### 基本信息
- **接口路径**：`PUT /api/v1/community/posts/{postId}`
- **接口说明**：编辑帖子内容
- **权限要求**：帖子作者本人

#### 请求参数

**Path参数：**
- postId：帖子ID（必填）

**Header：**
```
Authorization: Bearer {token}
Content-Type: application/json
```

**Body（JSON）：**
```json
{
  "title": "更新后的标题",
  "contentBlocks": [
    {
      "type": "text",
      "order": 1,
      "content": "更新后的内容..."
    }
  ],
  "location": "新的地点",
  "longitude": 113.936644,
  "latitude": 22.534892
}
```

#### 响应结果

**成功响应（200）：**
```json
{
  "code": 200,
  "message": "更新成功",
  "data": {
    "postId": 123456,
    "updateTime": "2025-11-27 11:00:00"
  },
  "timestamp": 1704067200000
}
```

**失败响应：**

```json
// 无权限
{
  "code": 403,
  "message": "只能编辑自己的帖子",
  "data": null,
  "timestamp": 1704067200000
}
```

---

### 3.5 删除帖子

#### 基本信息
- **接口路径**：`DELETE /api/v1/community/posts/{postId}`
- **接口说明**：删除帖子（软删除）
- **权限要求**：帖子作者或管理员

#### 请求参数

**Path参数：**
- postId：帖子ID（必填）

**Header：**
```
Authorization: Bearer {token}
```

#### 响应结果

**成功响应（200）：**
```json
{
  "code": 200,
  "message": "删除成功",
  "data": null,
  "timestamp": 1704067200000
}
```

---

### 3.6 帖子置顶

#### 基本信息
- **接口路径**：`PUT /api/v1/community/posts/{postId}/top`
- **接口说明**：置顶帖子（班级置顶）
- **权限要求**：班级档长或管理员

#### 请求参数

**Path参数：**
- postId：帖子ID（必填）

**Header：**
```
Authorization: Bearer {token}
```

#### 响应结果

**成功响应（200）：**
```json
{
  "code": 200,
  "message": "置顶成功",
  "data": {
    "postId": 123456,
    "isTop": true,
    "topTime": "2025-11-27 12:00:00"
  },
  "timestamp": 1704067200000
}
```

---

## 四、点赞相关接口

### 4.1 点赞帖子

#### 基本信息
- **接口路径**：`POST /api/v1/community/posts/{postId}/like`
- **接口说明**：对帖子进行点赞
- **权限要求**：登录用户

#### 请求参数

**Path参数：**
- postId：帖子ID（必填）

**Header：**
```
Authorization: Bearer {token}
```

#### 响应结果

**成功响应（200）：**
```json
{
  "code": 200,
  "message": "点赞成功",
  "data": {
    "postId": 123456,
    "likeCount": 43,
    "isLiked": true
  },
  "timestamp": 1704067200000
}
```

**失败响应：**

```json
// 重复点赞
{
  "code": 400,
  "message": "您已经点过赞了",
  "data": null,
  "timestamp": 1704067200000
}
```

---

### 4.2 取消点赞

#### 基本信息
- **接口路径**：`DELETE /api/v1/community/posts/{postId}/like`
- **接口说明**：取消帖子点赞
- **权限要求**：登录用户

#### 请求参数

**Path参数：**
- postId：帖子ID（必填）

**Header：**
```
Authorization: Bearer {token}
```

#### 响应结果

**成功响应（200）：**
```json
{
  "code": 200,
  "message": "已取消点赞",
  "data": {
    "postId": 123456,
    "likeCount": 42,
    "isLiked": false
  },
  "timestamp": 1704067200000
}
```

---

### 4.3 我的点赞列表

#### 基本信息
- **接口路径**：`GET /api/v1/community/posts/liked`
- **接口说明**：查询当前用户点赞过的帖子列表
- **权限要求**：登录用户

#### 请求参数

**Query参数：**

| 字段 | 类型 | 必填 | 说明 | 默认值 |
|-----|------|------|------|-------|
| pageNum | int | ⭕ | 页码 | 1 |
| pageSize | int | ⭕ | 每页大小 | 10 |

**Header：**
```
Authorization: Bearer {token}
```

#### 响应结果

**成功响应（200）：**
```json
{
  "code": 200,
  "message": "查询成功",
  "data": {
    "records": [
      {
        "postId": 123456,
        "title": "今天去深圳大学图书馆打卡",
        "contentPreview": "今天天气真好...",
        "firstImage": "https://cdn.example.com/images/abc123_thumb.jpg",
        "likeTime": "2025-11-27 10:35:00",
        "userInfo": {
          "userId": 1,
          "nickname": "张三"
        }
      }
    ],
    "total": 50,
    "pageNum": 1,
    "pageSize": 10,
    "pages": 5,
    "hasNextPage": true
  },
  "timestamp": 1704067200000
}
```

---

## 五、评论相关接口

### 5.1 发布评论

#### 基本信息
- **接口路径**：`POST /api/v1/community/posts/{postId}/comments`
- **接口说明**：发布评论（支持一级评论和二级回复）
- **权限要求**：登录用户

#### 请求参数

**Path参数：**
- postId：帖子ID（必填）

**Header：**
```
Authorization: Bearer {token}
Content-Type: application/json
```

**Body（JSON）：**
```json
{
  "content": "写得真好，学习了！",
  "parentId": 0,
  "replyToUserId": null,
  "images": [
    "https://cdn.example.com/comments/img1.jpg"
  ]
}
```

**参数说明：**

| 字段 | 类型 | 必填 | 说明 |
|-----|------|------|------|
| content | string | ✅ | 评论内容，最大500字符 |
| parentId | long | ⭕ | 父评论ID，0表示一级评论 |
| replyToUserId | long | ⭕ | 回复目标用户ID（二级回复时使用） |
| images | array | ⭕ | 图片URL数组，最多3张 |

#### 响应结果

**成功响应（200）：**
```json
{
  "code": 200,
  "message": "评论成功",
  "data": {
    "commentId": 789,
    "postId": 123456,
    "userId": 2,
    "content": "写得真好，学习了！",
    "parentId": 0,
    "createTime": "2025-11-27 10:40:00"
  },
  "timestamp": 1704067200000
}
```

---

### 5.2 评论列表查询

#### 基本信息
- **接口路径**：`GET /api/v1/community/posts/{postId}/comments`
- **接口说明**：查询帖子的评论列表（树形结构）
- **权限要求**：公开

#### 请求参数

**Path参数：**
- postId：帖子ID（必填）

**Query参数：**

| 字段 | 类型 | 必填 | 说明 | 默认值 |
|-----|------|------|------|-------|
| pageNum | int | ⭕ | 页码 | 1 |
| pageSize | int | ⭕ | 每页大小 | 10 |
| sortBy | string | ⭕ | 排序：time-时间，hot-热度 | time |

#### 响应结果

**成功响应（200）：**
```json
{
  "code": 200,
  "message": "查询成功",
  "data": {
    "records": [
      {
        "commentId": 789,
        "postId": 123456,
        "userId": 2,
        "userInfo": {
          "userId": 2,
          "nickname": "李四",
          "avatar": "https://cdn.example.com/avatars/2.jpg"
        },
        "content": "写得真好，学习了！",
        "images": [],
        "parentId": 0,
        "likeCount": 5,
        "isLiked": false,
        "replyCount": 2,
        "replies": [
          {
            "commentId": 790,
            "userId": 1,
            "userInfo": {
              "userId": 1,
              "nickname": "张三"
            },
            "content": "谢谢支持！",
            "replyToUserId": 2,
            "replyToUserInfo": {
              "userId": 2,
              "nickname": "李四"
            },
            "createTime": "2025-11-27 10:45:00"
          }
        ],
        "createTime": "2025-11-27 10:40:00"
      }
    ],
    "total": 13,
    "pageNum": 1,
    "pageSize": 10,
    "pages": 2,
    "hasNextPage": true
  },
  "timestamp": 1704067200000
}
```

---

### 5.3 删除评论

#### 基本信息
- **接口路径**：`DELETE /api/v1/community/comments/{commentId}`
- **接口说明**：删除评论（软删除）
- **权限要求**：评论作者或管理员

#### 请求参数

**Path参数：**
- commentId：评论ID（必填）

**Header：**
```
Authorization: Bearer {token}
```

#### 响应结果

**成功响应（200）：**
```json
{
  "code": 200,
  "message": "删除成功",
  "data": null,
  "timestamp": 1704067200000
}
```

---

## 六、分享相关接口

### 6.1 分享帖子

#### 基本信息
- **接口路径**：`POST /api/v1/community/posts/{postId}/share`
- **接口说明**：记录帖子分享行为
- **权限要求**：登录用户

#### 请求参数

**Path参数：**
- postId：帖子ID（必填）

**Header：**
```
Authorization: Bearer {token}
Content-Type: application/json
```

**Body（JSON）：**
```json
{
  "shareType": "wechat",
  "sharePlatform": "miniprogram"
}
```

**参数说明：**

| 字段 | 类型 | 必填 | 说明 |
|-----|------|------|------|
| shareType | string | ⭕ | 分享类型：wechat-微信，link-链接 |
| sharePlatform | string | ⭕ | 分享平台：miniprogram-小程序，web-网页 |

#### 响应结果

**成功响应（200）：**
```json
{
  "code": 200,
  "message": "分享成功",
  "data": {
    "shareCount": 6
  },
  "timestamp": 1704067200000
}
```

---

## 七、文件上传接口

### 7.1 上传图片

#### 基本信息
- **接口路径**：`POST /api/v1/community/upload/image`
- **接口说明**：上传图片到COS，返回图片URL
- **权限要求**：登录用户

#### 请求参数

**Header：**
```
Authorization: Bearer {token}
Content-Type: multipart/form-data
```

**Form Data：**
- file：图片文件（必填）

**文件限制：**
- 格式：JPG、PNG、WEBP
- 大小：≤5MB
- 尺寸：建议≤4096px

#### 响应结果

**成功响应（200）：**
```json
{
  "code": 200,
  "message": "上传成功",
  "data": {
    "url": "https://cdn.example.com/posts/images/abc123.jpg",
    "thumbnail": "https://cdn.example.com/posts/images/abc123_thumb.jpg",
    "width": 1080,
    "height": 1920,
    "fileSize": 2048576
  },
  "timestamp": 1704067200000
}
```

---

### 7.2 上传视频

#### 基本信息
- **接口路径**：`POST /api/v1/community/upload/video`
- **接口说明**：上传视频到COS，返回视频URL
- **权限要求**：登录用户

#### 请求参数

**Header：**
```
Authorization: Bearer {token}
Content-Type: multipart/form-data
```

**Form Data：**
- file：视频文件（必填）

**文件限制：**
- 格式：MP4
- 大小：≤50MB
- 时长：≤5分钟

#### 响应结果

**成功响应（200）：**
```json
{
  "code": 200,
  "message": "上传成功",
  "data": {
    "url": "https://cdn.example.com/posts/videos/abc123.mp4",
    "coverUrl": "https://cdn.example.com/posts/videos/abc123_cover.jpg",
    "width": 1920,
    "height": 1080,
    "duration": 30,
    "fileSize": 10485760
  },
  "timestamp": 1704067200000
}
```

---

## 八、接口调用示例

### 8.1 发布图文帖子流程

```javascript
// 1. 上传图片
const uploadImage = async (file) => {
  const formData = new FormData();
  formData.append('file', file);
  
  const response = await fetch('/api/v1/community/upload/image', {
    method: 'POST',
    headers: {
      'Authorization': `Bearer ${token}`
    },
    body: formData
  });
  
  return await response.json();
};

// 2. 构建内容块
const contentBlocks = [
  {
    type: 'text',
    order: 1,
    content: '第一段文字...'
  },
  {
    type: 'image',
    order: 2,
    url: imageData.url,
    thumbnail: imageData.thumbnail,
    width: imageData.width,
    height: imageData.height,
    fileSize: imageData.fileSize
  },
  {
    type: 'text',
    order: 3,
    content: '第二段文字...'
  }
];

// 3. 发布帖子
const publishPost = async () => {
  const response = await fetch('/api/v1/community/posts', {
    method: 'POST',
    headers: {
      'Authorization': `Bearer ${token}`,
      'Content-Type': 'application/json'
    },
    body: JSON.stringify({
      title: '帖子标题',
      contentBlocks: contentBlocks,
      postType: 1
    })
  });
  
  return await response.json();
};
```

### 8.2 查询帖子列表流程

```javascript
// 查询热门帖子列表
const fetchHotPosts = async (pageNum = 1) => {
  const params = new URLSearchParams({
    pageNum: pageNum,
    pageSize: 10,
    sortBy: 'hot',
    hasImage: true
  });
  
  const response = await fetch(`/api/v1/community/posts?${params}`, {
    method: 'GET',
    headers: {
      'Authorization': `Bearer ${token}` // 可选
    }
  });
  
  return await response.json();
};
```

---

## 九、安全与限流

### 9.1 接口限流策略

| 接口类型 | 限流规则 | 说明 |
|---------|---------|------|
| 发布帖子 | 10次/小时/用户 | 防止刷屏 |
| 上传文件 | 20次/小时/用户 | 防止资源滥用 |
| 点赞/取消点赞 | 100次/分钟/用户 | 防止频繁操作 |
| 评论发布 | 20次/小时/用户 | 防止刷评论 |
| 查询接口 | 1000次/小时/IP | 防止爬虫 |

### 9.2 安全措施

1. **Token验证**：所有需要登录的接口必须携带有效Token
2. **参数校验**：严格校验所有输入参数
3. **XSS防护**：对用户输入进行转义处理
4. **SQL注入防护**：使用参数化查询
5. **文件上传安全**：
   - 验证文件类型和大小
   - 文件名重命名
   - 病毒扫描（可选）
6. **敏感词过滤**：对标题和内容进行敏感词检测

---

## 十、相关文档

- [01-数据库表结构评估与优化方案.md](./01-数据库表结构评估与优化方案.md)
- [03-前端实现方案.md](./03-前端实现方案.md)
- [04-后端实现方案.md](./04-后端实现方案.md)

---

**文档维护者**：SmartAlumniRecord 开发团队  
**最后更新**：2025-11-27

