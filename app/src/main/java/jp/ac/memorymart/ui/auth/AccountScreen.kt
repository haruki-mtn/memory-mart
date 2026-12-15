package jp.ac.memorymart.ui.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import jp.ac.memorymart.R
import jp.ac.memorymart.data.auth.AuthRepository
import jp.ac.memorymart.data.auth.AuthUser
import jp.ac.memorymart.ui.detail.MarketPageBar
import jp.ac.memorymart.ui.theme.MemoryMartTheme

@Composable
internal fun AccountRoute(auth: AuthRepository, configured: Boolean, onBack: () -> Unit) {
    val user by auth.currentUser.collectAsStateWithLifecycle()
    AccountScreen(user, configured, onBack)
}

@Composable
private fun AccountScreen(user: AuthUser?, configured: Boolean, onBack: () -> Unit) {
    Scaffold(topBar = { MarketPageBar(stringResource(R.string.account_heading), onBack, centered = true) }) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding)
                .verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                stringResource(
                    when {
                        user != null -> R.string.account_sign_in_anonymous
                        configured -> R.string.market_profile_guest
                        else -> R.string.market_cloud_unavailable
                    },
                ),
                style = MaterialTheme.typography.titleLarge,
            )
            user?.displayName?.let { Text(stringResource(R.string.account_display_name_value, it)) }
            user?.userId?.let { Text(stringResource(R.string.account_user_id_value, it)) }
            if (user != null) {
                Text(
                    stringResource(R.string.account_anonymous_note),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 760)
@Composable
private fun AccountPreview() {
    MemoryMartTheme { AccountScreen(AuthUser("preview", null, "0001"), true, {}) }
}
