package org.pam_tema13_rencana_wisata_lampung.project.database

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver

actual fun createSqlDriver(): SqlDriver = JdbcSqliteDriver(
    url = "jdbc:sqlite:rencana-wisata.db",
    schema = AppDatabase.Schema,
)
