package dev.sayed.uns.presentation.screens.signup.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import dev.sayed.uns.designsystem.components.BottomSheet
import dev.sayed.uns.designsystem.components.Button
import dev.sayed.uns.designsystem.components.Text
import dev.sayed.uns.designsystem.theme.Theme
import dev.sayed.uns.presentation.components.OtpInputField
import org.jetbrains.compose.resources.stringResource
import uns.presentation.generated.resources.Res
import uns.presentation.generated.resources.resend_code
import uns.presentation.generated.resources.resend_code_in
import uns.presentation.generated.resources.verify_code
import uns.presentation.generated.resources.verify_otp_desc
import uns.presentation.generated.resources.verify_otp_title

@Composable
fun OtpVerificationBottomSheet(
    isVisible: Boolean,
    email: String,
    otpCode: String,
    isLoading: Boolean,
    resendCountdown: Int,
    onOtpCodeChange: (String) -> Unit,
    onVerifyClick: () -> Unit,
    onResendClick: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    BottomSheet(
        isVisible = isVisible,
        onDismiss = onDismiss,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = stringResource(Res.string.verify_otp_title),
                style = Theme.textStyle.headline.largeBold18,
                color = Theme.color.surfaces.onSurface,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = stringResource(Res.string.verify_otp_desc, email),
                style = Theme.textStyle.body.mediumMedium12,
                color = Theme.color.surfaces.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(24.dp))

            OtpInputField(
                value = otpCode,
                onValueChange = onOtpCodeChange,
                onDone = {
                    if (otpCode.length == 6 && !isLoading) {
                        onVerifyClick()
                    }
                }
            )

            Spacer(modifier = Modifier.height(24.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (resendCountdown > 0) {
                    Text(
                        text = stringResource(Res.string.resend_code_in, resendCountdown),
                        style = Theme.textStyle.body.mediumMedium12,
                        color = Theme.color.surfaces.onSurfaceVariant
                    )
                } else {
                    Text(
                        text = stringResource(Res.string.resend_code),
                        style = Theme.textStyle.title.mediumMedium14,
                        color = Theme.color.brand.primary,
                        modifier = Modifier.clickable(onClick = onResendClick)
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                text = stringResource(Res.string.verify_code),
                onClick = onVerifyClick,
                isLoading = isLoading,
                isEnabled = otpCode.length == 6 && !isLoading,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
