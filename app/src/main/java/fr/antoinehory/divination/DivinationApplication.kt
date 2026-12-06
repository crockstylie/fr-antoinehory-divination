package fr.antoinehory.divination

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/**
 * Custom [Application] class for the Divination application.
 *
 * This class is the entry point of the application and is annotated with [HiltAndroidApp]
 * to trigger Hilt's code generation, including a base class for the application
 * that serves as the application-level dependency container.
 */
@HiltAndroidApp
class DivinationApplication : Application()
