package jp.ac.memorymart

import jp.ac.memorymart.data.auth.AuthInput
import jp.ac.memorymart.data.auth.AuthMessages
import jp.ac.memorymart.data.auth.AuthUser
import jp.ac.memorymart.domain.AccountPresence
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AuthLogicTest {
    @Test
    fun emailAndPasswordRules() {
        assertEquals(AuthMessages.INVALID_EMAIL, AuthInput.checkEmail("not-an-email"))
        assertEquals(AuthMessages.INVALID_EMAIL, AuthInput.checkEmail("a@b"))
        assertEquals(AuthMessages.INVALID_EMAIL, AuthInput.checkEmail(""))
        assertNull(AuthInput.checkEmail("  visitor@example.com  "))
        assertFalse(AuthInput.isEmail("visitor@example..com"))
        assertTrue(AuthInput.isEmail("visitor@example.com"))

        assertEquals(AuthMessages.SHORT_PASSWORD, AuthInput.checkPassword("short"))
        assertEquals(AuthMessages.SHORT_PASSWORD, AuthInput.checkPassword("1234567"))
        assertNull(AuthInput.checkPassword("12345678"))
        assertEquals(
            AuthMessages.DISPLAY_NAME_LONG,
            AuthInput.checkDisplayName("あいうえおかきくけこさしす"),
        )
        assertNull(AuthInput.checkDisplayName("あいうえおかきくけこさし"))
        assertNull(AuthInput.checkDisplayName("   "))
    }

    @Test
    fun firebaseCodesStayShortAndDoNotRevealWhetherTheMailExists() {
        assertEquals(AuthMessages.INVALID_EMAIL, AuthMessages.fromCode("ERROR_INVALID_EMAIL"))
        assertEquals(AuthMessages.SHORT_PASSWORD, AuthMessages.fromCode("ERROR_WEAK_PASSWORD"))
        assertEquals(AuthMessages.ALREADY_REGISTERED, AuthMessages.fromCode("ERROR_EMAIL_ALREADY_IN_USE"))
        assertEquals(AuthMessages.WRONG_CREDENTIALS, AuthMessages.fromCode("ERROR_WRONG_PASSWORD"))
        assertEquals(AuthMessages.WRONG_CREDENTIALS, AuthMessages.fromCode("ERROR_USER_NOT_FOUND"))
        assertEquals(AuthMessages.WRONG_CREDENTIALS, AuthMessages.fromCode("ERROR_INVALID_CREDENTIAL"))
        assertEquals(AuthMessages.NETWORK, AuthMessages.fromCode("ERROR_NETWORK_REQUEST_FAILED"))
        assertEquals(AuthMessages.TOO_MANY, AuthMessages.fromCode("ERROR_TOO_MANY_REQUESTS"))
        assertEquals(AuthMessages.NOT_CONFIGURED, AuthMessages.fromCode("ERROR_OPERATION_NOT_ALLOWED"))
        assertEquals(AuthMessages.GENERIC, AuthMessages.fromCode(null))
        assertEquals(AuthMessages.GENERIC, AuthMessages.fromCode("ERROR_INTERNAL_ERROR"))
    }

    @Test
    fun entranceNameUsesDisplayNameThenMailThenFallback() {
        assertEquals(
            "ハル",
            AccountPresence.visitorName(AuthUser("1", "visitor@example.com", "ハル")),
        )
        assertEquals(
            "visitor",
            AccountPresence.visitorName(AuthUser("1", "visitor@example.com", "  ")),
        )
        assertEquals(
            "アカウント",
            AccountPresence.visitorName(AuthUser("1", null, null)),
        )
    }
}
