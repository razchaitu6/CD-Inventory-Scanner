package com.chaitu.cdinventory

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.chaitu.cdinventory.data.AppDatabase
import com.chaitu.cdinventory.data.CdRecord
import com.chaitu.cdinventory.export.ExcelExporter
import com.chaitu.cdinventory.ocr.OcrReader
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) { super.onCreate(savedInstanceState); setContent { MaterialTheme { InventoryScreen() } } }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun InventoryScreen() {
    val context = LocalContext.current
    val dao = remember { AppDatabase.get(context).cdDao() }
    val records by dao.observeAll().collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()
    val ocr = remember { OcrReader() }
    DisposableEffect(Unit) { onDispose { ocr.close() } }
    var title by remember { mutableStateOf("") }
    var details by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("") }
    var remarks by remember { mutableStateOf("") }
    var sourceText by remember { mutableStateOf("") }
    var query by remember { mutableStateOf("") }
    var status by remember { mutableStateOf("Ready. Scan a CD cover, disc label or notes.") }
    var busy by remember { mutableStateOf(false) }

    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) scope.launch {
            busy = true; status = "Recognising text..."
            try {
                val text = ocr.read(context, uri)
                sourceText = (sourceText + "\n" + text).trim()
                if (title.isBlank()) title = text.lineSequence().map { it.trim() }.firstOrNull { it.isNotBlank() }.orEmpty()
                if (details.isBlank()) details = text
                status = "OCR finished. Check and correct the fields before saving."
            } catch (e: Exception) { status = "OCR error: ${e.localizedMessage}" }
            finally { busy = false }
        }
    }
    val exportPicker = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")) { uri ->
        if (uri != null) scope.launch { try { ExcelExporter.write(context, uri, dao.allOnce()); status = "Excel export complete." } catch (e: Exception) { status = "Export failed: ${e.localizedMessage}" } }
    }

    Scaffold(topBar = { TopAppBar(title = { Text("CD Inventory Scanner") }) }) { padding ->
        LazyColumn(Modifier.fillMaxSize().padding(padding).padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            item { Text("On-device OCR. Scan images one by one; combine cover, disc and notes text in one record.") }
            item { Button(onClick = { imagePicker.launch("image/*") }, enabled = !busy, modifier = Modifier.fillMaxWidth()) { Text("Capture / Select CD Image") } }
            item { OutlinedTextField(title, { title = it }, label = { Text("CD Title") }, modifier = Modifier.fillMaxWidth()) }
            item { OutlinedTextField(details, { details = it }, label = { Text("Content details / handwritten notes") }, modifier = Modifier.fillMaxWidth(), minLines = 3) }
            item { OutlinedTextField(category, { category = it }, label = { Text("Category (optional)") }, modifier = Modifier.fillMaxWidth()) }
            item { OutlinedTextField(remarks, { remarks = it }, label = { Text("Remarks (optional)") }, modifier = Modifier.fillMaxWidth()) }
            item { Button(enabled = title.isNotBlank() && !busy, onClick = { scope.launch {
                val number = "CD%03d".format(dao.count() + 1)
                dao.insert(CdRecord(cdNumber = number, title = title.trim(), contentDetails = details.trim(), category = category.trim(), remarks = remarks.trim(), sourceText = sourceText))
                title = ""; details = ""; category = ""; remarks = ""; sourceText = ""; status = "Saved $number"
            } }, modifier = Modifier.fillMaxWidth()) { Text("Save CD Record") } }
            item { Text(status, style = MaterialTheme.typography.bodySmall) }
            item { HorizontalDivider() }
            item { Text("Inventory · ${records.size} CDs", style = MaterialTheme.typography.titleLarge) }
            item { OutlinedTextField(query, { query = it }, label = { Text("Search title, content or CD number") }, modifier = Modifier.fillMaxWidth()) }
            item { OutlinedButton(onClick = { exportPicker.launch("CD_Inventory.xlsx") }, modifier = Modifier.fillMaxWidth()) { Text("Export Excel (.xlsx)") } }
            items(records.filter { query.isBlank() || it.title.contains(query, true) || it.contentDetails.contains(query, true) || it.cdNumber.contains(query, true) }) { record ->
                Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(12.dp)) { Text("${record.cdNumber} · ${record.title}", style = MaterialTheme.typography.titleMedium); if (record.contentDetails.isNotBlank()) Text(record.contentDetails); if (record.category.isNotBlank()) Text("Category: ${record.category}", style = MaterialTheme.typography.bodySmall) } }
            }
        }
    }
}
