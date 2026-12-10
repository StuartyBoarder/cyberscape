package com.sw.cyberscape

import javafx.application.Application

/**
 * The application entry point. A separate launcher avoids the "JavaFX runtime
 * components are missing" error when running from the classpath.
 **/
class Launcher {
    companion object {
        @JvmStatic
        fun main(args: Array<String>) {
            Application.launch(CyberScape::class.java, *args)
        }
    }
}
