package com.example.storycanvas

import android.app.Activity
import android.app.Application
import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatDelegate

class StoryCanvasApp : Application() {

    override fun onCreate() {
        super.onCreate()

        val preferences = getSharedPreferences(
            "story_settings",
            MODE_PRIVATE
        )

        val mode = preferences.getInt(
            "theme_mode",
            AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
        )

        AppCompatDelegate.setDefaultNightMode(mode)

        StoryDatabase.getDatabase(this)

        Log.d("StoryTheme", "Theme mode: $mode")

        registerActivityLifecycleCallbacks(

            object : ActivityLifecycleCallbacks {

                override fun onActivityCreated(
                    activity: Activity,
                    savedInstanceState: Bundle?
                ) {
                    log(activity, "onCreate")
                }

                override fun onActivityStarted(
                    activity: Activity
                ) {
                    log(activity, "onStart")
                }

                override fun onActivityResumed(
                    activity: Activity
                ) {
                    log(activity, "onResume")
                }

                override fun onActivityPaused(
                    activity: Activity
                ) {
                    log(activity, "onPause")
                }

                override fun onActivityStopped(
                    activity: Activity
                ) {
                    log(activity, "onStop")
                }

                override fun onActivitySaveInstanceState(
                    activity: Activity,
                    outState: Bundle
                ) {
                    log(activity, "onSaveInstanceState")
                }

                override fun onActivityDestroyed(
                    activity: Activity
                ) {
                    log(activity, "onDestroy")
                }
            }
        )
    }

    private fun log(
        activity: Activity,
        method: String
    ) {
        Log.d(
            "StoryLifecycle",
            "${activity.javaClass.simpleName}: $method"
        )
    }
}