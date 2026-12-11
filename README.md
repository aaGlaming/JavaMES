# JavaAgent

Windows 本机 demo。浏览器只访问 Java，Java 调用 Python，数据在本机 MySQL 库 `java_agent`。

本机 PATH 上的 Java 是 8，不能编译这个项目。使用已安装的 JDK 25，语言级别 21。

## 建库

启动 MySQL 服务 `MySQL84`。在 Navicat 的 `project` 连接（`127.0.0.1:3306`）里执行：

```sql
CREATE DATABASE IF NOT EXISTS java_agent DEFAULT CHARACTER SET utf8mb4;
```

然后对库 `java_agent` 先执行 `sql/01_init.sql`，再执行 `sql/02_seed_demo.sql`。种子脚本只在空表上执行。

把 `mes-api/src/main/resources/application-local.yml.example` 复制为同目录的 `application-local.yml`，填入账号和密码。

## 启动

三个 PowerShell 窗口：

```powershell
$env:JAVA_HOME = "D:\Configuration\JDK\jdk-25"
$env:Path = "$env:JAVA_HOME\bin;" + $env:Path
cd D:\LEARN\AI\programs\JavaTask\JavaAgent\mes-api
mvn spring-boot:run -Dspring-boot.run.profiles=local
```

```powershell
cd D:\LEARN\AI\programs\JavaTask\JavaAgent\mes-agent
python -m venv .venv
.\.venv\Scripts\Activate.ps1
pip install -r requirements.txt
python -m uvicorn app.main:app --port 8000
```

```powershell
cd D:\LEARN\AI\programs\JavaTask\JavaAgent\mes-web
npm install
npm run dev
```

打开 `http://localhost:5173/schedule`。规则加权拖期应为 7，Agent 应为 4。

## 测试

```powershell
$env:JAVA_HOME = "D:\Configuration\JDK\jdk-25"
$env:Path = "$env:JAVA_HOME\bin;" + $env:Path
cd D:\LEARN\AI\programs\JavaTask\JavaAgent\mes-api
mvn -B test
```

```powershell
cd D:\LEARN\AI\programs\JavaTask\JavaAgent\mes-agent
.\.venv\Scripts\Activate.ps1
pytest
```

## EXPLAIN

在 Navicat 对库 `java_agent` 执行：

```sql
EXPLAIN SELECT id, code, process_hours, due_hour, weight
FROM work_order
WHERE code = 'J1';
```

实际结果：`type` 为 `const`，`key` 为 `uk_work_order_code`，`rows` 为 1。
