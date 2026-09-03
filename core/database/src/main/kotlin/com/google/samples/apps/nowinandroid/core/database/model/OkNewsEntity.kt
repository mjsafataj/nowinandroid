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

package com.google.samples.apps.nowinandroid.core.database.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.samples.apps.nowinandroid.core.model.data.NewsResource
import com.google.samples.apps.nowinandroid.core.model.data.OkNews
import kotlinx.datetime.Instant

/**
 * Defines an NiA news resource.
 */
@Entity(
    tableName = "ok_news",
)
data class OkNewsEntity(
    @PrimaryKey(autoGenerate = false)
    @ColumnInfo(name = "id")
    val id: String,
    @ColumnInfo(name = "title")
    val title: String,
    @ColumnInfo(name = "link")
    val link: String,
    @ColumnInfo(name = "og")
    val og: String,
    @ColumnInfo(name = "header_image_url")
    val source: String,
    @ColumnInfo(name = "source_icon")
    val sourceIcon: String,
    @ColumnInfo(name = "category")
    val category: String,
    @ColumnInfo(name = "time")
    val time: String,
)

fun OkNewsEntity.asExternalModel() = OkNews(
    id = id,
    title = title,
    og = og,
    link = link,
    source = source,
    sourceIcon = sourceIcon,
    category = category,
)
