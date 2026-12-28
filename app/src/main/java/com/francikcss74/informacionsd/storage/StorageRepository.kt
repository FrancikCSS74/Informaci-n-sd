package com.francikcss74.informacionsd.storage

import android.content.Context
import android.os.Environment
import android.os.StatFs
import android.os.storage.StorageManager
import android.os.storage.StorageVolume

class StorageRepository(private val context: Context) {
    fun readVolumes(): List<StorageVolumeInfo> {
        val storageManager = context.getSystemService(StorageManager::class.java) ?: return emptyList()
        return storageManager.getStorageVolumes().mapNotNull { volume ->
            readVolume(volume)
        }
    }

    private fun readVolume(volume: StorageVolume): StorageVolumeInfo? {
        return try {
            val directory = volume.getDirectory() ?: return null
            val stat = StatFs(directory.absolutePath)
            val blockSize = stat.blockSizeLong
            val totalBytes = stat.blockCountLong * blockSize
            val freeBytes = stat.availableBlocksLong * blockSize
            val id = volume.getUuid() ?: if (volume.isPrimary()) "primary" else directory.absolutePath
            val description = volume.getDescription(context)?.takeIf { it.isNotBlank() }
            val name = when {
                volume.isPrimary() -> "Memoria interna"
                volume.isRemovable() -> description ?: "Tarjeta SD"
                else -> description ?: "Almacenamiento externo"
            }
            val kindLabel = when {
                volume.isPrimary() -> "Interno"
                volume.isRemovable() -> "Tarjeta SD"
                else -> "Externo"
            }

            StorageVolumeInfo(
                id = id,
                name = name,
                kindLabel = kindLabel,
                stateLabel = stateLabel(volume.getState()),
                path = directory.absolutePath,
                totalBytes = totalBytes,
                freeBytes = freeBytes,
                isRemovable = volume.isRemovable()
            )
        } catch (_: Exception) {
            null
        }
    }

    private fun stateLabel(state: String): String {
        return when (state) {
            Environment.MEDIA_MOUNTED -> "Montado"
            Environment.MEDIA_MOUNTED_READ_ONLY -> "Solo lectura"
            Environment.MEDIA_REMOVED -> "Extraída"
            Environment.MEDIA_UNMOUNTED -> "Sin montar"
            Environment.MEDIA_CHECKING -> "Comprobando"
            Environment.MEDIA_NOFS -> "Sin sistema de archivos"
            Environment.MEDIA_BAD_REMOVAL -> "Extracción incorrecta"
            Environment.MEDIA_UNMOUNTABLE -> "No montable"
            Environment.MEDIA_EJECTING -> "Expulsando"
            Environment.MEDIA_SHARED -> "Compartido"
            else -> state
        }
    }
}
