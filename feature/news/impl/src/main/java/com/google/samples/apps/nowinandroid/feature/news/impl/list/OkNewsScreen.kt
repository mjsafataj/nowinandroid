/*
 * Copyright 2026 The Android Open Source Project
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

package com.google.samples.apps.nowinandroid.feature.news.impl.list

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.google.samples.apps.nowinandroid.core.designsystem.component.NiaBackground
import com.google.samples.apps.nowinandroid.core.designsystem.theme.NiaTheme
import com.google.samples.apps.nowinandroid.core.ui.DevicePreviews
import com.google.samples.apps.nowinandroid.core.ui.ErrorMessage
import com.google.samples.apps.nowinandroid.core.ui.ItemNotFound
import com.google.samples.apps.nowinandroid.core.ui.NetworkError
import com.google.samples.apps.nowinandroid.feature.news.impl.ViewState.Failure
import com.google.samples.apps.nowinandroid.feature.news.impl.ViewState.Init
import com.google.samples.apps.nowinandroid.feature.news.impl.ViewState.Loading
import com.google.samples.apps.nowinandroid.feature.news.impl.ViewState.Success
import kotlinx.coroutines.flow.collectLatest
import com.google.samples.apps.nowinandroid.core.ui.LocalSnackbarHostState
import com.google.samples.apps.nowinandroid.feature.news.impl.ViewState

@Composable
fun OkNewsListScreen(
    modifier: Modifier = Modifier,
    onNewsClick: (String) -> Unit,
    viewModel: OkNewsListViewModel = hiltViewModel(),
    snackbarHostState: SnackbarHostState = LocalSnackbarHostState.current,
) {
    val newsListState by viewModel.newsListState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.errorMessages.collectLatest { errorMessage ->
            if (errorMessage != null) {
                snackbarHostState.showSnackbar(
                    message = errorMessage,
                    duration = SnackbarDuration.Short,
                )
            }
        }
    }


    NewsContent(
        onNewsClick = onNewsClick,
        onRefresh = {
            viewModel.refreshNewsList()
        },
        modifier = modifier,
        uiState = newsListState,
    )
}

@Composable
fun NewsContent(
    onNewsClick: (String) -> Unit,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
    uiState: ViewState<NewsListSuccess>,
) {

    PullToRefreshBox(
        isRefreshing = uiState is Success && uiState.data.isRefreshing,
        onRefresh = onRefresh,
        modifier = modifier.fillMaxSize(),
    ) {
        LazyColumn(
            modifier = modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                horizontal = 16.dp,
                vertical = 12.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {

            when (uiState) {
                is Init -> {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .height(100.dp),
                        )
                    }
                }

                is Loading -> {
                    item {
                        Box(
                            modifier = Modifier
                                .fillParentMaxSize()  // Takes full parent size
                                .wrapContentSize(), // Centers content
                            contentAlignment = Alignment.Center,
                        ) {
                            CircularProgressIndicator()
                        }
                    }
                }

                is Success -> {
                    val news = uiState.data.newsList
                    if (news.isEmpty()) {
                        if (uiState.data.isOnline)
                            item {
                                ItemNotFound("Item Not found")
                            }
                        else
                            item {
                                NetworkError("No Network! Please check yor connection.")
                            }
                    } else
                        items(
                            items = news,
                            key = { it.id },
                        ) { item ->
                            NewsItem(
                                news = item,
                                onClick = {
                                    onNewsClick(item.id)
                                },
                            )
                        }
                }

                is Failure -> {
                    item {
                        ErrorMessage(uiState.error.message ?: "Unknown error!")
                    }
                }

            }
        }
    }
}

@DevicePreviews
@Composable
fun InterestsScreenEmpty() {
    NiaTheme {
        NiaBackground {
            OkNewsListScreen(
                onNewsClick = {},
            )
        }
    }
}
