package com.example.lcb.app.feature.settings

import android.app.Application
import android.util.Patterns
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.lcb.app.R
import com.example.lcb.app.di.ServiceLocator
import com.example.lcb.app.ui.components.AppTopBar
import com.example.lcb.app.ui.theme.LocalTranslateGoPalette
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class EmailBindingViewModel(application: Application) : AndroidViewModel(application) {
    private val settings = ServiceLocator.settings(application)
    val email = settings.translationEmail.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = null,
    )

    fun save(email: String, onSaved: () -> Unit) = viewModelScope.launch {
        settings.setTranslationEmail(email)
        onSaved()
    }
}

@Composable
fun EmailBindingScreen(
    onBack: () -> Unit,
    onSaved: () -> Unit,
    viewModel: EmailBindingViewModel = viewModel(),
) {
    val palette = LocalTranslateGoPalette.current
    val context = LocalContext.current
    val savedEmail by viewModel.email.collectAsState()
    var input by remember { mutableStateOf("") }
    var showError by remember { mutableStateOf(false) }
    val savedMessage = stringResource(R.string.email_binding_saved)

    LaunchedEffect(savedEmail) {
        input = savedEmail.orEmpty()
        showError = false
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .systemBarsPadding(),
    ) {
        AppTopBar(title = stringResource(R.string.screen_email_binding_title), onBack = onBack)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 24.dp),
        ) {
            Text(
                text = stringResource(R.string.email_binding_headline),
                style = MaterialTheme.typography.titleMedium,
                color = palette.textPrimary,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.email_binding_body),
                style = MaterialTheme.typography.bodyMedium,
                color = palette.textSecondary,
            )
            Spacer(Modifier.height(24.dp))
            OutlinedTextField(
                value = input,
                onValueChange = {
                    input = it
                    showError = false
                },
                label = { Text(stringResource(R.string.email_binding_placeholder)) },
                singleLine = true,
                isError = showError,
                supportingText = {
                    if (showError) Text(stringResource(R.string.email_binding_invalid))
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(20.dp))
            Button(
                onClick = {
                    val normalized = input.trim()
                    if (!Patterns.EMAIL_ADDRESS.matcher(normalized).matches()) {
                        showError = true
                        return@Button
                    }
                    viewModel.save(normalized) {
                        Toast.makeText(context, savedMessage, Toast.LENGTH_SHORT).show()
                        onSaved()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
            ) {
                Text(stringResource(R.string.email_binding_save))
            }
        }
    }
}
