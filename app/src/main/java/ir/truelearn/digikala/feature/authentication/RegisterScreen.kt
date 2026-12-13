package ir.truelearn.digikala.feature.authentication

import ir.truelearn.digikala.core.designsystem.component.ShopFieldKind
import ir.truelearn.digikala.feature.profile.MyEditText
import ir.truelearn.digikala.feature.profile.MyButton
import ir.truelearn.digikala.feature.profile.LoadingButton
import ir.truelearn.digikala.feature.profile.TermsAndRulesText
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.hilt.navigation.compose.hiltViewModel
import ir.truelearn.digikala.R
import ir.truelearn.digikala.data.remote.NetworkResult
import ir.truelearn.digikala.ui.theme.darkText
import ir.truelearn.digikala.ui.theme.selectedBottomBar
import ir.truelearn.digikala.ui.theme.spacing
import ir.truelearn.digikala.util.Constants
import ir.truelearn.digikala.util.InputValidation
import ir.truelearn.digikala.util.InputValidation.isValidPassword
import ir.truelearn.digikala.viewmodel.DataStoreViewModel
import ir.truelearn.digikala.feature.profile.SignInUiState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collectLatest

@Composable
fun RegisterScreen(
    state: SignInUiState,
    onPasswordChange: (String) -> Unit,
    onLogin: () -> Unit,
) {
    val context = LocalContext.current
    LaunchedEffect(state.result) {
        if (state.result is NetworkResult.Error) {
            Toast.makeText(context, R.string.login_failed, Toast.LENGTH_LONG).show()
        }
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(onClick = { }) {
                Icon(
                    painter = painterResource(
                        id = R.drawable.digi_settings
                    ), contentDescription = "",
                    modifier = Modifier
                        .padding(
                            MaterialTheme.spacing.small
                        )
                        .size(MaterialTheme.spacing.semiLarge),
                    tint = MaterialTheme.colors.selectedBottomBar
                )
            }

            IconButton(onClick = {}) {
                Icon(
                    Icons.Filled.Close,
                    contentDescription = "Close",
                    modifier = Modifier
                        .padding(MaterialTheme.spacing.small),
                    tint = MaterialTheme.colors.selectedBottomBar
                )
            }
        }

        Spacer(modifier = Modifier.height(MaterialTheme.spacing.extraLarge))

        Text(
            text = stringResource(id = R.string.set_password_text),
            modifier = Modifier.padding(
                horizontal = MaterialTheme.spacing.semiLarge
            ),
            style = MaterialTheme.typography.h6,
            color = MaterialTheme.colors.darkText,
            fontWeight = FontWeight.Bold
        )

        MyEditText(
            value = state.phone,
            placeholder = stringResource(id = R.string.phone_and_email),
            onValueChange = {},
        )


        MyEditText(
            value = state.password,
                kind = ShopFieldKind.Password,
            placeholder = stringResource(id = R.string.set_password),
            onValueChange = {
                onPasswordChange(it)
            }
        )


        Spacer(modifier = Modifier.height(MaterialTheme.spacing.medium))

        if (state.submitting) {
            LoadingButton()
        } else {
            MyButton(text = stringResource(id = R.string.digikala_login)) {
                if (isValidPassword(state.password)) {

                    onLogin()

                } else {
                    Toast.makeText(
                        context,
                        context.resources.getText(R.string.password_format_error),
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }


    }


}