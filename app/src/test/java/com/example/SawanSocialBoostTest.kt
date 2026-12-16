package com.example

import com.example.data.CampaignStatus
import com.example.data.DocumentationGuides
import com.example.data.SecurityUtils
import com.example.data.SocialPlatform
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SawanSocialBoostTest {

    @Test
    fun `password hashing verifies valid passwords and rejects wrong ones`() {
        val salt = SecurityUtils.generateSalt()
        val hash = SecurityUtils.hashPassword("SawanStrongPass99", salt)
        assertTrue(SecurityUtils.verifyPassword("SawanStrongPass99", salt, hash))
        assertFalse(SecurityUtils.verifyPassword("WrongPass", salt, hash))
    }

    @Test
    fun `public social url validation enforces https and official platform domains`() {
        assertNull(SecurityUtils.validatePublicSocialUrl(SocialPlatform.INSTAGRAM, "https://instagram.com/sawanofficial"))
        assertNull(SecurityUtils.validatePublicSocialUrl(SocialPlatform.YOUTUBE, "https://youtube.com/@sawanstudio"))
        assertNull(SecurityUtils.validatePublicSocialUrl(SocialPlatform.FACEBOOK, "https://facebook.com/sawanpage"))
        assertNull(SecurityUtils.validatePublicSocialUrl(SocialPlatform.TIKTOK, "https://tiktok.com/@sawancreator"))
        assertNull(SecurityUtils.validatePublicSocialUrl(SocialPlatform.TELEGRAM, "https://t.me/sawansocial"))

        assertNotNull(SecurityUtils.validatePublicSocialUrl(SocialPlatform.INSTAGRAM, "http://instagram.com/insecure"))
        assertNotNull(SecurityUtils.validatePublicSocialUrl(SocialPlatform.YOUTUBE, "https://127.0.0.1/admin"))
        assertNotNull(SecurityUtils.validatePublicSocialUrl(SocialPlatform.FACEBOOK, "javascript:alert(1)"))
        assertNotNull(SecurityUtils.validatePublicSocialUrl(SocialPlatform.TELEGRAM, "https://evil.com/t.me"))
    }

    @Test
    fun `referral code generator and email validator produce valid outputs`() {
        val code = SecurityUtils.generatePersonalReferralCode("Sawan Kumar")
        assertEquals(8, code.length)
        assertTrue(code.startsWith("SAWA"))
        assertTrue(SecurityUtils.isValidEmail("creator@sawansocial.com"))
        assertFalse(SecurityUtils.isValidEmail("bad-email"))
    }

    @Test
    fun `enums and documentation guides include required templates`() {
        assertEquals(5, SocialPlatform.entries.size)
        assertEquals(6, CampaignStatus.entries.size)
        assertTrue(DocumentationGuides.firestoreRulesTemplate.contains("special_referral_codes"))
        assertTrue(DocumentationGuides.cloudFunctionsTemplate.contains("verifyReferralAndCredit"))
        assertTrue(DocumentationGuides.androidBuildAndPlayGuide.contains("com.aistudio.sawansocialboost.xkpqzr"))
    }
}
