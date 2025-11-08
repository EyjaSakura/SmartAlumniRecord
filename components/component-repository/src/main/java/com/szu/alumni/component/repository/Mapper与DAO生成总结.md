# 智能校友录 - Mapper与DAO生成总结

## 生成完成时间
2025-11-08

## 总览

已为所有19个实体类成功生成对应的Mapper接口和DAO（数据访问层）接口及实现类。

---

## 一、生成文件统计

### 1.1 Mapper接口（19个）

所有Mapper接口均继承自`BaseMapper<T>`，使用MyBatis Plus提供的基础CRUD功能。

| 模块 | Mapper接口 | 对应实体 |
|------|-----------|---------|
| **用户权限模块** | | |
| | UserMapper | UserEntity |
| | RoleMapper | RoleEntity |
| | PermissionMapper | PermissionEntity |
| | UserRoleMapper | UserRoleEntity |
| | RolePermissionMapper | RolePermissionEntity |
| **学院班级模块** | | |
| | CollegeMapper | CollegeEntity |
| | ClassMapper | ClassEntity |
| | UserClassMapper | UserClassEntity |
| **社交互动模块** | | |
| | PostMapper | PostEntity |
| | PostLikeMapper | PostLikeEntity |
| | PostCommentMapper | PostCommentEntity |
| | UserFollowMapper | UserFollowEntity |
| **名片管理模块** | | |
| | BusinessCardMapper | BusinessCardEntity |
| | CardExchangeMapper | CardExchangeEntity |
| **企业管理模块** | | |
| | CompanyMapper | CompanyEntity |
| | UserCompanyMapper | UserCompanyEntity |
| **活动管理模块** | | |
| | ActivityMapper | ActivityEntity |
| | ActivityParticipantMapper | ActivityParticipantEntity |

**Mapper接口存储路径：**
```
components/component-repository/src/main/java/com/szu/alumni/component/repository/mapper/
```

---

### 1.2 DAO接口及实现类（19对，共38个文件）

每个实体对应一个DAO接口和一个实现类，所有DAO接口继承自`IService<T>`，实现类继承自`ServiceImpl<Mapper, Entity>`。

#### 用户权限模块（5对）

| DAO接口 | 实现类 | 主要方法 |
|---------|--------|----------|
| UserDao | UserDaoImpl | `getOneByUsernamePassword`, `existsByUsername`, `getOneByWxMpCode` |
| RoleDao | RoleDaoImpl | `getOneByRoleCode`, `existsByRoleCode` |
| PermissionDao | PermissionDaoImpl | `getOneByPermissionCode`, `listByParentId` |
| UserRoleDao | UserRoleDaoImpl | `listRoleIdsByUserId`, `listUserIdsByRoleId`, `deleteByUserId` |
| RolePermissionDao | RolePermissionDaoImpl | `listPermissionIdsByRoleId`, `listRoleIdsByPermissionId`, `deleteByRoleId` |

**存储路径：**
- 接口：`components/component-repository/src/main/java/com/szu/alumni/component/repository/dao/[子包]/`
- 实现：`components/component-repository/src/main/java/com/szu/alumni/component/repository/dao/[子包]/impl/`

#### 学院班级模块（3对）

| DAO接口 | 实现类 | 主要方法 |
|---------|--------|----------|
| CollegeDao | CollegeDaoImpl | `getOneByCollegeCode`, `listEnabledColleges` |
| ClassDao | ClassDaoImpl | `getOneByClassCode`, `listByCollegeId`, `listByGrade` |
| UserClassDao | UserClassDaoImpl | `listClassIdsByUserId`, `listUserIdsByClassId`, `listByClassIdAndVerifyStatus` |

#### 社交互动模块（4对）

| DAO接口 | 实现类 | 主要方法 |
|---------|--------|----------|
| PostDao | PostDaoImpl | `listByUserId`, `listByClassId`, `increaseLikeCount`, `decreaseLikeCount`, `increaseCommentCount` |
| PostLikeDao | PostLikeDaoImpl | `existsByPostIdAndUserId`, `deleteByPostIdAndUserId`, `countByPostId` |
| PostCommentDao | PostCommentDaoImpl | `listByPostId`, `listByParentId`, `increaseLikeCount` |
| UserFollowDao | UserFollowDaoImpl | `existsByFollowerIdAndFolloweeId`, `deleteByFollowerIdAndFolloweeId`, `listFolloweeIdsByFollowerId`, `listFollowerIdsByFolloweeId` |

#### 名片管理模块（2对）

| DAO接口 | 实现类 | 主要方法 |
|---------|--------|----------|
| BusinessCardDao | BusinessCardDaoImpl | `listByUserId`, `getDefaultCardByUserId`, `increaseShareCount` |
| CardExchangeDao | CardExchangeDaoImpl | `listBySenderId`, `listByReceiverId`, `listByReceiverIdAndStatus` |

#### 企业管理模块（2对）

| DAO接口 | 实现类 | 主要方法 |
|---------|--------|----------|
| CompanyDao | CompanyDaoImpl | `getOneByCompanyName`, `listByCreatorUserId`, `listByIndustry`, `increaseViewCount` |
| UserCompanyDao | UserCompanyDaoImpl | `listCompanyIdsByUserId`, `listUserIdsByCompanyId`, `listCurrentByUserId`, `listByUserIdAndRelationshipType` |

#### 活动管理模块（2对）

| DAO接口 | 实现类 | 主要方法 |
|---------|--------|----------|
| ActivityDao | ActivityDaoImpl | `listByCreatorUserId`, `listByClassId`, `listByActivityType`, `listByStatus`, `increaseParticipantCount`, `decreaseParticipantCount` |
| ActivityParticipantDao | ActivityParticipantDaoImpl | `listByActivityId`, `listByUserId`, `listByActivityIdAndStatus`, `existsByActivityIdAndUserId` |

---

## 二、设计特点

### 2.1 技术栈
- **MyBatis Plus**: 提供基础CRUD操作
- **Spring Boot**: 依赖注入和组件管理
- **Lambda表达式**: 类型安全的查询构造

### 2.2 设计模式
1. **DAO模式**: 数据访问对象模式，封装数据库操作
2. **接口-实现分离**: 便于测试和扩展
3. **泛型设计**: Mapper和DAO使用泛型，提高代码复用性

### 2.3 命名规范
- **Mapper接口**: `[Entity]Mapper`
- **DAO接口**: `[Entity]Dao`
- **DAO实现类**: `[Entity]DaoImpl`
- **方法命名**: 
  - 查询单个：`getOneBy[Field]`
  - 查询列表：`listBy[Field]`
  - 判断存在：`existsBy[Field]`
  - 删除：`deleteBy[Field]`
  - 增加计数：`increase[Field]Count`
  - 减少计数：`decrease[Field]Count`

### 2.4 包结构设计
```
component-repository/
├── mapper/                    # Mapper接口（MyBatis Plus）
│   ├── UserMapper.java
│   ├── RoleMapper.java
│   └── ...
└── dao/                       # DAO接口和实现
    ├── user/                  # 用户相关DAO
    │   ├── UserDao.java
    │   └── impl/
    │       └── UserDaoImpl.java
    ├── role/                  # 角色相关DAO
    │   ├── RoleDao.java
    │   └── impl/
    │       └── RoleDaoImpl.java
    ├── permission/            # 权限相关DAO
    ├── relation/              # 关联表DAO（UserRole、RolePermission等）
    ├── college/               # 学院相关DAO
    ├── clazz/                 # 班级相关DAO（class是关键字，用clazz）
    ├── post/                  # 帖子相关DAO
    ├── card/                  # 名片相关DAO
    ├── company/               # 企业相关DAO
    └── activity/              # 活动相关DAO
```

---

## 三、特色功能实现

### 3.1 统计字段自增/自减
为了避免频繁统计查询，对点赞数、评论数等字段实现原子性增减操作：

**示例（PostDao）：**
```java
// 点赞数+1
boolean increaseLikeCount(Long postId);

// 点赞数-1（确保不小于0）
boolean decreaseLikeCount(Long postId);

// 评论数+1
boolean increaseCommentCount(Long postId);
```

**实现方式：**
```java
@Override
public boolean increaseLikeCount(Long postId) {
    // 使用SQL直接操作，避免并发问题
    return lambdaUpdate()
            .eq(PostEntity::getId, postId)
            .setSql("like_count = like_count + 1")
            .update();
}
```

### 3.2 关联关系查询
对多对多关系表提供双向查询：

**示例（UserRoleDao）：**
```java
// 根据用户ID查询角色ID列表
List<Long> listRoleIdsByUserId(Long userId);

// 根据角色ID查询用户ID列表
List<Long> listUserIdsByRoleId(Long roleId);
```

### 3.3 状态筛选查询
支持按状态、类型等枚举值筛选：

**示例（ClassDao）：**
```java
@Override
public List<ClassEntity> listByCollegeId(Long collegeId) {
    return lambdaQuery()
            .eq(ClassEntity::getCollegeId, collegeId)
            .eq(ClassEntity::getStatus, 1)  // 只查启用状态
            .orderByDesc(ClassEntity::getGrade)
            .list();
}
```

### 3.4 树形结构支持
对权限、评论等树形结构数据提供父子关系查询：

**示例（PermissionDao）：**
```java
// 根据父权限ID查询子权限列表
List<PermissionEntity> listByParentId(Long parentId);
```

**示例（PostCommentDao）：**
```java
// 根据父评论ID查询子评论列表
List<PostCommentEntity> listByParentId(Long parentId);
```

---

## 四、查询优化要点

### 4.1 合理使用索引
所有查询都基于数据库表的索引字段，确保查询性能：
- 按用户ID查询：`idx_user_id`
- 按班级ID查询：`idx_class_id`
- 按创建时间查询：`idx_create_time`
- 唯一性约束：防止重复数据（如点赞、关注）

### 4.2 分页查询准备
所有列表查询方法都为分页做了准备，可配合MyBatis Plus的Page进行分页：
```java
// 后续可扩展为分页查询
Page<PostEntity> pageByUserId(Long userId, Page<PostEntity> page);
```

### 4.3 软删除支持
所有表都支持软删除（`deleted`字段），MyBatis Plus的`@TableLogic`注解会自动处理。

---

## 五、使用示例

### 5.1 基础CRUD（继承自IService）
```java
@Service
public class UserService {
    @Autowired
    private UserDao userDao;
    
    // 保存用户
    public void saveUser(UserEntity user) {
        userDao.save(user);
    }
    
    // 根据ID查询
    public UserEntity getUserById(Long id) {
        return userDao.getById(id);
    }
    
    // 更新用户
    public void updateUser(UserEntity user) {
        userDao.updateById(user);
    }
    
    // 删除用户（软删除）
    public void deleteUser(Long id) {
        userDao.removeById(id);
    }
}
```

### 5.2 自定义查询方法
```java
@Service
public class UserService {
    @Autowired
    private UserDao userDao;
    
    // 使用自定义方法
    public UserEntity login(String username, String password) {
        return userDao.getOneByUsernamePassword(username, password);
    }
    
    // 检查用户名是否存在
    public boolean checkUsername(String username) {
        return userDao.existsByUsername(username);
    }
}
```

### 5.3 关联查询示例
```java
@Service
public class UserRoleService {
    @Autowired
    private UserRoleDao userRoleDao;
    @Autowired
    private RoleDao roleDao;
    
    // 查询用户的所有角色
    public List<RoleEntity> getUserRoles(Long userId) {
        // 获取角色ID列表
        List<Long> roleIds = userRoleDao.listRoleIdsByUserId(userId);
        
        // 根据ID列表查询角色信息
        return roleDao.listByIds(roleIds);
    }
}
```

---

## 六、注意事项

### 6.1 事务管理
对于涉及多表操作或计数字段更新的场景，需要在Service层添加`@Transactional`注解：
```java
@Transactional(rollbackFor = Exception.class)
public void likePost(Long postId, Long userId) {
    // 1. 创建点赞记录
    postLikeDao.save(postLike);
    
    // 2. 更新帖子点赞数
    postDao.increaseLikeCount(postId);
}
```

### 6.2 并发安全
计数字段的增减操作已使用SQL原子操作，但对于复杂业务逻辑仍需考虑并发控制：
- 使用乐观锁（MyBatis Plus的`@Version`）
- 使用分布式锁（Redis）
- 使用数据库行锁（`SELECT ... FOR UPDATE`）

### 6.3 性能优化建议
1. **批量操作**: 使用`saveBatch`、`updateBatchById`等批量方法
2. **避免N+1查询**: 使用关联查询或批量查询代替循环查询
3. **合理使用缓存**: 对热点数据使用Redis缓存
4. **分页查询**: 大数据量查询必须分页

---

## 七、后续扩展建议

### 7.1 可以添加的功能
1. **复杂查询方法**: 根据业务需求添加更多查询条件组合
2. **统计分析方法**: 添加数据统计和聚合查询
3. **批量操作方法**: 针对特定场景的批量处理
4. **缓存注解**: 使用Spring Cache或自定义缓存

### 7.2 代码生成工具
可以考虑使用MyBatis Plus Generator自动生成Mapper、Entity、DAO等：
```java
// 配置代码生成器
AutoGenerator generator = new AutoGenerator();
// ... 配置详情
generator.execute();
```

---

## 八、总结

✅ **已完成工作：**
- 19个Mapper接口
- 19个DAO接口
- 19个DAO实现类
- 合计：**57个文件**

✅ **代码特点：**
- 遵循统一的命名规范
- 模块化的包结构设计
- 提供丰富的自定义查询方法
- 支持高并发场景的原子操作
- 为分页查询预留扩展空间

✅ **技术优势：**
- 基于MyBatis Plus，开发效率高
- 使用Lambda表达式，类型安全
- 软删除支持，数据可恢复
- 合理使用索引，查询性能好

🚀 **可以开始进行下一步开发：**
- Service层业务逻辑开发
- Controller层接口开发
- 单元测试编写
- 接口文档生成

---

**生成工具**: Cursor AI  
**生成日期**: 2025-11-08  
**项目名称**: 智能校友录系统  
**数据库**: MySQL 8.0+  
**持久层框架**: MyBatis Plus 3.x

