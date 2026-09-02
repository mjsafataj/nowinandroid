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

package com.google.samples.apps.nowinandroid.core.network.utils

import retrofit2.HttpException
import com.google.samples.apps.nowinandroid.core.model.data.ErrorType

class GeneralError {
    var errorType: ErrorType? = null
    var throwable: Throwable? = null
    var message: String? = null
}


fun GeneralError.withErrorMessage(message: String? = null): GeneralError {
    this.message = message
    return this
}

fun GeneralError.withErrorThrowable(throwable: Throwable? = null): GeneralError {
    this.throwable = throwable
    if (throwable != null) {
        if (throwable is HttpException) {
            this.errorType = when (throwable.code()) {
                401, 403 -> ErrorType.AUTHORIZED
                404 -> ErrorType.NOT_FOUND
                400 -> ErrorType.BAD_REQUEST
                in 500..598 -> ErrorType.SERVER_ERROR
                else -> ErrorType.UNKNOWN_REMOTE
            }
        } else {
            this.message = throwable.message
        }
    }

    return this
}