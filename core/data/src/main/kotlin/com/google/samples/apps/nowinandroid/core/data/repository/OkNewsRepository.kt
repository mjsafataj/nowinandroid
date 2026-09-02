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

import com.google.samples.apps.nowinandroid.core.common.result.Result
import com.google.samples.apps.nowinandroid.core.data.Syncable
import com.google.samples.apps.nowinandroid.core.model.data.OkNews
import com.google.samples.apps.nowinandroid.core.model.data.Topic
import kotlinx.coroutines.flow.Flow

interface OkNewsRepository : Syncable {
    /**
     * Gets the available local OkNews as a stream
     */
    fun getNewsFromLocal(): Flow<Result<List<OkNews>?>>

    /**
     * Gets the available OkNews as a stream
     */
    fun getAllNewsRemote(): Flow<Result<List<OkNews>?>>

    /**
     * Search for available OkNews as a stream
     */
    fun searchAllOkNews(query: String): Flow<Result<List<OkNews>?>>

    /**
     * Gets the a OkNews as a stream
     */
    fun getNews(id: String): Flow<Result<OkNews?>>

}
