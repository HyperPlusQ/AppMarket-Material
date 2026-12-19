package top.app.market.data.install.backend

import android.Manifest
import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.os.Build
import top.app.market.data.install.InstallPipelineException
import top.app.market.domain.model.install.InstallFailureCode
import top.app.market.domain.model.installer.InstallerMode

/**
 * 应用自身作为系统特权应用时的静默安装方式。
 * 只有系统应用且同时持有 INSTALL_PACKAGES / UPDATE_PACKAGES_WITHOUT_USER_ACTION 时才可用。
 */
internal object PrivilegedInstallationCapability {
    fun isAvailable(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return false
        val flags = context.applicationInfo.flags
        val isSystemApp = flags and SYSTEM_APP_FLAGS != 0
        if (!isSystemApp) return false
        return context.checkSelfPermission(Manifest.permission.INSTALL_PACKAGES) ==
            PackageManager.PERMISSION_GRANTED &&
            context.checkSelfPermission(Manifest.permission.UPDATE_PACKAGES_WITHOUT_USER_ACTION) ==
            PackageManager.PERMISSION_GRANTED
    }

    private const val SYSTEM_APP_FLAGS =
        ApplicationInfo.FLAG_SYSTEM or ApplicationInfo.FLAG_UPDATED_SYSTEM_APP
}

internal class PrivilegedInstallerBackend(
    private val context: Context,
) : InstallerBackend {
    override val mode: InstallerMode = InstallerMode.PRIVILEGED

    override suspend fun open(callerPackageName: String): PackageInstallerAccess {
        if (!PrivilegedInstallationCapability.isAvailable(context)) {
            throw InstallPipelineException(
                InstallFailureCode.UNKNOWN_SOURCES_PERMISSION,
                "System privileged installation is not available on this device",
            )
        }
        return PackageInstallerAccess(
            packageInstaller = context.packageManager.packageInstaller,
            installerPackageName = context.packageName,
        )
    }
}
