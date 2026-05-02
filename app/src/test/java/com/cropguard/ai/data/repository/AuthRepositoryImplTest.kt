package com.cropguard.ai.data.repository

import com.cropguard.ai.data.local.dao.ScanDao
import com.cropguard.ai.data.local.dao.UserDao
import com.cropguard.ai.data.local.preferences.SessionPreferencesDataSource
import com.cropguard.ai.data.local.preferences.UserPreferencesDataSource
import com.cropguard.ai.data.security.EncryptedPrefsManager
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.messaging.FirebaseMessaging
import io.mockk.coVerify
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.runs
import kotlinx.coroutines.test.runTest
import org.junit.Test

class AuthRepositoryImplTest {

    @Test
    fun logout_clearsSessionAndUserScopedScanData() = runTest {
        val firebaseAuth = mockk<FirebaseAuth>(relaxed = true)
        val firebaseUser = mockk<FirebaseUser>()
        val sessionPrefs = mockk<SessionPreferencesDataSource>(relaxed = true)
        val userDao = mockk<UserDao>(relaxed = true)
        val scanDao = mockk<ScanDao>(relaxed = true)
        val encryptedPrefs = mockk<EncryptedPrefsManager>(relaxed = true)
        val userPrefs = mockk<UserPreferencesDataSource>(relaxed = true)

        every { firebaseUser.uid } returns "user-123"
        every { firebaseAuth.currentUser } returns firebaseUser
        every { firebaseAuth.signOut() } just runs

        val repository = AuthRepositoryImpl(
            firebaseAuth = firebaseAuth,
            firestore = mockk<FirebaseFirestore>(relaxed = true),
            firebaseMessaging = mockk<FirebaseMessaging>(relaxed = true),
            sessionPreferencesDataSource = sessionPrefs,
            userDao = userDao,
            scanDao = scanDao,
            encryptedPrefsManager = encryptedPrefs,
            userPreferencesDataSource = userPrefs
        )

        repository.logout()

        coVerify { sessionPrefs.clearLastActiveAt() }
        coVerify { sessionPrefs.clearCurrentUserId() }
        coVerify { scanDao.deleteByUserId("user-123") }
    }
}
