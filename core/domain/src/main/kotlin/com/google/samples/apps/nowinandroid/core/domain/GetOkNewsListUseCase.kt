/*
 * Copyright 2022 The Android Open Source Project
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

package com.google.samples.apps.nowinandroid.core.domain

import com.google.samples.apps.nowinandroid.core.data.repository.OkNewsRepository
import com.google.samples.apps.nowinandroid.core.data.util.RepositoryStrategy
import com.google.samples.apps.nowinandroid.core.model.data.OkNews
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.merge
import javax.inject.Inject
import com.google.samples.apps.nowinandroid.core.common.result.Result
/**
 * A use case which obtains a list of news.
 */
class GetOkNewsListUseCase @Inject constructor(
    private val okNewsRepository: OkNewsRepository,
) {
    /**
     * Returns a list of news.
     *
     * @param strategy - how we should fetch data.
     */
    operator fun invoke(strategy: RepositoryStrategy): Flow<NewsListResult> = flow {
        when (strategy) {
            RepositoryStrategy.OfflineFirst -> {
                emitAll(
                    merge(
                        okNewsRepository.getNewsFromLocal().map { news ->
                            NewsListResult(
                                newsListResult = news,
                                source = NewsDataSource.Local,
                            )
                        },
                        okNewsRepository.getAllNewsRemote().map { news ->
                            NewsListResult(
                                newsListResult = news,
                                source = NewsDataSource.Remote,
                            )
                        },
                    )
                )
            }

            RepositoryStrategy.Remote -> {
                emitAll(
                    okNewsRepository.getAllNewsRemote().map { news ->
                        NewsListResult(
                            newsListResult = news,
                            source = NewsDataSource.Remote,
                        )
                    },
                )
            }

            RepositoryStrategy.Local -> {
                emitAll(
                    okNewsRepository.getNewsFromLocal().map { news ->
                        NewsListResult(
                            newsListResult = news,
                            source = NewsDataSource.Local,
                        )
                    },
                )
            }

            RepositoryStrategy.NoStrategy -> emitAll(
                okNewsRepository.getAllNewsRemote().map { news ->
                    NewsListResult(
                        newsListResult = news,
                        source = NewsDataSource.Remote,
                    )
                },
            )
        }
    }.flowOn(Dispatchers.IO)
}

sealed interface NewsDataSource {
    data object Local : NewsDataSource
    data object Remote : NewsDataSource
}

data class NewsListResult(
    val newsListResult: Result<List<OkNews>?>,
    val source: NewsDataSource,
)