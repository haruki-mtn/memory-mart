package jp.ac.memorymart.ui.auth

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import jp.ac.memorymart.R
import jp.ac.memorymart.data.auth.AuthRepository
import jp.ac.memorymart.data.auth.AuthUser
import jp.ac.memorymart.domain.model.Seller
import jp.ac.memorymart.ui.components.MartButton
import jp.ac.memorymart.ui.detail.MarketPageBar
import jp.ac.memorymart.ui.main.MarketStyle
import jp.ac.memorymart.ui.home.SellerAvatar
import jp.ac.memorymart.ui.theme.MemoryMartTheme
import kotlinx.coroutines.launch

@Composable
fun AccountRoute(
    auth: AuthRepository,
    onBack: () -> Unit,
    onSignedOut: () -> Unit,
    onLogin: (() -> Unit)? = null,
    onSignUp: (() -> Unit)? = null,
) {
    val user by auth.currentUser.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    var signingOut by remember { mutableStateOf(false) }
    val current = user
    if (current == null) {
        if (!signingOut && onLogin != null && onSignUp != null) {
            Scaffold(topBar = { MarketPageBar(stringResource(R.string.account_heading), onBack, centered = true) }) { padding ->
                Column(
                    Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding).padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(stringResource(R.string.market_profile_guest))
                    MartButton(stringResource(R.string.auth_tab_sign_in), onLogin)
                    MartButton(stringResource(R.string.auth_tab_sign_up), onSignUp)
                }
            }
        } else {
            LaunchedEffect(Unit) { if (!signingOut) onBack() }
        }
    } else {
        AccountScreen(
            user = current,
            onSignOut = {
                if (!signingOut) {
                    signingOut = true
                    scope.launch {
                        auth.signOut()
                        onSignedOut()
                    }
                }
            },
            onBack = onBack,
        )
    }
}

@Composable
private fun AccountScreen(user: AuthUser, onSignOut: () -> Unit, onBack: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val displayName = user.displayName?.trim().orEmpty()
    val profileName = displayName.ifEmpty { stringResource(R.string.market_comment_me) }
    var confirmSignOut by rememberSaveable { mutableStateOf(false) }
    Scaffold(topBar = { MarketPageBar(stringResource(R.string.account_heading), onBack, centered = true) }) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding)
                .verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
                SellerAvatar(Seller(user.uid, profileName, "", isMe = true), size = 64.dp)
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(profileName, style = MaterialTheme.typography.titleLarge)
                    Text(
                        stringResource(R.string.market_profile_signed_in),
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                    )
                }
            }
            Column {
                AccountInfo(
                    stringResource(R.string.auth_display_name_label),
                    displayName.ifEmpty { stringResource(R.string.account_name_missing_description) },
                )
                AccountInfo(
                    stringResource(R.string.auth_email),
                    user.email.orEmpty().ifBlank { stringResource(R.string.account_name_missing) },
                    singleLine = true,
                )
                user.userId?.let { AccountInfo(stringResource(R.string.account_user_id), it) }
                AccountInfo(stringResource(R.string.account_sign_in_method), stringResource(R.string.account_sign_in_email))
            }
            Column {
                HorizontalDivider(color = colors.outlineVariant)
                Row(
                    Modifier.fillMaxWidth().heightIn(min = MarketStyle.minTouchTarget)
                        .clickable(role = Role.Button) { confirmSignOut = true }.padding(vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(stringResource(R.string.account_sign_out), style = MaterialTheme.typography.bodyLarge)
                }
                HorizontalDivider(color = colors.outlineVariant)
            }
            Text(
                stringResource(R.string.account_local_note),
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
            )
        }
    }
    if (confirmSignOut) {
        AlertDialog(
            onDismissRequest = { confirmSignOut = false },
            title = { Text(stringResource(R.string.account_sign_out_confirm)) },
            containerColor = colors.surface,
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmSignOut = false
                        onSignOut()
                    },
                    modifier = Modifier.heightIn(min = MarketStyle.minTouchTarget),
                ) { Text(stringResource(R.string.account_sign_out)) }
            },
            dismissButton = {
                TextButton(
                    onClick = { confirmSignOut = false },
                    modifier = Modifier.heightIn(min = MarketStyle.minTouchTarget),
                ) { Text(stringResource(R.string.post_cancel)) }
            },
        )
    }
}

@Composable
private fun AccountInfo(label: String, value: String, singleLine: Boolean = false) {
    Row(
        Modifier.fillMaxWidth().heightIn(min = MarketStyle.minTouchTarget).padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, Modifier.weight(0.4f), style = MaterialTheme.typography.bodyMedium)
        Text(
            value,
            Modifier.weight(0.6f),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.End,
            maxLines = if (singleLine) 1 else Int.MAX_VALUE,
            overflow = TextOverflow.Ellipsis,
        )
    }
    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
}

@Preview(showBackground = true, widthDp = 360, heightDp = 760)
@Composable
private fun AccountPreview() {
    MemoryMartTheme { AccountScreen(AuthUser("preview", "guest@example.com", null), {}, {}) }
}
