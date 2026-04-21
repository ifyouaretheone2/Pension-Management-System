## 养老管理系统（小体量 / 无数据库）

**技术栈**
- **后端**：Java 17、Spring Boot（REST API，内存存储，不使用数据库）
- **前端**：Vue 3、Vite、TypeScript（简单管理界面）

## 目录结构
- `backend/` Spring Boot 后端
- `frontend/` Vue3 前端

## 后端启动（Windows / PowerShell）
```bash
cd backend
mvn spring-boot:run
```

后端默认地址：`http://localhost:8080`

### Maven 依赖下载失败（常见：镜像是 http）
如果你看到类似 “`http://maven.aliyun.com/...` Connection reset” 的报错，通常是 **Maven settings.xml 的镜像使用了 http**。

- **推荐**：把镜像地址改成 `https`（例如阿里云 Maven 公共仓库的 https 地址）
- **或**：临时注释掉 `<mirrorOf>*</mirrorOf>` 的强制镜像，恢复使用 Maven Central

## 前端启动（Windows / PowerShell）
```bash
cd frontend
npm install
npm run dev
```

前端默认地址：`http://localhost:5173`

## 功能（示例）
- 老人档案：列表 / 新增 / 编辑 / 删除
- 员工管理：列表 / 新增 / 编辑 / 删除
- 活动管理：列表 / 新增 / 编辑 / 删除

> 说明：所有数据都存放在后端内存中，重启后会丢失（符合“不要使用数据库”的要求）。

