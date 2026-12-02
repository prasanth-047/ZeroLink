package org.zerolink.media

import android.content.ContentResolver
import android.provider.MediaStore
import org.zerolink.protocol.CatalogItem

/** Reads a bounded, newest-first snapshot of images for the user-triggered PC catalog sync. */
object PhotoCatalogReader {
    const val MAX_ITEMS = 25

    fun latest(contentResolver: ContentResolver): List<CatalogItem> {
        val projection = arrayOf(
            MediaStore.Images.Media._ID,
            MediaStore.Images.Media.DISPLAY_NAME,
            MediaStore.Images.Media.SIZE,
            MediaStore.Images.Media.DATE_MODIFIED,
            MediaStore.Images.Media.MIME_TYPE
        )
        val items = ArrayList<CatalogItem>(MAX_ITEMS)
        val cursor = contentResolver.query(
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
            projection,
            null,
            null,
            "${MediaStore.Images.Media.DATE_MODIFIED} DESC"
        )
        cursor?.use { rows ->
            val idColumn = rows.getColumnIndexOrThrow(MediaStore.Images.Media._ID)
            val nameColumn = rows.getColumnIndexOrThrow(MediaStore.Images.Media.DISPLAY_NAME)
            val sizeColumn = rows.getColumnIndexOrThrow(MediaStore.Images.Media.SIZE)
            val modifiedColumn = rows.getColumnIndexOrThrow(MediaStore.Images.Media.DATE_MODIFIED)
            val mimeColumn = rows.getColumnIndexOrThrow(MediaStore.Images.Media.MIME_TYPE)
            while (rows.moveToNext() && items.size < MAX_ITEMS) {
                val id = rows.getLong(idColumn).toString()
                val name = rows.getString(nameColumn) ?: "IMG_${id}.jpg"
                val size = rows.getLong(sizeColumn)
                val modifiedAt = rows.getLong(modifiedColumn) * 1000L
                val mimeType = rows.getString(mimeColumn) ?: "image/jpeg"
                items.add(CatalogItem(id, "Camera/$name", size, modifiedAt, mimeType, false))
            }
        }
        return items
    }
}
