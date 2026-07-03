# gesture-collector

iOS 手势采集工具。Compose Multiplatform + Kotlin/Native + UIApplication.sendEvent: swizzle。

采集算法照搬 `kntr-wrapper/kntr/srcs/base/basic-state` 的 `SingleFingerDetector`：全识别 CLICK / DOUBLE_CLICK / LONG_CLICK / SCROLL / DOWN / UP，但只把 SCROLL 会话以 JSONL 落盘。

## Run

```bash
# 首次或改过 gradle 依赖后
./gradlew :composeApp:podspec  # 可选，触发下载

# 打开 xcodeproj 跑 (Xcode 会自动执行 preBuildScript 编译 ComposeApp framework)
open iosApp/iosApp.xcodeproj
```

选真机或模拟器 Run。首次 build 会拉 Kotlin/Native 工具链和 Compose 依赖，需要几分钟。

## 采集到的数据

写盘路径：`Documents/gestures-YYYYMMDD-HHmmss.jsonl`（每次冷启动一个新文件）。

导出方式：Info.plist 已打开 `UIFileSharingEnabled` + `LSSupportsOpeningDocumentsInPlace`，真机连 Finder → 「文件」标签 → Gesture Collector 目录直接拖出。模拟器直接看 UI 上显示的绝对路径 `cat` 即可。

每行一条 SCROLL 会话：

```json
{"type":"SCROLL","start":1719900000123,"end":1719900001456,"path":[{"t":1719900000123,"x":0.12,"y":0.34},{"t":1719900000140,"x":0.13,"y":0.36}, ...]}
```

坐标已归一化到 [0, 1]，跨设备可比。时间戳墙钟毫秒。

## 项目结构

```
composeApp/
├── src/commonMain/kotlin/dev/gc/
│   ├── GestureModel.kt      # 数据模型
│   ├── SessionBuffer.kt     # DOWN/SCROLL/UP → ScreenActionRecord
│   └── App.kt               # Compose UI (实时轨迹 + 计数)
└── src/iosMain/kotlin/dev/gc/
    ├── SendEventSwizzle.kt         # method_setImplementation 换 UIApplication.sendEvent:
    ├── SingleFingerDetector.kt     # 单指手势状态机
    ├── ScrollWriter.kt             # NSFileHandle 追加 JSONL, 串行 GCD
    ├── GestureCollector.kt         # 单例入口
    └── MainViewController.kt       # Compose 入口, 暴露给 Swift

iosApp/
├── project.yml              # xcodegen 描述, 改后重跑 `xcodegen generate`
└── iosApp/
    ├── iOSApp.swift         # SwiftUI @main → MainViewControllerKt.MainViewController()
    └── Info.plist           # UIFileSharingEnabled = YES
```

## 关键设计

- **swizzle 位置**：`UIApplication.sendEvent:`，单点覆盖全 app 全 Scene，被动观察不参与 UIKit 仲裁，业务代码零感知。
- **SCROLL 节流**：按归一化距离 ~2% 屏宽产一个点，一屏拖动约 50 条 point。
- **只落 SCROLL**：`SessionBuffer.commit` 时判断 terminal 类型，非 SCROLL 会话直接丢弃不写盘。
- **写盘线程**：串行 dispatch queue，`NSFileHandle.seekToEndOfFile + writeData`。UI 侧只更新计数，不阻塞主线程。