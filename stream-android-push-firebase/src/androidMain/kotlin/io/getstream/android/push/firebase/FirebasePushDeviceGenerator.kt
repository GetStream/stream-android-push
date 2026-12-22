/*
 * Copyright (c) 2014-2025 Stream.io Inc. All rights reserved.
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

import android.content.Context
import android.content.pm.PackageManager
import com.google.android.gms.common.ConnectionResult
import com.google.android.gms.common.GoogleApiAvailabilityLight
import com.google.firebase.installations.FirebaseInstallations
import com.google.firebase.messaging.FirebaseMessaging
import io.getstream.android.push.PushDevice
import io.getstream.android.push.PushDeviceGenerator
import io.getstream.android.push.PushDeviceIdType
import io.getstream.android.push.PushProvider
import io.getstream.log.StreamLog

/**
 * Generator responsible for providing information needed to register Firebase push notifications provider
 *
 * When the app turns on Firebase's FID mode (`firebase_messaging_installation_id_enabled`, Firebase Messaging 25.1.0
 * and later), it generates a [PushDevice] with the Firebase Installation ID instead of a registration token. In that
 * mode, the generator does not register the app instance with FCM: keep Firebase's auto-init on, or call
 * `FirebaseMessaging.register()` at app startup. It reads the installation ID of the default `FirebaseApp`, and
 * generates no [PushDevice] when the app has no default `FirebaseApp`.
 *
 * @param firebaseMessaging The [FirebaseMessaging] instance used for retrieving the token.
 * @param providerName The push provider name.
 * @param context The context used to check if Firebase is available on this device.
 */
public class FirebasePushDeviceGenerator @JvmOverloads constructor(
  private val firebaseMessaging: FirebaseMessaging = FirebaseMessaging.getInstance(),
  private val providerName: String,
  private val context: Context
) : PushDeviceGenerator {

  private val logger = StreamLog.getLogger("Push:Firebase")

  override fun isValidForThisDevice(): Boolean {
    val isValidForThisDevice =
      GoogleApiAvailabilityLight.getInstance().isGooglePlayServicesAvailable(context) == ConnectionResult.SUCCESS
    logger.i { "Is Firebase available on on this device -> $isValidForThisDevice" }
    return isValidForThisDevice
  }

  override fun onPushDeviceGeneratorSelected() {
    FirebaseMessagingDelegate.fallbackProviderName = providerName
  }

  override fun asyncGeneratePushDevice(onPushDeviceGenerated: (pushDevice: PushDevice) -> Unit) {
    logger.i { "Getting Firebase token" }
    firebaseMessaging.token.addOnCompleteListener {
      if (it.isSuccessful) {
        logger.i { "Firebase returned token successfully" }
        onPushDeviceGenerated(
          PushDevice(
            token = it.result,
            pushProvider = PushProvider.FIREBASE,
            providerName = providerName
          )
        )
      } else if (shouldUseInstallationId(it.exception, context.isFirebaseInstallationIdEnabled())) {
        generateInstallationIdPushDevice(onPushDeviceGenerated)
      } else {
        logger.i { "Error: Firebase didn't returned token" }
      }
    }
  }

  private fun generateInstallationIdPushDevice(onPushDeviceGenerated: (pushDevice: PushDevice) -> Unit) {
    logger.i { "Firebase Installation ID mode is on, getting the installation ID" }
    val firebaseInstallations = try {
      FirebaseInstallations.getInstance()
    } catch (exception: IllegalStateException) {
      logger.e(exception) { "Error: there is no default FirebaseApp to read the installation ID from" }
      return
    }
    firebaseInstallations.id.addOnCompleteListener {
      if (it.isSuccessful) {
        logger.i { "Firebase returned installation ID successfully" }
        onPushDeviceGenerated(
          PushDevice(
            token = it.result,
            pushProvider = PushProvider.FIREBASE,
            providerName = providerName,
            idType = PushDeviceIdType.FID
          )
        )
      } else {
        logger.i { "Error: Firebase didn't return the installation ID" }
      }
    }
  }
}

/**
 * Firebase Messaging 25.1.0 and later fail [FirebaseMessaging.getToken] with an [IllegalStateException] when the
 * app turns on FID mode. Older versions ignore the flag and keep returning tokens.
 */
internal fun shouldUseInstallationId(tokenError: Exception?, isInstallationIdEnabled: Boolean): Boolean =
  isInstallationIdEnabled && tokenError is IllegalStateException

/** Reads the manifest flag the same way Firebase Messaging does. */
private fun Context.isFirebaseInstallationIdEnabled(): Boolean = try {
  packageManager.getApplicationInfo(packageName, PackageManager.GET_META_DATA).metaData
    ?.takeIf { it.containsKey(FID_ENABLED_METADATA_KEY) }
    ?.getBoolean(FID_ENABLED_METADATA_KEY)
    ?: false
} catch (_: PackageManager.NameNotFoundException) {
  false
}

private const val FID_ENABLED_METADATA_KEY = "firebase_messaging_installation_id_enabled"
