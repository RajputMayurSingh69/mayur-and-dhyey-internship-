package com.example.mayuranddhyeyinternshipproject.data.repository

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AuthProfileResolutionPolicyTest {

    @Test
    fun shouldRedirectToPrimaryAccount_whenEmptyDuplicateUidDiffersFromIndexedMainUid_evenIfOnboarded() {
        assertTrue(
            AuthProfileResolutionPolicy.shouldRedirectToPrimaryAccount(
                currentUid = "pw-uid",
                indexedUid = "google-uid",
                currentHasNoMedicines = true
            )
        )
    }

    @Test
    fun shouldNotRedirect_whenSameUidOrHasMedicinesOrIndexMissing() {
        assertFalse(
            AuthProfileResolutionPolicy.shouldRedirectToPrimaryAccount(
                currentUid = "google-uid",
                indexedUid = "google-uid",
                currentHasNoMedicines = true
            )
        )
        assertFalse(
            AuthProfileResolutionPolicy.shouldRedirectToPrimaryAccount(
                currentUid = "pw-uid",
                indexedUid = "google-uid",
                currentHasNoMedicines = false
            )
        )
        assertFalse(
            AuthProfileResolutionPolicy.shouldRedirectToPrimaryAccount(
                currentUid = "pw-uid",
                indexedUid = "",
                currentHasNoMedicines = true
            )
        )
    }

    @Test
    fun shouldUpdatePrimaryEmailIndex_onlyWhenMissingOrActiveUidOwnsMedicines() {
        assertTrue(
            AuthProfileResolutionPolicy.shouldUpdatePrimaryEmailIndex(
                indexExists = false,
                existingIndexedUid = "",
                activeUid = "google-uid",
                activeHasMedicines = false
            )
        )
        assertTrue(
            AuthProfileResolutionPolicy.shouldUpdatePrimaryEmailIndex(
                indexExists = true,
                existingIndexedUid = "pw-uid",
                activeUid = "google-uid",
                activeHasMedicines = true
            )
        )
        assertFalse(
            AuthProfileResolutionPolicy.shouldUpdatePrimaryEmailIndex(
                indexExists = true,
                existingIndexedUid = "google-uid",
                activeUid = "google-uid",
                activeHasMedicines = true
            )
        )
        assertFalse(
            AuthProfileResolutionPolicy.shouldUpdatePrimaryEmailIndex(
                indexExists = true,
                existingIndexedUid = "google-uid",
                activeUid = "pw-uid",
                activeHasMedicines = false
            )
        )
    }
}
