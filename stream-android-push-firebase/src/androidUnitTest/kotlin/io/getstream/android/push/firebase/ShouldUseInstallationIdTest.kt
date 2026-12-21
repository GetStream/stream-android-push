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
package io.getstream.android.push.firebase

import java.io.IOException
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

internal class ShouldUseInstallationIdTest {

  @Test
  fun `the installation ID is used when FID mode blocks the token`() {
    assertTrue(shouldUseInstallationId(tokenError = IllegalStateException(), isInstallationIdEnabled = true))
  }

  @Test
  fun `the installation ID is not used when the flag is off`() {
    assertFalse(shouldUseInstallationId(tokenError = IllegalStateException(), isInstallationIdEnabled = false))
  }

  @Test
  fun `the installation ID is not used when the token fails for another reason`() {
    assertFalse(shouldUseInstallationId(tokenError = IOException(), isInstallationIdEnabled = true))
    assertFalse(shouldUseInstallationId(tokenError = null, isInstallationIdEnabled = true))
  }
}
