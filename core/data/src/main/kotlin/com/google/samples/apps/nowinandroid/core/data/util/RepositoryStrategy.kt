package com.google.samples.apps.nowinandroid.core.data.util

sealed class RepositoryStrategy {
    data object OfflineFirst : RepositoryStrategy()
    data object Remote : RepositoryStrategy()
    data object Local: RepositoryStrategy()
    data object NoStrategy: RepositoryStrategy()
}