package com.apporganiser.data

import androidx.compose.runtime.Immutable

/** An installed app that has a launcher entry. No icon is loaded on purpose. */
@Immutable
data class AppEntry(
    val packageName: String,
    val label: String,
)
