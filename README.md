# LearnOnTV（中文版）

面向电视 / 平板 / 手机的学习与屏幕时间管理应用，基于 [chadyi/StudyOnTV](https://github.com/chadyi/StudyOnTV) 改造的**简体中文单语言版本**，并重做了首次启动的交付链路与各层级交互。

> 说明：本仓库默认私有。上游采用 **Source Available License — Personal Use Only**，对外分发/商用前请先确认已获得原作者授权（详见 [LICENSE](./LICENSE)）。

---

## 一、U 盘交付链路（面向接收方）

1. 把 `LearnOnTV-TV.apk` 拷贝到 U 盘，寄给使用者。
2. 使用者把 U 盘插到电视上安装 TV 版并打开。
3. **首次启动**进入「欢迎引导页」：
   - 右侧直接显示**家长端 App 二维码**（指向本仓库固定 Release 直链，扫出来下载的是本仓库发布的 `LearnOnTV-Parent.apk`，不是原作者版本）；
   - 左侧可点「在这台电视上配置权限」「直接开始学习」「退出到电视桌面」。
4. 手机扫码安装家长端 → 打开家长端 → 按提示用无线 ADB 帮电视一键开启悬浮窗 / 无障碍 / 通知使用权 / 使用情况 / 后台运行 / 防卸载等权限（电视弹框时按遥控器点「一律允许」）。
5. 回到电视点「直接开始学习」，之后正常答题 / 背闪卡即可。

完整交互层级（电视端、家长端、网页管理后台、返回键与隐藏入口规则）见 **[docs/interaction-flow.md](./docs/interaction-flow.md)**。

---

## 二、安装包与固定下载地址

三端安装包由 GitHub Actions 在每次推送到 `main` 时自动构建，并覆盖发布到固定标签 `build-latest`：

| 安装包 | 安装位置 | 固定直链 |
|---|---|---|
| `LearnOnTV-TV.apk` | 智能电视 / 盒子 / 投影仪（U 盘安装） | `https://github.com/Heiyixiake/LearnOnTV/releases/download/build-latest/LearnOnTV-TV.apk` |
| `LearnOnTV-Mobile.apk` | 安卓手机 / 平板 | `https://github.com/Heiyixiake/LearnOnTV/releases/download/build-latest/LearnOnTV-Mobile.apk` |
| `LearnOnTV-Parent.apk` | 家长安卓手机（电视首启页二维码下载） | `https://github.com/Heiyixiake/LearnOnTV/releases/download/build-latest/LearnOnTV-Parent.apk` |

- 电视端二维码内容 = `LearnOnTV-Parent.apk` 固定直链（代码中集中在 `AppLinks.kt`）。
- 应用内检查更新只需读 `main` 分支的 `update.json`（三端资产 URL 已指向固定直链）。
- **注意**：GitHub Release 资产只有在仓库**公开**时才能被未登录的手机扫码直接下载、被应用内更新直接读取。如果仓库保持私有，请任选其一：
  1. 把本仓库设为 Public（需自行评估上游许可与分发合规）；
  2. 新建一个公开的「仅发布安装包」仓库（例如 `LearnOnTV-Releases`），把其 Release 地址和 `update.json` 地址同步替换到 `AppLinks.kt`、`ParentLinks.kt`、`update.json` 与构建 workflow 中。

---

## 三、本地目录结构

```
app/native/app        Android TV / 手机平板端（Kotlin + 内置 WebView 学习页 app/web）
app/native/parent     家长端 App（仅 INTERNET + ACCESS_NETWORK_STATE，无线 ADB 开启电视权限）
parent-ui             局域网家长管理面板（React → 构建产物输出到 admin/）
app/web               电视端内置学习页（严格 ES5，兼容 Android 5/6 老电视 WebView）
update.json           应用内更新清单
docs/                 文档（交互流程、安装指引等）
```

---

## 四、本地开发与构建

环境要求：JDK 17、Node.js 24、Gradle 8.14.3、Android SDK。

```bash
# 1. 构建家长管理面板（生成 admin/，Android 编译依赖它）
cd parent-ui
npm ci
npm test        # 含 repo-guard / i18n-guard / ES5 校验
npm run build

# 2. 构建三端 Debug APK
cd ../app/native
gradle assembleTvDebug assembleMobileDebug :parent:assembleDebug --no-daemon
```

产物位置：
- `app/native/app/build/outputs/apk/tv/debug/app-tv-debug.apk`
- `app/native/app/build/outputs/apk/mobile/debug/app-mobile-debug.apk`
- `app/native/parent/build/outputs/apk/.../*.apk`

推送 `main` 后，`.github/workflows/build-apk.yml` 会自动跑同样的构建并把三个 APK 重命名为 `LearnOnTV-TV.apk / LearnOnTV-Mobile.apk / LearnOnTV-Parent.apk` 覆盖上传到 `build-latest` Release。

---

## 五、本次改造要点

- **全中文锁定**：四端仅保留 `zh-CN` / 默认 `values`，移除全部其它语言资源与语言切换入口。
- **启动页交付链**：新增 `WelcomeActivity`（`#/welcome`）欢迎引导页，含家长端二维码、配置权限、直接学习、退出桌面。
- **所有地址改为本仓库**：新增 `AppLinks.kt` / `ParentLinks.kt`，更新 `Updater`、`ParentUpdater`、`update.json`；移除蒲公英 SDK、Bugly、GA4 / Clarity 与原作者站点 / 微信群二维码。
- **管理密码可选**：不再在首启强制设置密码；进入家长设置时仍会引导创建密码，可跳过，未设密码时局域网登录会明确提示先在电视创建密码。
- **家长端聚焦授权**：ADB 向导只保留「开启电视权限」，去掉向电视推包装机与安装包来源选择。
- **交互文档化**：新增 [docs/interaction-flow.md](./docs/interaction-flow.md)。
