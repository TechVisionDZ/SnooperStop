package com.techvisiondz.snooperstop.security.detection

import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import com.techvisiondz.snooperstop.security.admin.SnooperStopDeviceAdminReceiver

class SecurityMonitor(private val context: Context) {

    private val devicePolicyManager = context.getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager
    private val adminComponent = ComponentName(context, SnooperStopDeviceAdminReceiver::class.java)

    fun isDeviceAdminActive(): Boolean {
        return devicePolicyManager.isAdminActive(adminComponent)
    }

    fun getAdminComponent(): ComponentName = adminComponent
}
