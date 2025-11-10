# getPermissionsByPermissionTree 方法使用示例

## 方法说明

`getPermissionsByPermissionTree` 方法用于将权限树扁平化为用英文逗号分隔的权限标识字符串。

## 方法签名

```java
/**
 * 通过权限树获取所有权限标识字符串
 * 递归遍历权限树，提取所有 permissionCode，用英文逗号连接
 * 
 * @param permissionTree 权限树节点列表
 * @return 权限标识字符串，用英文逗号分隔（如："post:create,post:update,user:list"）
 */
String getPermissionsByPermissionTree(List<PermissionTreeNodeResponse> permissionTree);
```

## 使用场景

### 场景1：将用户权限树转换为字符串

```java
@Service
@RequiredArgsConstructor
public class UserService {
    
    private final PermissionService permissionService;
    
    /**
     * 获取用户的所有权限标识字符串
     */
    public String getUserPermissionsString(Long userId) {
        // 查询用户权限树
        List<PermissionTreeNodeResponse> permissionTree = 
            permissionService.getUserPermissionTree(userId);
        
        // 转换为逗号分隔的字符串
        String permissions = permissionService.getPermissionsByPermissionTree(permissionTree);
        
        // 返回：如 "post:create,post:update,post:delete,user:list"
        return permissions;
    }
}
```

### 场景2：在日志中记录用户权限

```java
@Service
@RequiredArgsConstructor
public class AuditService {
    
    private final PermissionService permissionService;
    
    /**
     * 记录用户登录日志，包含权限信息
     */
    public void logUserLogin(Long userId) {
        // 获取权限树
        List<PermissionTreeNodeResponse> permissionTree = 
            permissionService.getUserPermissionTree(userId);
        
        // 转换为字符串
        String permissions = permissionService.getPermissionsByPermissionTree(permissionTree);
        
        // 记录日志
        log.info("用户登录成功，userId={}, permissions={}", userId, permissions);
    }
}
```

### 场景3：在响应中返回权限字符串

```java
@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {
    
    private final PermissionService permissionService;
    
    /**
     * 获取当前用户权限信息
     */
    @GetMapping("/permissions")
    public Result<Map<String, Object>> getUserPermissions() {
        Long userId = UserContextHolder.getUserId();
        
        // 获取权限树
        List<PermissionTreeNodeResponse> permissionTree = 
            permissionService.getUserPermissionTree(userId);
        
        // 转换为字符串
        String permissionsString = permissionService.getPermissionsByPermissionTree(permissionTree);
        
        // 构建返回结果
        Map<String, Object> result = new HashMap<>();
        result.put("permissionTree", permissionTree);  // 树形结构
        result.put("permissions", permissionsString);   // 字符串格式
        
        return Result.success(result);
    }
}
```

### 场景4：比较用户权限

```java
@Service
@RequiredArgsConstructor
public class PermissionCompareService {
    
    private final PermissionService permissionService;
    
    /**
     * 比较两个用户的权限差异
     */
    public void compareUserPermissions(Long userId1, Long userId2) {
        // 获取用户1的权限字符串
        List<PermissionTreeNodeResponse> tree1 = permissionService.getUserPermissionTree(userId1);
        String permissions1 = permissionService.getPermissionsByPermissionTree(tree1);
        
        // 获取用户2的权限字符串
        List<PermissionTreeNodeResponse> tree2 = permissionService.getUserPermissionTree(userId2);
        String permissions2 = permissionService.getPermissionsByPermissionTree(tree2);
        
        // 转换为Set进行比较
        Set<String> set1 = new HashSet<>(Arrays.asList(permissions1.split(",")));
        Set<String> set2 = new HashSet<>(Arrays.asList(permissions2.split(",")));
        
        // 用户1独有的权限
        Set<String> only1 = new HashSet<>(set1);
        only1.removeAll(set2);
        
        // 用户2独有的权限
        Set<String> only2 = new HashSet<>(set2);
        only2.removeAll(set1);
        
        log.info("用户{}独有权限：{}", userId1, only1);
        log.info("用户{}独有权限：{}", userId2, only2);
    }
}
```

## 输入输出示例

### 输入：权限树

```java
List<PermissionTreeNodeResponse> permissionTree = [
    {
        "id": 10,
        "parentId": 0,
        "permissionCode": "post",
        "permissionName": "帖子管理",
        "children": [
            {
                "id": 11,
                "permissionCode": "post:create",
                "permissionName": "创建帖子",
                "children": []
            },
            {
                "id": 12,
                "permissionCode": "post:update",
                "permissionName": "更新帖子",
                "children": []
            }
        ]
    },
    {
        "id": 20,
        "parentId": 0,
        "permissionCode": "user",
        "permissionName": "用户管理",
        "children": [
            {
                "id": 21,
                "permissionCode": "user:list",
                "permissionName": "查看用户列表",
                "children": []
            }
        ]
    }
];
```

### 输出：权限字符串

```
"post,post:create,post:update,user,user:list"
```

## 实现原理

### 1. 递归遍历

方法使用递归方式遍历权限树的所有节点，包括父节点和子节点。

```java
private void extractPermissionCodes(List<PermissionTreeNodeResponse> permissionTree, Set<String> permissionCodes) {
    for (PermissionTreeNodeResponse node : permissionTree) {
        // 添加当前节点的权限标识
        if (node.getPermissionCode() != null) {
            permissionCodes.add(node.getPermissionCode());
        }
        
        // 递归处理子节点
        if (CollUtil.isNotEmpty(node.getChildren())) {
            extractPermissionCodes(node.getChildren(), permissionCodes);
        }
    }
}
```

### 2. 去重

使用 `Set<String>` 存储权限标识，自动去重。

### 3. 连接

使用 `String.join(",", permissionCodes)` 将所有权限标识用英文逗号连接。

## 注意事项

1. **空树处理**：如果权限树为空，返回空字符串 `""`
2. **去重**：使用Set存储，自动去除重复的权限标识
3. **顺序**：由于使用Set，返回的权限顺序是无序的
4. **空值处理**：如果某个节点的 `permissionCode` 为 `null`，会自动跳过

## 常见问题

### Q1: 返回的权限顺序是什么？

**A**: 由于使用 `HashSet` 存储权限标识，返回的顺序是无序的。如果需要有序，可以使用 `LinkedHashSet`。

### Q2: 如何将字符串转回数组？

**A**: 使用 `split` 方法：

```java
String permissionsString = "post:create,post:update,user:list";
String[] permissionsArray = permissionsString.split(",");
// 或转为List
List<String> permissionsList = Arrays.asList(permissionsArray);
```

### Q3: 如果权限树中包含重复的权限标识？

**A**: 使用 `Set` 自动去重，最终结果中不会有重复。

### Q4: 空的权限树会返回什么？

**A**: 返回空字符串 `""`。

```java
List<PermissionTreeNodeResponse> emptyTree = new ArrayList<>();
String result = permissionService.getPermissionsByPermissionTree(emptyTree);
// result = ""
```

## 完整示例代码

```java
@Slf4j
@Service
@RequiredArgsConstructor
public class PermissionExampleService {
    
    private final PermissionService permissionService;
    
    /**
     * 完整示例：获取并处理用户权限
     */
    public void exampleUsage(Long userId) {
        // 1. 获取用户权限树
        List<PermissionTreeNodeResponse> permissionTree = 
            permissionService.getUserPermissionTree(userId);
        
        log.info("用户权限树：{}", permissionTree);
        
        // 2. 转换为逗号分隔的字符串
        String permissionsString = 
            permissionService.getPermissionsByPermissionTree(permissionTree);
        
        log.info("权限字符串：{}", permissionsString);
        // 输出：权限字符串：post:create,post:update,post:delete,user:list
        
        // 3. 转换为数组
        if (!permissionsString.isEmpty()) {
            String[] permissionsArray = permissionsString.split(",");
            log.info("权限数组：{}", Arrays.toString(permissionsArray));
        }
        
        // 4. 转换为Set（去重且便于查询）
        if (!permissionsString.isEmpty()) {
            Set<String> permissionsSet = new HashSet<>(
                Arrays.asList(permissionsString.split(","))
            );
            log.info("权限集合：{}", permissionsSet);
            
            // 检查是否包含某个权限
            boolean hasCreatePermission = permissionsSet.contains("post:create");
            log.info("是否有post:create权限：{}", hasCreatePermission);
        }
    }
}
```

## 总结

`getPermissionsByPermissionTree` 方法提供了一种便捷的方式将树形结构的权限转换为扁平化的字符串格式，便于：

- ✅ 日志记录
- ✅ 接口返回
- ✅ 权限比较
- ✅ 数据存储
- ✅ 权限检查

这个方法是对权限树查询方法的有益补充，为不同的业务场景提供了灵活的数据格式。

