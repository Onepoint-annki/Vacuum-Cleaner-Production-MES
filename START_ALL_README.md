# 一键启动说明

## 推荐启动方式

双击项目根目录下的：

```text
启动项目.bat
```

也可以双击英文版脚本：

```text
START_ALL.bat
```

脚本会自动完成：

1. 打开一个后端窗口，执行 `mvnw.cmd spring-boot:run`。
2. 等待数秒后打开一个前端窗口。
3. 如果前端没有 `node_modules`，自动执行 `npm install`。
4. 然后执行 `npm run dev` 启动前端。

## 项目目录要求

前端项目目录固定为：

```text
D:\soft\workspace\IDEA\MES\frontend
```

后端项目目录为：

```text
D:\soft\workspace\IDEA\MES
```

## 启动后的地址

后端地址：

```text
http://localhost:8088
```

Swagger 地址：

```text
http://localhost:8088/swagger-ui/index.html
```

前端地址：

```text
http://127.0.0.1:5173
```

## 注意事项

- 启动后会出现两个命令行窗口：一个后端，一个前端。
- 使用系统时不要关闭这两个窗口。
- 第一次启动前端会自动安装依赖，可能需要等待一段时间。
- 如果提示找不到 `npm`，需要先安装 Node.js。
- 如果 8088 或 5173 端口被占用，需要先关闭占用端口的程序。