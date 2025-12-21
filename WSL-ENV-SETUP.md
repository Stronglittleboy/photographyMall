# WSL环境配置完成

## 配置摘要

已成功配置WSL环境以共享Windows主机上Scoop安装的JDK和Maven。

## 环境信息

- **JDK版本**: OpenJDK 17.0.2
- **Maven版本**: Apache Maven 3.9.11
- **JAVA_HOME**: `/mnt/c/Users/Administrator/scoop/apps/openjdk17/current`
- **MAVEN_HOME**: `/mnt/c/Users/Administrator/scoop/apps/maven/current`

## 配置文件

环境变量已添加到 `~/.bashrc`，包含：
- JAVA_HOME 和 MAVEN_HOME 环境变量
- PATH 路径配置
- 项目根目录变量 PROJECT_ROOT

## 包装脚本

在 `~/bin/` 目录下创建了以下包装脚本：
- `java` - 调用Windows的java.exe
- `javac` - 调用Windows的javac.exe  
- `mvn` - 调用Windows的mvn.cmd

## 使用方法

### 在新的WSL会话中
环境变量会自动加载，直接使用：
```bash
java -version
mvn --version
```

### 在当前会话中
需要先重新加载配置：
```bash
source ~/.bashrc
```

### 在项目中构建
```bash
cd /mnt/d/work/code/photographyMall/photographyMall/backend
mvn clean install
```

## 验证结果

✅ Java环境已配置成功
✅ Maven环境已配置成功
✅ 可以在WSL中执行Maven构建命令

## 注意事项

1. 每次打开新的WSL终端，环境变量会自动加载
2. 如果修改了.bashrc，需要运行 `source ~/.bashrc` 重新加载
3. Maven使用Windows的cmd.exe执行，性能可能略慢于原生Linux版本
4. 项目依赖会下载到Windows用户目录的 `.m2` 文件夹中

## 下一步

现在可以使用 `./dev.sh` 脚本在WSL中启动开发环境了。