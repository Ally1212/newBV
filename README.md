<div align="center">

<img src="app/src/main/res/drawable/ic_banner.webp" style="border-radius: 24px; margin-top: 32px;"/>

# Bevy

**面向 Android TV 的哔哩哔哩第三方客户端**

[![Android SDK](https://img.shields.io/badge/Android-5.0%2B-informational?logo=android)](https://apilevels.com/)
[![License](https://img.shields.io/badge/license-MIT-blue)](./LICENSE)

</div>

## 项目基础

Bevy（读作 BEH-vee）基于 [BV](https://github.com/aaa1115910/bv) 改造，使用 Kotlin、Jetpack Compose、Navigation-Compose、Hilt 和 Media3，面向电视遥控器与触屏双模式设计。

项目保留 BV 的核心数据与播放能力，并重构了应用架构和电视端交互。原版 BV 代码保留在 `bv-feature` 分支。

## 当前优化

- 统一系统 Splash 与应用启动页，使用同一套品牌素材，减少启动闪屏和首帧跳变。
- 优化启动动画、焦点放大、顶部 Tab 选中态和左侧导航布局。
- 左侧导航改为垂直居中，图标在上，名称在下，焦点自动切换页面。
- 搜索页只保留搜索输入和搜索历史，移除热搜、搜索建议及其额外网络请求。
- 精简扫码登录页，只保留二维码、登录状态和重试入口。
- 统一游客态、加载态、错误态和空状态的视觉表现。
- 优化首页网格滚动、预取、稳定 key、焦点恢复和弹幕默认关闭逻辑。
- 保留直播、评论、播放器增强、主题切换和本地诊断能力。

## 构建

环境要求为 JDK 17 和 Android SDK 36。

```bash
./gradlew assembleDebug
./gradlew ktlintCheck
./gradlew -PtvPreview=true :app:assembleTvPreview
```

电视测试包位于 `app/build/outputs/apk/tvPreview/`。

## 致谢

- [aaa1115910/bv](https://github.com/aaa1115910/bv)
- [cat3399/blbl](https://github.com/cat3399/blbl)
- [akdanmaku](https://github.com/Frost819/AkDanmaku)

## License

[MIT](LICENSE) © aaa1115910, Frost819
