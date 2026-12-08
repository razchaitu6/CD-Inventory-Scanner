package com.chaitu.cdinventory.export

import android.content.Context
import android.net.Uri
import com.chaitu.cdinventory.data.CdRecord
import org.apache.poi.xssf.usermodel.XSSFWorkbook

object ExcelExporter {
    fun write(context: Context, uri: Uri, records: List<CdRecord>) {
        XSSFWorkbook().use { workbook ->
            val sheet = workbook.createSheet("CD Inventory")
            val headers = listOf("CD No.", "CD Title", "Content Details", "Category", "Remarks", "Created")
            val header = sheet.createRow(0)
            headers.forEachIndexed { i, value -> header.createCell(i).setCellValue(value) }
            records.forEachIndexed { index, record ->
                val row = sheet.createRow(index + 1)
                val values = listOf(record.cdNumber, record.title, record.contentDetails, record.category, record.remarks, record.createdAt.toString())
                values.forEachIndexed { i, value -> row.createCell(i).setCellValue(value) }
            }
            headers.indices.forEach { sheet.setColumnWidth(it, 7000) }
            context.contentResolver.openOutputStream(uri)?.use { workbook.write(it) } ?: error("Cannot open export destination")
        }
    }
}
