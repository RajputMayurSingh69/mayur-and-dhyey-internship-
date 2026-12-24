package com.example.mayuranddhyeyinternshipproject.data.repository

import com.example.mayuranddhyeyinternshipproject.data.model.UserProfile
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AuthProfileResolutionPolicyTest {

    @Test
    fun shouldCheckPrimaryEmailIndex_whenDocMissingOrOnboardingIncomplete() {
        assertTrue(AuthProfileResolutionPolicy.shouldCheckPrimaryEmailIndex(docExists = false, existingProfile = null))
        assertTrue(
            AuthProfileResolutionPolicy.shouldCheckPrimaryEmailIndex(
                docExists = true,
                existingProfile = UserProfile(uid = "pw-uid", onboardingCompleted = false)
            )
        )
        assertFalse(
            AuthProfileResolutionPolicy.shouldCheckPrimaryEmailIndex(
                docExists = true,
                existingProfile = UserProfile(uid = "pw-uid", onboardingCompleted = true)
            )
        )
    }

    @Test
    fun shouldRedirectToPrimaryAccount_whenEmptyDuplicateUidDiffersFromIndexedMainUid() {
        assertTrue(
            AuthProfileResolutionPolicy.shouldRedirectToPrimaryAccount(
                currentUid = "pw-uid",
                indexedUid = "google-uid",
                existingProfile = null,
                currentHasNoMedicines = true
            )
        )
        assertTrue(
            AuthProfileResolutionPolicy.shouldRedirectToPrimaryAccount(
                currentUid = "pw-uid",
                indexedUid = "google-uid",
                existingProfile = UserProfile(uid = "pw-uid", onboardingCompleted = false),
                currentHasNoMedicines = true
            )
        )
    }

    @Test
    fun shouldNotRedirect_whenSameUidOrOnboardedOrHasMedicines() {
        assertFalse(
            AuthProfileResolutionPolicy.shouldRedirectToPrimaryAccount(
                currentUid = "google-uid",
                indexedUid = "google-uid",
                existingProfile = UserProfile(uid = "google-uid", onboardingCompleted = false),
                currentHasNoMedicines = true
            )
        )
        assertFalse(
            AuthProfileResolutionPolicy.shouldRedirectToPrimaryAccount(
                currentUid = "pw-uid",
                indexedUid = "google-uid",
                existingProfile = UserProfile(uid = "pw-uid", onboardingCompleted = true),
                currentHasNoMedicines = true
            )
        )
        assertFalse(
            AuthProfileResolutionPolicy.shouldRedirectToPrimaryAccount(
                currentUid = "pw-uid",
                indexedUid = "google-uid",
                existingProfile = UserProfile(uid = "pw-uid", onboardingCompleted = false),
                currentHasNoMedicines = false
            )
        )
        assertFalse(
            AuthProfileResolutionPolicy.shouldRedirectToPrimaryAccount(
                currentUid = "pw-uid",
                indexedUid = "",
                existingProfile = null,
                currentHasNoMedicines = true
            )
        )
    }
}
