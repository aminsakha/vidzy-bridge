package ir.kidzyland.story.debug.developertools.util

import android.Manifest
import android.app.Activity
import android.app.Application
import android.content.ContentProvider
import android.content.ContentValues
import android.content.pm.PackageManager
import android.database.Cursor
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import ir.kidzyland.story.MainActivity

/** Debug-only startup hook; the release manifest and MainActivity have no tools wiring. */
class DeveloperToolsInitializer : ContentProvider() {
    override fun onCreate(): Boolean {
        val application = context?.applicationContext as? Application ?: return false
        application.registerActivityLifecycleCallbacks(object : Application.ActivityLifecycleCallbacks {
            override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) {
                if (activity !is MainActivity) return
                val permission = activity.registerForActivityResult(
                    ActivityResultContracts.RequestPermission(),
                ) { granted -> if (granted) DeveloperToolsNotifier.show(activity) }
                activity.lifecycle.addObserver(object : DefaultLifecycleObserver {
                    private var permissionRequested = savedInstanceState != null

                    override fun onResume(owner: LifecycleOwner) {
                        if (Build.VERSION.SDK_INT < 33 || activity.checkSelfPermission(
                                Manifest.permission.POST_NOTIFICATIONS,
                            ) == PackageManager.PERMISSION_GRANTED
                        ) {
                            DeveloperToolsNotifier.show(activity)
                        } else if (!permissionRequested) {
                            permissionRequested = true
                            permission.launch(Manifest.permission.POST_NOTIFICATIONS)
                        }
                    }
                })
            }

            override fun onActivityStarted(activity: Activity) = Unit
            override fun onActivityResumed(activity: Activity) = Unit
            override fun onActivityPaused(activity: Activity) = Unit
            override fun onActivityStopped(activity: Activity) = Unit
            override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) = Unit
            override fun onActivityDestroyed(activity: Activity) = Unit
        })
        return true
    }

    override fun query(uri: Uri, projection: Array<out String>?, selection: String?,
        selectionArgs: Array<out String>?, sortOrder: String?): Cursor? = null
    override fun getType(uri: Uri): String? = null
    override fun insert(uri: Uri, values: ContentValues?): Uri? = null
    override fun delete(uri: Uri, selection: String?, selectionArgs: Array<out String>?): Int = 0
    override fun update(uri: Uri, values: ContentValues?, selection: String?,
        selectionArgs: Array<out String>?): Int = 0
}
