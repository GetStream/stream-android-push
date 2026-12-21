/*
 * Copyright (c) 2014-2022 Stream.io Inc. All rights reserved.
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

import android.content.Context
import com.xiaomi.mipush.sdk.MiPushClient
import com.xiaomi.mipush.sdk.MiPushCommandMessage
import com.xiaomi.mipush.sdk.MiPushMessage
import com.xiaomi.mipush.sdk.PushMessageReceiver
import io.getstream.android.push.PushProvider
import io.getstream.android.push.interceptor.PushEventInterceptor
import io.getstream.android.push.interceptor.StreamPushInterceptor
import io.getstream.log.StreamLog

/**
 * Receiver that handle Push Notifications from Xiaomi servers.
 */
public class ChatXiaomiMessagingReceiver : PushMessageReceiver() {
  private val logger = StreamLog.getLogger("Push:Xiaomi")
  private var interceptor: PushEventInterceptor? = null

  /**
   * This method is called when a push notification is received from Xiaomi Servers.
   *
   * @param context The [Context] where this code is run.
   * @param miPushMessage A [MiPushMessage] that contains inifo about the push notification.
   */
  override fun onReceivePassThroughMessage(
    context: Context,
    miPushMessage: MiPushMessage
  ) {
    logger.i { "[onReceiveXiaomiPassThroughMessage] miPushMessage: $miPushMessage" }
    try {
      if (StreamPushInterceptor.interceptor != null) {
        if (StreamPushInterceptor.interceptor?.preOnRemoteMessage(PushProvider.XIAOMI) == false) {
          return
        }
      }

      XiaomiMessagingDelegate.handleMiPushMessage(miPushMessage)
        .also {
          when (it) {
            true -> logger.d { "[onReceivePassThroughMessage] message handled successfully" }
            false -> logger.d { "[onReceivePassThroughMessage] message was not handled" }
          }
        }
    } catch (exception: IllegalStateException) {
      logger.e(exception) { "[onReceivePassThroughMessage] error while handling remote message" }
    }
  }

  /**
   * This method is called when the device is registered on Xiaomi Servers.
   *
   * @param context The [Context] where this code is run.
   * @param miPushCommandMessage A [MiPushCommandMessage] that contains inifo about the device.
   */
  override fun onReceiveRegisterResult(
    context: Context,
    miPushCommandMessage: MiPushCommandMessage
  ) {
    logger.d {
      "[onReceiveXiaomiRegisterResult] command: ${miPushCommandMessage.command}, " +
        "resultCode: ${miPushCommandMessage.resultCode}"
    }
    val token = miPushCommandMessage.commandArguments?.firstOrNull()
    if (!isCurrentRegistration(token, MiPushClient.getRegId(context))) {
      logger.d { "[onReceiveRegisterResult] ignored a register result that doesn't match the current Xiaomi registration" }
      return
    }
    try {
      if (StreamPushInterceptor.interceptor != null) {
        if (StreamPushInterceptor.interceptor?.preOnNewToken(PushProvider.XIAOMI) == false) {
          return
        }
      }

      XiaomiMessagingDelegate.registerXiaomiToken(miPushCommandMessage, "")
    } catch (exception: IllegalStateException) {
      logger.e(exception) { "[onReceiveRegisterResult] error while registering Xiaomi Token" }
    }
  }
}

/**
 * Whether a register result carries the registration ID that the Xiaomi SDK currently holds.
 *
 * The Xiaomi SDK stores the new registration ID before it delivers the register result, so a result
 * whose token differs from [currentRegId] doesn't come from the current registration.
 *
 * @param token The registration ID carried by the register result.
 * @param currentRegId The registration ID returned by [MiPushClient.getRegId].
 */
internal fun isCurrentRegistration(token: String?, currentRegId: String?): Boolean =
  !token.isNullOrEmpty() && token == currentRegId
