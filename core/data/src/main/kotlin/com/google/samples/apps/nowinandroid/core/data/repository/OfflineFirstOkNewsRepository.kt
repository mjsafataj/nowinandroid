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

package com.google.samples.apps.nowinandroid.core.data.repository

import android.util.Log
import com.google.samples.apps.nowinandroid.core.common.network.Dispatcher
import com.google.samples.apps.nowinandroid.core.common.network.NiaDispatchers.IO
import com.google.samples.apps.nowinandroid.core.common.result.Result
import com.google.samples.apps.nowinandroid.core.common.result.asResult
import com.google.samples.apps.nowinandroid.core.data.Synchronizer
import com.google.samples.apps.nowinandroid.core.database.dao.OkNewsDao
import com.google.samples.apps.nowinandroid.core.database.model.OkNewsEntity
import com.google.samples.apps.nowinandroid.core.database.model.asExternalModel
import com.google.samples.apps.nowinandroid.core.model.data.OkNews
import com.google.samples.apps.nowinandroid.core.network.OkNewsNetworkDataSource
import com.google.samples.apps.nowinandroid.core.network.model.asExternalModel
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import kotlin.collections.map

/**
 * Disk storage backed implementation of the [TopicsRepository].
 * Reads are exclusively from local storage to support offline access.
 */
internal class OkNewsRepositoryImpl @Inject constructor(
    private val okNewsDao: OkNewsDao,
    private val network: OkNewsNetworkDataSource,
    @Dispatcher(IO) private val ioDispatcher: CoroutineDispatcher,
) : OkNewsRepository {

    override fun getNewsFromLocal(): Flow<Result<List<OkNews>>> =
        okNewsDao
            .getAllNews()
            .map { Result.Success(data = it.map(OkNewsEntity::asExternalModel)) }
            .catch { Result.Error(exception = it) }
            .flowOn(ioDispatcher)

    override fun getAllNewsRemote(): Flow<Result<List<OkNews>>> =
        flow<Result<List<OkNews>>> {
            val response = network.getOkNews()

            val news = response.entries.reversed().flatMap { (category, items) ->
                items.reversed().map { item ->
                    val news = item.asExternalModel()
                    OkNewsEntity(
                        id = news.title + news.source,
                        link = news.link,
                        og = news.og,
                        source = news.source,
                        sourceIcon = news.sourceIcon,
                        title = news.title,
                        category = category,
                        time = System.nanoTime().toString(),
                    )

                }
            }

            if (news.isNotEmpty()) {
                okNewsDao.insertNewsList(news)
            }

            emit(
                Result.Success(
                    news.map { it.asExternalModel() },
                ),
            )
        }.flowOn(ioDispatcher)

    override fun getNews(id: String): Flow<Result<OkNews?>> =
        okNewsDao
            .getNews(id)
            .map { Result.Success(data = it?.asExternalModel()) }
            .catch { Result.Error(exception = it) }
            .flowOn(ioDispatcher)

    override fun searchAllOkNews(
        query: String,
    ): Flow<Result<List<OkNews>>> =
        okNewsDao
            .searchAllOkNews(query)
            .map { Result.Success(data = it.map(OkNewsEntity::asExternalModel)) }
            .catch { Result.Error(exception = it) }
            .flowOn(ioDispatcher)

    override suspend fun syncWith(synchronizer: Synchronizer): Boolean = true
}
