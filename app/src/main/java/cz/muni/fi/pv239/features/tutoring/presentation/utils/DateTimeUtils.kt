package cz.muni.fi.pv239.features.tutoring.presentation.utils

import com.google.firebase.Timestamp
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

fun LocalDate.toEpochMillis() : Long? = atStartOfDay(ZoneId.systemDefault())?.toInstant()?.toEpochMilli()

fun Long.toLocalDate() : LocalDate? = Instant.ofEpochMilli(this).atZone(ZoneId.systemDefault()).toLocalDate()

fun Timestamp.toLocalDate(): LocalDate = toInstant().atZone(ZoneId.systemDefault()).toLocalDate()
