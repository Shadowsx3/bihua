@file:OptIn(kotlinx.cinterop.ExperimentalForeignApi::class)

package com.bassmd.bihua.backup

import kotlinx.cinterop.addressOf
import kotlinx.cinterop.alloc
import kotlinx.cinterop.convert
import kotlinx.cinterop.memScoped
import kotlinx.cinterop.ptr
import kotlinx.cinterop.reinterpret
import kotlinx.cinterop.sizeOf
import kotlinx.cinterop.usePinned
import platform.posix.memset
import platform.zlib.Z_FINISH
import platform.zlib.Z_OK
import platform.zlib.Z_STREAM_END
import platform.zlib.inflate
import platform.zlib.inflateEnd
import platform.zlib.inflateInit2
import platform.zlib.z_stream

/**
 * Reads the ZIP container Android uses for its backup. Only stored and raw
 * DEFLATE entries are accepted, which is exactly what Android's exporter writes.
 */
object IosZipArchive {

    private const val MAX_ENTRY_BYTES = 64 * 1024 * 1024
    private const val MAX_TOTAL_BYTES = 128 * 1024 * 1024

    fun isZip(bytes: ByteArray): Boolean =
        bytes.size >= 4 &&
            bytes[0] == 'P'.code.toByte() &&
            bytes[1] == 'K'.code.toByte() &&
            bytes[2] == 3.toByte() &&
            bytes[3] == 4.toByte()

    fun decode(bytes: ByteArray): Map<String, ByteArray> {
        if (!isZip(bytes)) throw BackupException(BackupCodec.NOT_A_BACKUP)
        val eocd = findEocd(bytes)
        val count = le16(bytes, eocd + 10)
        val directoryOffset = le32(bytes, eocd + 16)
        if (count < 0 || count > 4096 || directoryOffset >= bytes.size) {
            throw BackupException(DAMAGED)
        }
        val entries = linkedMapOf<String, ByteArray>()
        var at = directoryOffset.toInt()
        var total = 0
        repeat(count) {
            if (at + 46 > bytes.size || le32(bytes, at) != 0x02014b50L) {
                throw BackupException(DAMAGED)
            }
            val flags = le16(bytes, at + 8)
            val method = le16(bytes, at + 10)
            val compressed = le32(bytes, at + 20)
            val uncompressed = le32(bytes, at + 24)
            val nameLength = le16(bytes, at + 28)
            val extraLength = le16(bytes, at + 30)
            val commentLength = le16(bytes, at + 32)
            val localOffset = le32(bytes, at + 42)
            if (at + 46 + nameLength + extraLength + commentLength > bytes.size) {
                throw BackupException(DAMAGED)
            }
            val name = bytes.copyOfRange(at + 46, at + 46 + nameLength).decodeToString()
            at += 46 + nameLength + extraLength + commentLength
            if (name.endsWith("/")) return@repeat
            if (flags and 0x1 != 0) throw BackupException(DAMAGED)
            if (uncompressed < 0 || uncompressed > MAX_ENTRY_BYTES) {
                throw BackupException("This backup is too large to import.")
            }
            val local = localOffset.toInt()
            if (local + 30 > bytes.size || le32(bytes, local) != 0x04034b50L) {
                throw BackupException(DAMAGED)
            }
            val localName = le16(bytes, local + 26)
            val localExtra = le16(bytes, local + 28)
            val dataOffset = local + 30 + localName + localExtra
            if (dataOffset + compressed > bytes.size) throw BackupException(DAMAGED)
            val data = bytes.copyOfRange(dataOffset, dataOffset + compressed.toInt())
            val content = when (method) {
                0 -> data
                8 -> inflateRaw(data, uncompressed.toInt())
                else -> throw BackupException("This backup uses an unsupported ZIP compression.")
            }
            total += content.size
            if (total > MAX_TOTAL_BYTES) throw BackupException("This backup is too large to import.")
            entries[name.removePrefix("./")] = content
        }
        return entries
    }

    /** Inflates a raw DEFLATE stream (ZIP method 8, no zlib wrapper). */
    private fun inflateRaw(data: ByteArray, size: Int): ByteArray {
        if (size == 0) return ByteArray(0)
        if (size < 0 || size > MAX_ENTRY_BYTES) {
            throw BackupException("This backup is too large to import.")
        }
        val out = ByteArray(size)
        val result = memScoped {
            val stream = alloc<z_stream>()
            memset(stream.ptr, 0, sizeOf<z_stream>().convert())
            data.usePinned { input ->
                out.usePinned { target ->
                    stream.next_in = input.addressOf(0).reinterpret()
                    stream.avail_in = data.size.convert()
                    stream.next_out = target.addressOf(0).reinterpret()
                    stream.avail_out = size.convert()
                    if (inflateInit2(stream.ptr, -15) != Z_OK) {
                        throw BackupException(DAMAGED)
                    }
                    val status = try {
                        inflate(stream.ptr, Z_FINISH)
                    } finally {
                        inflateEnd(stream.ptr)
                    }
                    if (status != Z_STREAM_END && status != Z_OK) {
                        throw BackupException(DAMAGED)
                    }
                    stream.avail_out.toInt()
                }
            }
        }
        if (result != 0) throw BackupException(DAMAGED)
        return out
    }

    private fun findEocd(bytes: ByteArray): Int {
        val earliest = (bytes.size - 65_557).coerceAtLeast(0)
        var at = bytes.size - 22
        while (at >= earliest) {
            if (le32(bytes, at) == 0x06054b50L) return at
            at--
        }
        throw BackupException(DAMAGED)
    }

    private fun le16(bytes: ByteArray, at: Int): Int {
        if (at < 0 || at + 2 > bytes.size) throw BackupException(DAMAGED)
        return (bytes[at].toInt() and 0xff) or ((bytes[at + 1].toInt() and 0xff) shl 8)
    }

    private fun le32(bytes: ByteArray, at: Int): Long {
        if (at < 0 || at + 4 > bytes.size) throw BackupException(DAMAGED)
        return (bytes[at].toLong() and 0xff) or
            ((bytes[at + 1].toLong() and 0xff) shl 8) or
            ((bytes[at + 2].toLong() and 0xff) shl 16) or
            ((bytes[at + 3].toLong() and 0xff) shl 24)
    }

    const val DAMAGED = "This backup file is damaged."
}
