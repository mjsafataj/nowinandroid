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

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.samples.apps.nowinandroid.core.common.result.Result
import com.google.samples.apps.nowinandroid.core.common.result.Result.Success
import com.google.samples.apps.nowinandroid.core.data.repository.OkNewsRepository
import com.google.samples.apps.nowinandroid.core.data.util.NetworkMonitor
import com.google.samples.apps.nowinandroid.core.data.util.RepositoryStrategy
import com.google.samples.apps.nowinandroid.core.domain.GetOkNewsListUseCase
import com.google.samples.apps.nowinandroid.core.model.data.OkNews
import com.google.samples.apps.nowinandroid.core.network.utils.ErrorParser
import com.google.samples.apps.nowinandroid.core.network.utils.withErrorThrowable
import com.google.samples.apps.nowinandroid.feature.news.impl.ViewState
import com.google.samples.apps.nowinandroid.feature.news.impl.ViewState.Failure
import com.google.samples.apps.nowinandroid.feature.news.impl.ViewState.Loading
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.update
import javax.inject.Inject

@HiltViewModel()
class OkNewsListViewModel @Inject constructor(
    private val getOkNewsUseCase: GetOkNewsListUseCase,
    private val networkMonitor: NetworkMonitor,
) : ViewModel() {
    private val _newsListState =
        MutableStateFlow<ViewState<NewsListSuccess>>(
            ViewState.Init,
        )
    val newsListState: StateFlow<ViewState<NewsListSuccess>> get() = _newsListState.asStateFlow()
    private var job: Job? = null
    private val _errorMessages = MutableSharedFlow<String?>()
    val errorMessages: SharedFlow<String?> = _errorMessages.asSharedFlow()

    init {
        newsListDataObserver()
        refreshNewsList()
    }

    fun newsListDataObserver() {
        combine(
            networkMonitor.isOnline,
            getOkNewsUseCase(RepositoryStrategy.Local),
        ) { isOnline, result ->

            handelResult(result.newsListResult, isOnline)

        }.onStart {
            _newsListState.value = ViewState.Loading
        }.catch { error ->
            handelError(error)
        }.launchIn(viewModelScope)
    }

    fun refreshNewsList() {
        job?.cancel()
        job = getOkNewsUseCase(RepositoryStrategy.Remote)
            .onStart {
                _newsListState.update { state ->
                    when (state) {
                        is ViewState.Success -> {
                            state.copy(
                                data = state.data.copy(
                                    isRefreshing = true,
                                ),
                            )
                        }

                        else -> state
                    }
                }
            }.catch { error ->
                handelError(error)
            }.launchIn(viewModelScope)
    }

    private fun handelError(error: Throwable) {
        val state = _newsListState.value
        if (state is ViewState.Success && state.data.newsList.isEmpty())
            _newsListState.value = Failure(
                error = ErrorParser().withErrorThrowable(error),
            )
    }

    private fun handelResult(
        newsResult: Result<List<OkNews>?>,
        isOnline: Boolean,
        isRefreshing: Boolean = false,
    ) {
        when (newsResult) {
            is Success -> {
                _newsListState.value =
                    ViewState.Success(
                        data = NewsListSuccess(
                            newsList = newsResult.data ?: emptyList(),
                            isOnline = isOnline,
                            isRefreshing = isRefreshing,
                        ),
                    )
            }

            is Error -> {
                _newsListState.value = Failure(
                    error = ErrorParser().withErrorThrowable(newsResult),
                )
            }

            else -> {}
        }
    }
}

data class NewsListSuccess(
    val newsList: List<OkNews>,
    val isOnline: Boolean,
    val isRefreshing: Boolean = false,
)