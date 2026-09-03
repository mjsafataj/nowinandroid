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

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.samples.apps.nowinandroid.core.common.result.Result
import com.google.samples.apps.nowinandroid.core.common.result.Result.Success
import com.google.samples.apps.nowinandroid.core.domain.GetOkNewsListUseCase
import com.google.samples.apps.nowinandroid.core.domain.GetOkNewsUseCase
import com.google.samples.apps.nowinandroid.core.model.data.OkNews
import com.google.samples.apps.nowinandroid.core.network.utils.ErrorParser
import com.google.samples.apps.nowinandroid.core.network.utils.withErrorMessage
import com.google.samples.apps.nowinandroid.core.network.utils.withErrorThrowable
import com.google.samples.apps.nowinandroid.feature.news.impl.ViewState
import com.google.samples.apps.nowinandroid.feature.news.impl.ViewState.Failure
import com.google.samples.apps.nowinandroid.feature.news.impl.ViewState.Init
import com.google.samples.apps.nowinandroid.feature.news.impl.ViewState.Loading
import com.google.samples.apps.nowinandroid.feature.news.impl.list.NewsListSuccess
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.update
import javax.inject.Inject

@HiltViewModel()
class OkNewsDetailViewModel @Inject constructor(
    private val getOkNewsUseCase: GetOkNewsUseCase,
) : ViewModel() {
    private val _newsState = MutableStateFlow<ViewState<NewsDetailSuccess>>(Init)
    val newsState: StateFlow<ViewState<NewsDetailSuccess>> get() = _newsState.asStateFlow()
    private var job: Job? = null

    fun getNews(newsId: String) {
        job = getOkNewsUseCase(newsId)
            .onStart {
                _newsState.value = Loading
            }.onEach { news ->
                handelResult(news)
            }
            .catch { error ->
                _newsState.value =
                    Failure(error = ErrorParser().withErrorThrowable(error))
            }.launchIn(viewModelScope)
    }

    private fun handelResult(
        newsResult: Result<OkNews?>,
    ) {
        when (newsResult) {
            is Success -> {
                val OkNews = newsResult.data
                if (OkNews != null) {
                    _newsState.value = ViewState.Success(
                        data = NewsDetailSuccess(news = OkNews),
                    )
                } else
                    _newsState.value = Failure(
                        error = ErrorParser().withErrorMessage("News not found!"),
                    )
            }

            is Error -> {
                _newsState.value =
                    Failure(error = ErrorParser().withErrorThrowable(newsResult))
            }

            else -> {}
        }
    }
}

data class NewsDetailSuccess(
    val news: OkNews,
)