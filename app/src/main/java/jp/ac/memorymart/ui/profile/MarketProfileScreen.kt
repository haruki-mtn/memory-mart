package jp.ac.memorymart.ui.profile

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import jp.ac.memorymart.R
import jp.ac.memorymart.domain.model.Seller
import jp.ac.memorymart.data.sample.SamplePosts
import jp.ac.memorymart.ui.components.MartButton
import jp.ac.memorymart.ui.theme.MemoryMartTheme
import jp.ac.memorymart.ui.detail.MarketSellerName
import jp.ac.memorymart.ui.home.SellerAvatar
import jp.ac.memorymart.ui.main.MarketGlyph
import jp.ac.memorymart.ui.main.MarketIcon
import jp.ac.memorymart.ui.main.MarketStyle

private val profileShape = RoundedCornerShape(16.dp)

@Composable
internal fun MarketProfileScreen(
    seller: Seller,
    status: String,
    postCount: Int,
    likedCount: Int,
    onOpenSeller: () -> Unit,
    onLogin: (() -> Unit)?,
    onPosts: () -> Unit,
    onLikes: () -> Unit,
    onAccount: () -> Unit,
    onAbout: () -> Unit,
    modifier: Modifier = Modifier,
    onSignUp: (() -> Unit)? = null,
) {
    Column(modifier) {
        MarketTabHeading(stringResource(R.string.market_profile))
        Column(
            modifier = Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState())
                .padding(
                    start = MarketStyle.horizontalPadding, end = MarketStyle.horizontalPadding,
                    top = 12.dp, bottom = MarketStyle.tabContentBottomPadding,
                ),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            ProfileCard(seller, status, postCount, onOpenSeller)
            if (onLogin != null) MartButton(stringResource(R.string.auth_tab_sign_in), onLogin)
            if (onSignUp != null) MartButton(stringResource(R.string.auth_tab_sign_up), onSignUp)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ProfileTile(stringResource(R.string.market_profile_posts), postCount, onPosts, Modifier.weight(1f))
                ProfileTile(stringResource(R.string.market_profile_likes), likedCount, onLikes, Modifier.weight(1f))
            }
            Column {
                ProfileRow(stringResource(R.string.market_profile_account), onAccount)
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                ProfileRow(stringResource(R.string.market_about), onAbout)
            }
        }
    }
}

@Composable
internal fun MarketTabHeading(title: String, action: @Composable () -> Unit = {}) {
    Row(
        modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)
            .padding(horizontal = MarketStyle.horizontalPadding),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(title, modifier = Modifier.weight(1f), style = MaterialTheme.typography.titleLarge)
        action()
    }
}

@Composable
private fun ProfileCard(seller: Seller, status: String, postCount: Int, onOpen: () -> Unit) {
    val description = stringResource(R.string.market_open_seller, seller.displayName)
    Surface(
        onClick = onOpen,
        modifier = Modifier.fillMaxWidth().semantics { contentDescription = description },
        shape = profileShape,
        color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.08f),
    ) {
        Row(
            Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SellerAvatar(seller, size = 56.dp)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                MarketSellerName(seller)
                Text(status, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(
                    stringResource(R.string.market_profile_stats, postCount),
                    style = MaterialTheme.typography.labelMedium,
                )
            }
            MarketGlyph(MarketIcon.CHEVRON, MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun ProfileTile(title: String, count: Int, onOpen: () -> Unit, modifier: Modifier = Modifier) {
    Surface(
        onClick = onOpen, modifier = modifier.heightIn(min = MarketStyle.minTouchTarget), shape = profileShape,
        color = MaterialTheme.colorScheme.surfaceVariant,
    ) {
        Box(Modifier.padding(horizontal = 10.dp, vertical = 12.dp), contentAlignment = Alignment.Center) {
            Text(stringResource(R.string.market_profile_entry_count, title, count), style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
private fun ProfileRow(title: String, onOpen: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().heightIn(min = MarketStyle.minTouchTarget)
            .clickable(role = Role.Button, onClick = onOpen).padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(title, Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
        MarketGlyph(MarketIcon.CHEVRON, MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Preview(showBackground = true, widthDp = 360)
@Composable
private fun MarketProfilePreview() {
    MemoryMartTheme {
        MarketProfileScreen(
            SamplePosts.currentSeller, stringResource(R.string.market_profile_guest), 2, 1,
            {}, {}, {}, {}, {}, {},
        )
    }
}
