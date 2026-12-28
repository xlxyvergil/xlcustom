# XL的通用改装（XLCustom）

面向通用武器改装件的扩展内容模组，复用 XLVLib 的改装工作台、融合、商店与裂罅系统；当前卡牌主要面向原版近战武器，后续会持续增加更多通用改装件。此分支对应 Minecraft **1.21.1 / NeoForge 21.1.248 / Java 21**。

## 本地构建

需要 XLVLib 0.5.1。默认从 CurseForge 的已发布文件解析依赖；本地联调时可显式传入本地构建的 XLVLib JAR。

```powershell
.\gradlew.bat build "-PxlccLocalXlvlibJar=D:\Mods Engineering\TCCLib\TCCLib 1.21.1\tcclib\build\libs\xlvlib-0.5.1-1.21.1.jar"
```

将 `build/libs/xlcustom-0.1.0-1.21.1.jar` 和对应版本的 XLVLib 一起放入 `mods/` 测试。两个模组均需安装在联机双方。
