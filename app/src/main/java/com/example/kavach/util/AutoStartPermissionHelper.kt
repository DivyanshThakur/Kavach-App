package com.example.kavach.util

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import java.util.Locale

object AutoStartPermissionHelper {

        private val BRAND_XIAOMI = "xiaomi"
        private val BRAND_REDMI = "redmi"
        private val BRAND_POCO = "poco"
        private val BRAND_OPPO = "oppo"
        private val BRAND_VIVO = "vivo"
        private val BRAND_LETV = "letv"
        private val BRAND_HONOR = "honor"
        private val BRAND_ASUS = "asus"
        private val BRAND_ONEPLUS = "oneplus"

        // Intents for various manufacturers
        private val AUTOSTART_INTENTS =
                listOf(
                        // Xiaomi / Redmi / Poco
                        Intent().setComponent(
                                        ComponentName(
                                                "com.miui.securitycenter",
                                                "com.miui.permcenter.autostart.AutoStartManagementActivity"
                                        )
                                ),
                        Intent().setComponent(
                                        ComponentName(
                                                "com.miui.securitycenter",
                                                "com.miui.powercenter.autostart.AutoStartManagementActivity"
                                        )
                                ),

                        // Oppo
                        Intent().setComponent(
                                        ComponentName(
                                                "com.coloros.safecenter",
                                                "com.coloros.safecenter.permission.startup.StartupAppListActivity"
                                        )
                                ),
                        Intent().setComponent(
                                        ComponentName(
                                                "com.coloros.safecenter",
                                                "com.coloros.safecenter.startupapp.StartupAppListActivity"
                                        )
                                ),
                        Intent().setComponent(
                                        ComponentName(
                                                "com.oppo.safe",
                                                "com.oppo.safe.permission.startup.StartupAppListActivity"
                                        )
                                ),

                        // Vivo
                        Intent().setComponent(
                                        ComponentName(
                                                "com.vivo.permissionmanager",
                                                "com.vivo.permissionmanager.activity.BgStartUpManagerActivity"
                                        )
                                ),
                        Intent().setComponent(
                                        ComponentName(
                                                "com.iqoo.secure",
                                                "com.iqoo.secure.ui.phoneoptimize.BgStartUpManager"
                                        )
                                ),
                        Intent().setComponent(
                                        ComponentName(
                                                "com.vivo.permissionmanager",
                                                "com.vivo.permissionmanager.activity.PurviewTabActivity"
                                        )
                                ),

                        // Letv
                        Intent().setComponent(
                                        ComponentName(
                                                "com.letv.android.letvsafe",
                                                "com.letv.android.letvsafe.AutobootManageActivity"
                                        )
                                ),

                        // Honor / Huawei
                        Intent().setComponent(
                                        ComponentName(
                                                "com.huawei.systemmanager",
                                                "com.huawei.systemmanager.optimize.process.ProtectActivity"
                                        )
                                ),
                        Intent().setComponent(
                                        ComponentName(
                                                "com.huawei.systemmanager",
                                                "com.huawei.systemmanager.startupmgr.ui.StartupNormalAppListActivity"
                                        )
                                ),

                        // Asus
                        Intent().setComponent(
                                        ComponentName(
                                                "com.asus.mobilemanager",
                                                "com.asus.mobilemanager.entry.FunctionActivity"
                                        )
                                )
                                .setData(
                                        android.net.Uri.parse(
                                                "mobilemanager://function/entry/AutoStart"
                                        )
                                ),

                        // Oneplus
                        Intent().setComponent(
                                        ComponentName(
                                                "com.oneplus.security",
                                                "com.oneplus.security.chainlaunch.view.ChainLaunchAppListActivity"
                                        )
                                )
                )

        fun isAutoStartPermissionAvailable(): Boolean {
                val brand = Build.BRAND.lowercase(Locale.getDefault())
                val manufacturer = Build.MANUFACTURER.lowercase(Locale.getDefault())

                return brand in
                        listOf(
                                BRAND_XIAOMI,
                                BRAND_REDMI,
                                BRAND_POCO,
                                BRAND_OPPO,
                                BRAND_VIVO,
                                BRAND_LETV,
                                BRAND_HONOR,
                                BRAND_ASUS,
                                BRAND_ONEPLUS
                        ) ||
                        manufacturer in
                                listOf(
                                        BRAND_XIAOMI,
                                        BRAND_REDMI,
                                        BRAND_POCO,
                                        BRAND_OPPO,
                                        BRAND_VIVO,
                                        BRAND_LETV,
                                        BRAND_HONOR,
                                        BRAND_ASUS,
                                        BRAND_ONEPLUS
                                )
        }

        fun getAutoStartPermission(context: Context): Boolean {
                // Try to find a precise match first if we want to be smart,
                // but iterating through known intents is often safer as manufacturers move things
                // around.

                for (intent in AUTOSTART_INTENTS) {
                        if (isCallable(context, intent)) {
                                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                try {
                                        context.startActivity(intent)
                                        return true
                                } catch (e: Exception) {
                                        e.printStackTrace()
                                }
                        }
                }
                return false
        }

        private fun isCallable(context: Context, intent: Intent): Boolean {
                return try {
                        context.packageManager.resolveActivity(
                                intent,
                                PackageManager.MATCH_DEFAULT_ONLY
                        ) != null
                } catch (ignored: Exception) {
                        false
                }
        }
}
