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

- 系统启动底色衔接一套 Bevy 图标动画，首页同时加载当前栏目。首批内容就绪即淡出，首帧后最多等 450 毫秒，慢网显示骨架屏，按遥控器可提前结束等待。
- 电视遥控器焦点统一使用蓝色与 4% 放大；顶部 Tab 使用完整的圆角胶囊。
- 左侧默认显示主页、搜索、直播、个人、设置，移焦自动切换。分区和影视可在「设置 → 界面设置」独立开启。
- 搜索页只保留搜索输入和搜索历史，移除热搜、搜索建议及其额外网络请求。
- 精简扫码登录页，只保留二维码、登录状态和重试入口。
- 统一游客态、加载态、错误态和空状态的视觉表现。
- 优化首页网格滚动、预取、稳定 key、焦点恢复和弹幕默认关闭逻辑。
- 保留直播、评论、播放器增强、主题切换和本地诊断能力。
- 影视完整剧集需要大会员时，保留可用试看；无可用片源或试看结束时显示会员提示。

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
