# XL的通用改装（XLCustom）

面向原版近战武器的改装件与裂罅内容模组，复用 TCCLib 的改装工作台、融合、商店与裂罅系统。此分支对应 Minecraft **1.20.1 / Forge 47.4.0 / Java 17**。不依赖 TACZ、TAA 或 TCC。

## 本地构建

需要同版本 TCCLib 0.5.0 候选库。发布坐标更新前，用 TCCLib 的 `devJar` 产物编译；不要将重混淆后的生产 JAR 传给构建参数。

```powershell
.\gradlew.bat build "-PtccLocalTcclibJar=D:\Mods Engineering\TCCLib\TCCLib 1.20.1\tcclib\build\devlibs\tcclib-0.5.0-1.20.1.jar"
```

将 `build/libs/xlcustom-0.1.0-1.20.1.jar` 和对应版本的 **TCCLib 生产 JAR** 一起放入 `mods/` 测试。两个模组均需安装在联机双方。
