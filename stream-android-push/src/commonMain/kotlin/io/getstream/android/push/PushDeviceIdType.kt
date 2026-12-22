/*
 * Copyright (c) 2014-2026 Stream.io Inc. All rights reserved.
 *
 * Licensed under the Stream License;
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *    https://github.com/GetStream/stream-android-push/blob/main/LICENSE
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package io.getstream.android.push

import kotlin.jvm.JvmField

/**
 * What the token of a [PushDevice] holds, when it is not a registration token.
 *
 * @property value The value sent to the Stream backend.
 */
public data class PushDeviceIdType(val value: String) {

  public companion object {
    /** A Firebase Installation ID (FID). Valid only for [PushProvider.FIREBASE]. */
    @JvmField
    public val FID: PushDeviceIdType = PushDeviceIdType("fid")
  }
}
