package com.example.sporttrackermv.ui.screens

import android.app.Activity
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.sporttrackermv.R
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialException
import com.example.sporttrackermv.ui.viewmodel.AuthViewModel
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import kotlinx.coroutines.launch

/**
 * Authentication screen that allows the user to sign in using Google.
 *
 * @param authViewModel The [AuthViewModel] that handles authentication logic.
 */
@Composable
fun AuthScreen(
    authViewModel: AuthViewModel
) {

    val context = LocalContext.current
    val activity = context as Activity
    val credentialManager = remember { CredentialManager.create(context) }
    val scope = rememberCoroutineScope()

    /**
     * Launches the Google One-Tap sign-in flow.
     * Retrieves a Google ID token and passes it to the ViewModel.
     */
    fun launchGoogleSignIn() {
        scope.launch {
            try {
                val serverClientId = context.getString(R.string.default_web_client_id)

                val googleIdOption = GetGoogleIdOption.Builder()
                    .setServerClientId(serverClientId)
                    .setFilterByAuthorizedAccounts(false)
                    .setAutoSelectEnabled(false)
                    .build()

                val request = GetCredentialRequest.Builder()
                    .addCredentialOption(googleIdOption)
                    .build()

                val result = credentialManager.getCredential(
                    context = activity,
                    request = request
                )

                val credential = result.credential as? CustomCredential
                if (credential?.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                    val googleCred = GoogleIdTokenCredential.createFrom(credential.data)
                    // pass token to VM
                    authViewModel.onGoogleIdToken(googleCred.idToken)
                }
            } catch (e: GetCredentialException) {
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Image(
            painter = painterResource(R.drawable.ic_sport_tracker_icon),
            contentDescription = "",
            modifier = Modifier.size(300.dp)
        )
        Spacer(modifier = Modifier.height(40.dp))

        Image(
            modifier = Modifier.height(40.dp)
                .clickable { launchGoogleSignIn() },
            contentScale = ContentScale.Crop,
            painter = painterResource(R.drawable.google_sign_in),
            contentDescription = null
        )
    }
}
