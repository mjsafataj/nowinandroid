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

package com.google.samples.apps.nowinandroid.feature.news.impl.detail

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.google.samples.apps.nowinandroid.core.designsystem.component.DynamicAsyncImage
import com.google.samples.apps.nowinandroid.core.model.data.OkNews
import com.google.samples.apps.nowinandroid.core.ui.ErrorMessage
import com.google.samples.apps.nowinandroid.feature.news.impl.ViewState
import com.google.samples.apps.nowinandroid.feature.news.impl.ViewState.Failure
import com.google.samples.apps.nowinandroid.feature.news.impl.ViewState.Init
import com.google.samples.apps.nowinandroid.feature.news.impl.ViewState.Loading
import com.google.samples.apps.nowinandroid.feature.news.impl.ViewState.Success

@Composable
fun NewsDetailScreen(
    newsId: String,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: OkNewsDetailViewModel = hiltViewModel(),
) {
    val newsState by viewModel.newsState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.getNews(newsId)
    }


    NewsDetailContent(
        uiState = newsState,
        onBackClick = onBackClick,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun NewsDetailContent(
    uiState: ViewState<NewsDetailSuccess>,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            GetAppbar(onBackClick)
        },
    ) { paddingValues ->

        when (uiState) {
            is Init -> {
                Box(modifier = Modifier
                    .fillMaxSize()
                    .height(100.dp)
                )
            }

            is Loading -> {

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .wrapContentSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator()
                }
            }

            is Success -> {
                val news = uiState.data.news
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    contentPadding = PaddingValues(bottom = 24.dp),
                ) {

                    item {
                        GetNewsImage(news)
                    }

                    item {
                        GetNewsContent(news)
                    }
                }
            }

            is Failure -> {
                ErrorMessage(uiState.error.message ?: "Unknown error!")
            }
        }
    }
}

@Composable
fun GetNewsImage(news: OkNews) {
    return DynamicAsyncImage(
        imageUrl = news.og,
        contentDescription = news.title,
        modifier = Modifier
            .fillMaxWidth()
            .height(240.dp),
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GetAppbar(onBackClick: () -> Unit) {
    return TopAppBar(
        title = {},
        navigationIcon = {
            IconButton(
                onClick = onBackClick,
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                )
            }
        },
    )
}

@Composable
fun GetNewsContent(news: OkNews) {
    return Column(
        modifier = Modifier.padding(20.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
        ) {
            DynamicAsyncImage(
                imageUrl = news.sourceIcon,
                contentDescription = news.source,
                modifier = Modifier
                    .clip(CircleShape)
                    .size(36.dp),
            )

            Spacer(
                modifier = Modifier.width(10.dp),
            )

            Text(
                text = news.source,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        Spacer(
            modifier = Modifier.height(16.dp),
        )

        Text(
            text = news.title,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
        )

        Spacer(
            modifier = Modifier.height(24.dp),
        )
    }
}