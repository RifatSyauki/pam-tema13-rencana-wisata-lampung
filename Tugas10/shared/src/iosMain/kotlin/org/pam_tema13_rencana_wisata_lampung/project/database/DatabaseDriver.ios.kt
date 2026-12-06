package org.pam_tema13_rencana_wisata_lampung.project.database

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.native.NativeSqliteDriver

actual fun createSqlDriver(): SqlDriver = NativeSqliteDriver(
    schema = AppDatabase.Schema,
    name = "rencana-wisata.db",
)
