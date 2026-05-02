package com.cropguard.ai.data.local.dao

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.cropguard.ai.data.local.db.CropGuardDatabase
import com.cropguard.ai.data.local.entity.ScanEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ScanDaoTest {

    private lateinit var database: CropGuardDatabase
    private lateinit var dao: ScanDao

    @Before
    fun setup() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            CropGuardDatabase::class.java
        ).allowMainThreadQueries().build()
        dao = database.scanDao()
    }

    @After
    fun teardown() {
        database.close()
    }

    @Test
    fun insertAndGetById() = runTest {
        val entity = ScanEntity(
            id = 0L,
            userId = "u1",
            cropType = "Tomato",
            diseaseName = "healthy",
            severity = "healthy",
            confidence = 0.95,
            timestampMillis = System.currentTimeMillis(),
            imagePath = "/path",
            isSynced = false,
            metadataJson = "{}"
        )
        val id = dao.insertScan(entity)
        assertEquals(1L, id)
        val loaded = dao.getScanById(1L).first()
        assertEquals(1L, loaded!!.id)
        assertEquals("Tomato", loaded.cropType)
        assertEquals("healthy", loaded.diseaseName)
    }

    @Test
    fun getAllScansByUser_returnsOnlyCurrentUserOrderedByTimestamp() = runTest {
        dao.insertScan(ScanEntity(0L, "u1", "Corn", "rust", "diseased", 0.8, 1000L, "", false, "{}"))
        dao.insertScan(ScanEntity(0L, "u1", "Tomato", "healthy", "healthy", 0.9, 2000L, "", false, "{}"))
        dao.insertScan(ScanEntity(0L, "u2", "Yam", "healthy", "healthy", 0.9, 3000L, "", false, "{}"))
        val list = dao.getAllScansByUser("u1").first()
        assertEquals(2, list.size)
        assertEquals(2000L, list[0].timestampMillis)
        assertEquals(1000L, list[1].timestampMillis)
    }

    @Test
    fun getAllScansByUser_userB_seesNoRowsFromUserA() = runTest {
        dao.insertScan(ScanEntity(0L, "user_a", "Corn", "rust", "diseased", 0.8, 1000L, "/a", false, "{}"))
        val bList = dao.getAllScansByUser("user_b").first()
        assertEquals(0, bList.size)
        val aList = dao.getAllScansByUser("user_a").first()
        assertEquals(1, aList.size)
    }

    @Test
    fun delete_removesScan() = runTest {
        val id = dao.insertScan(ScanEntity(0L, "u1", "Tomato", "h", "healthy", 0.9, 1000L, "", false, "{}"))
        dao.deleteScan(ScanEntity(id, "u1", "Tomato", "h", "healthy", 0.9, 1000L, "", false, "{}"))
        val loaded = dao.getScanById(id).first()
        assertNull(loaded)
    }
}
