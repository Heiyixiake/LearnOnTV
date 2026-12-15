package com.studyontv.tv

import android.content.Context

/**
 * 在线更新源（中文个人版）：
 * 上游原先走蒲公英（appKey 属于原作者账号），换成本仓库后不再使用蒲公英发布源，
 * 因此这里不做任何在线检查；版本更新通过 U 盘/安装包覆盖安装，手工下载页指向本仓库 Releases。
 * 保留类与方法签名，Updater.kt / ApkInstaller.kt / UpdateActivity.kt 无需改动。
 */
object Pgyer {
    val pageUrl get() = AppLinks.RELEASES_URL
    const val USER_AGENT = "Mozilla/5.0 (Linux; Android 5.0; LearnOnTV) AppleWebKit/537.36 LearnOnTV-Updater"

    fun info(context: Context, current: String, currentCode: Int): Updater.Info? = null
}
