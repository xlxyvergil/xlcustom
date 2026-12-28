# XL的通用改装（XLCustom）

面向通用武器改装件的扩展内容模组，复用 XLVLib 的改装工作台、融合、商店与裂罅系统；当前卡牌主要面向原版近战武器，后续会持续增加更多通用改装件。此分支对应 Minecraft **1.20.1 / Forge 47.4.0 / Java 17**。

## 本地构建

需要 XLVLib 0.5.0。默认从 CurseForge 的已发布文件解析依赖；本地联调时可用 XLVLib 的 `devJar` 产物覆盖，不要将重混淆后的生产 JAR 传给构建参数。

```powershell
.\gradlew.bat build "-PxlccLocalXlvlibJar=D:\Mods Engineering\XLVLib\XLVLib 1.20.1\xlvlib\build\devlibs\xlvlib-0.5.0-1.20.1.jar"
```

将 `build/libs/xlcustom-0.1.0-1.20.1.jar` 和对应版本的 **XLVLib 生产 JAR** 一起放入 `mods/` 测试。两个模组均需安装在联机双方。
