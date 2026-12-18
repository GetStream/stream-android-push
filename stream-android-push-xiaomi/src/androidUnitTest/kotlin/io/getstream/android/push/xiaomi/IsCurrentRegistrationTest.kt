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
package io.getstream.android.push.xiaomi

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

internal class IsCurrentRegistrationTest {

  @Test
  fun `a token equal to the current registration ID is accepted`() {
    assertTrue(isCurrentRegistration(token = "regid-1", currentRegId = "regid-1"))
  }

  @Test
  fun `a token different from the current registration ID is ignored`() {
    assertFalse(isCurrentRegistration(token = "regid-2", currentRegId = "regid-1"))
  }

  @Test
  fun `a token is ignored when there is no current registration`() {
    assertFalse(isCurrentRegistration(token = "regid-1", currentRegId = null))
    assertFalse(isCurrentRegistration(token = "regid-1", currentRegId = ""))
  }

  @Test
  fun `a missing token is ignored`() {
    assertFalse(isCurrentRegistration(token = null, currentRegId = null))
    assertFalse(isCurrentRegistration(token = "", currentRegId = ""))
    assertFalse(isCurrentRegistration(token = null, currentRegId = "regid-1"))
  }
}
