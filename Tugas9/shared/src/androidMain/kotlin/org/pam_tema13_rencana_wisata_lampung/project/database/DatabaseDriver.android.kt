package org.pam_tema13_rencana_wisata_lampung.project.database

import android.content.Context
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.android.AndroidSqliteDriver

private var applicationContext: Context? = null

fun initializeDatabase(context: Context) {
    applicationContext = context.applicationContext
}

actual fun createSqlDriver(): SqlDriver {
    val context = checkNotNull(applicationContext) {
        "Database context is not initialized. Call initializeDatabase from MainActivity first."
    }
    return AndroidSqliteDriver(AppDatabase.Schema, context, "rencana-wisata.db")
}
