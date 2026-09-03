/*
 * Copyright 2025 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.google.samples.apps.nowinandroid.feature.news.impl.navigation

import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.google.samples.apps.nowinandroid.core.navigation.Navigator
import com.google.samples.apps.nowinandroid.feature.news.api.navigation.OkNewsDetailNavKey
import com.google.samples.apps.nowinandroid.feature.news.api.navigation.OkNewsNavKey
import com.google.samples.apps.nowinandroid.feature.news.api.navigation.navigateToNewsDetails
import com.google.samples.apps.nowinandroid.feature.news.impl.detail.NewsDetailScreen
import com.google.samples.apps.nowinandroid.feature.news.impl.list.OkNewsListScreen

@OptIn(ExperimentalMaterial3AdaptiveApi::class)
fun EntryProviderScope<NavKey>.okNewsEntry(navigator: Navigator) {
    entry<OkNewsNavKey> {
        OkNewsListScreen(onNewsClick = navigator::navigateToNewsDetails)
    }
}

@OptIn(ExperimentalMaterial3AdaptiveApi::class)
fun EntryProviderScope<NavKey>.okNewsDetailEntry(navigator: Navigator) {
    entry<OkNewsDetailNavKey> { key ->

        val id = key.newsId
        NewsDetailScreen(
            newsId = id,
            onBackClick = { navigator.goBack() },
        )
    }
}