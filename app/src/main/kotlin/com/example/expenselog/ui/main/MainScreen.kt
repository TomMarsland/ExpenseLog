package com.example.expenselog.ui.main

import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import coil.compose.AsyncImage
import coil.request.CachePolicy
import coil.request.ImageRequest
import com.example.expenselog.R
import com.example.expenselog.data.*
import java.io.File

@Composable
fun MainScreen() {
    val context = LocalContext.current
    val prefs = context.getSharedPreferences("expenses", Context.MODE_PRIVATE)
    val receipts = remember { loadReceipts(prefs).toMutableStateList() }
    val draft = File(context.filesDir, "camera/new.jpg")
    val folder = File(context.filesDir, "receipts")

    var date by rememberSaveable { mutableStateOf("") }
    var amount by rememberSaveable { mutableStateOf("") }
    var message by rememberSaveable { mutableStateOf("") }

    val camera = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { kept ->
        if (kept && isPhoto(draft)) {
            date = photoDate(draft)
        } else {
            draft.delete()
            message = "No photo saved. You can try again."
        }
    }

    fun cancel() {
        draft.delete()
        amount = ""
        date = ""
        message = ""
    }

    fun save() {
        val pence = toPence(amount)
        if (pence == null) {
            message = "Enter a positive amount like 12.34."
            return
        }

        folder.mkdirs()
        val photo = File(folder, "receipt_${System.currentTimeMillis()}.jpg")
        if (photo.exists() || !draft.renameTo(photo)) {
            message = "Could not save. Check your storage and try again."
            return
        }

        receipts.add(0, Receipt(photo.name, date, pence))
        saveReceipts(prefs, receipts)
        amount = ""
        date = ""
        message = "Receipt saved."
    }

    val page = Modifier.safeDrawingPadding().widthIn(max = 540.dp)
        .fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)

    Column(page, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(stringResource(R.string.app_name), style = MaterialTheme.typography.headlineMedium)
        Text("Total to claim: ${pounds(total(receipts))}", style = MaterialTheme.typography.titleLarge)

        if (date.isEmpty()) {
            Button(onClick = {
                message = ""
                draft.parentFile?.mkdirs()
                draft.delete()
                try {
                    val uri = FileProvider.getUriForFile(context, "${context.packageName}.files", draft)
                    camera.launch(uri)
                } catch (_: Exception) {
                    message = "Check your camera app and its permissions."
                }
            }, modifier = Modifier.fillMaxWidth()) { Text("Take photo") }
        } else {
            BackHandler { cancel() }
            val preview = ImageRequest.Builder(context).data(draft)
                .memoryCachePolicy(CachePolicy.DISABLED).build()
            AsyncImage(preview, "New receipt", Modifier.fillMaxWidth().height(200.dp))
            Text("Taken $date")
            OutlinedTextField(
                value = amount,
                onValueChange = {
                    amount = it
                    message = ""
                },
                label = { Text("Amount to claim (£)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth()
            )
            if (message.isNotEmpty()) Text(message, color = MaterialTheme.colorScheme.error)
            Button(onClick = { save() }, modifier = Modifier.fillMaxWidth()) { Text("Save receipt") }
            TextButton(onClick = { cancel() }) { Text("Cancel") }
        }

        if (date.isEmpty() && message.isNotEmpty()) Text(message)
        if (receipts.isEmpty()) Text("No saved receipts yet.")
        for (receipt in receipts) {
            HorizontalDivider()
            Row(verticalAlignment = Alignment.CenterVertically) {
                AsyncImage(File(folder, receipt.photo), "Receipt photo", Modifier.size(80.dp))
                Column(Modifier.padding(start = 12.dp)) {
                    Text(pounds(receipt.pence), style = MaterialTheme.typography.titleMedium)
                    Text(receipt.date)
                }
            }
        }
    }
}
