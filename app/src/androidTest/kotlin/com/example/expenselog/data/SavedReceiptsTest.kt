package com.example.expenselog.data

import android.content.Context
import android.graphics.Bitmap
import androidx.exifinterface.media.ExifInterface
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.File

class SavedReceiptsTest {
    @Test fun twoReceiptsCanBeSavedAndReadBack() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = context.getSharedPreferences("test_data", Context.MODE_PRIVATE)
        val train = Receipt("one.jpg", "1 Jun 2026, 09:00:00", 1234)
        val lunch = Receipt("two.jpg", "1 Jun 2026, 12:30:00", 766)

        saveReceipts(prefs, listOf(train, lunch))
        val loaded = loadReceipts(prefs)
        assertEquals(listOf(train, lunch), loaded)
        assertEquals(2000L, total(loaded))

        saveReceipts(prefs, emptyList())
        assertEquals(0L, total(loadReceipts(prefs)))
    }

    @Test fun cameraTimeIsUsedInsteadOfTheTimeOfSaving() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val photo = File(context.cacheDir, "sample.jpg")
        val sample = Bitmap.createBitmap(40, 60, Bitmap.Config.ARGB_8888)
        photo.outputStream().use { sample.compress(Bitmap.CompressFormat.JPEG, 95, it) }
        val exif = ExifInterface(photo)
        exif.setAttribute(ExifInterface.TAG_DATETIME_ORIGINAL, "2026:06:01 09:05:12")
        exif.saveAttributes()

        assertEquals("1 Jun 2026, 09:05:12", photoDate(photo))
        photo.delete()
    }

    @Test fun aBrokenPhotoIsRejected() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val file = File(context.cacheDir, "broken.jpg")
        file.writeText("This is not a picture")
        assertEquals(false, isPhoto(file))
        file.delete()
    }
}
