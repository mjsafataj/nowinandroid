/*
 * Copyright 2023 The Android Open Source Project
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

package com.google.samples.apps.nowinandroid.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.google.samples.apps.nowinandroid.core.database.model.NewsResourceFtsEntity
import com.google.samples.apps.nowinandroid.core.database.model.OkNewsEntity
import kotlinx.coroutines.flow.Flow

/**
 * DAO for [OkNewsEntity] access.
 */
@Dao
interface OkNewsDao {
    @Query("SELECT * FROM ok_news order by time desc")
    fun getAllNews(): Flow<List<OkNewsEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNewsList(newsList: List<OkNewsEntity>)

    @Query("SELECT * FROM ok_news WHERE title LIKE :query")
    fun searchAllOkNews(query: String): Flow<List<OkNewsEntity>>

    @Query("SELECT * FROM ok_news WHERE id = :id")
    fun getNews(id: String): Flow<OkNewsEntity?>

    @Query("DELETE FROM ok_news")
    suspend fun clearAllNews()
}
