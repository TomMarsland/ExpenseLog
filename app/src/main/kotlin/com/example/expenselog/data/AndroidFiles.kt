package com.example.expenselog.data

import android.content.SharedPreferences
import android.graphics.BitmapFactory
import androidx.core.content.edit
import androidx.exifinterface.media.ExifInterface
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

fun isPhoto(file: File): Boolean {
    val options = BitmapFactory.Options()
    options.inJustDecodeBounds = true
    BitmapFactory.decodeFile(file.path, options)
    return options.outWidth > 0
}

fun photoDate(file: File): String {
    val time = try {
        val exif = ExifInterface(file)
        val text = exif.getAttribute(ExifInterface.TAG_DATETIME_ORIGINAL).orEmpty()
        LocalDateTime.parse(text, DateTimeFormatter.ofPattern("yyyy:MM:dd HH:mm:ss", Locale.UK))
    } catch (_: Exception) {
        LocalDateTime.ofInstant(Instant.ofEpochMilli(file.lastModified()), ZoneId.systemDefault())
    }
    return time.format(DateTimeFormatter.ofPattern("d MMM yyyy, HH:mm:ss", Locale.UK))
}

fun saveReceipts(prefs: SharedPreferences, receipts: List<Receipt>) {
    val list = JSONArray()
    for (receipt in receipts) {
        val item = JSONObject()
        item.put("photo", receipt.photo)
        item.put("date", receipt.date)
        item.put("pence", receipt.pence)
        list.put(item)
    }
    prefs.edit { putString("receipts", list.toString()) }
}

fun loadReceipts(prefs: SharedPreferences): List<Receipt> {
    val list = JSONArray(prefs.getString("receipts", "[]"))
    val receipts = mutableListOf<Receipt>()
    for (i in 0 until list.length()) {
        val item = list.getJSONObject(i)
        receipts.add(Receipt(item.getString("photo"), item.getString("date"), item.getLong("pence")))
    }
    return receipts
}
