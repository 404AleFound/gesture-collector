@file:OptIn(ExperimentalForeignApi::class, BetaInteropApi::class)

package dev.gc

import kotlinx.cinterop.BetaInteropApi
import kotlinx.cinterop.ExperimentalForeignApi
import platform.Foundation.NSData
import platform.Foundation.NSDate
import platform.Foundation.NSDateFormatter
import platform.Foundation.NSDocumentDirectory
import platform.Foundation.NSFileHandle
import platform.Foundation.NSFileManager
import platform.Foundation.NSSearchPathForDirectoriesInDomains
import platform.Foundation.NSString
import platform.Foundation.NSUserDomainMask
import platform.Foundation.NSUTF8StringEncoding
import platform.Foundation.create
import platform.Foundation.dataUsingEncoding
import platform.Foundation.closeFile
import platform.Foundation.fileHandleForWritingAtPath
import platform.Foundation.seekToEndOfFile
import platform.Foundation.truncateFileAtOffset
import platform.Foundation.writeData
import platform.darwin.dispatch_async
import platform.darwin.dispatch_queue_create

/**
 * 把 SCROLL 记录以 JSONL 追加到 Documents/gestures-YYYYMMDD-HHmmss.jsonl。
 * 文件名按 app 启动时间生成 (每次冷启动一个新文件)。
 * 写盘走串行 GCD 队列, 不阻塞主线程；顺序按 accept 顺序。
 */
class ScrollWriter {
    // K/N 里 dispatch_queue_create 的 attribute 期望 dispatch_queue_attr_t (null = SERIAL 默认)。
    private val queue = dispatch_queue_create("dev.gc.scroll-writer", null)

    val filePath: String = run {
        val docs = NSSearchPathForDirectoriesInDomains(
            NSDocumentDirectory,
            NSUserDomainMask,
            true,
        ).first() as String
        val fmt = NSDateFormatter().apply { dateFormat = "yyyyMMdd-HHmmss" }
        val stamp = fmt.stringFromDate(NSDate())
        val path = "$docs/gestures-$stamp.jsonl"
        NSFileManager.defaultManager.createFileAtPath(path, null as NSData?, null)
        path
    }

    private var count: Long = 0

    var onWrittenCountChanged: (Long) -> Unit = { }

    fun append(record: ScreenActionRecord, tag: HandTag, direction: Direction) {
        if (record.type != ScreenActionType.SCROLL) return
        val line = record.toJsonLine(tag, direction)
        dispatch_async(queue) {
            val fh = NSFileHandle.fileHandleForWritingAtPath(filePath) ?: return@dispatch_async
            fh.seekToEndOfFile()
            val data = (line as NSString).dataUsingEncoding(NSUTF8StringEncoding) ?: return@dispatch_async
            fh.writeData(data)
            fh.closeFile()
            count += 1
            onWrittenCountChanged(count)
        }
    }

    /** 清空当前 jsonl (保留文件本体), 计数归零. */
    fun clearCurrent() {
        dispatch_async(queue) {
            val fh = NSFileHandle.fileHandleForWritingAtPath(filePath) ?: return@dispatch_async
            fh.truncateFileAtOffset(0uL)
            fh.closeFile()
            count = 0
            onWrittenCountChanged(count)
        }
    }

    /** 删除 Documents/ 里所有 gestures-*.jsonl (包括当前的), 然后重建一个空的当前文件. */
    fun clearAll() {
        dispatch_async(queue) {
            val fm = NSFileManager.defaultManager
            val docs = filePath.substringBeforeLast('/')
            @Suppress("UNCHECKED_CAST")
            val entries = fm.contentsOfDirectoryAtPath(docs, null) as? List<String> ?: emptyList()
            for (name in entries) {
                if (name.startsWith("gestures-") && name.endsWith(".jsonl")) {
                    fm.removeItemAtPath("$docs/$name", null)
                }
            }
            fm.createFileAtPath(filePath, null as NSData?, null)
            count = 0
            onWrittenCountChanged(count)
        }
    }
}

private fun ScreenActionRecord.toJsonLine(tag: HandTag, direction: Direction): String {
    val pathJson = path.joinToString(prefix = "[", postfix = "]") { p ->
        "{\"t\":${p.timestamp},\"x\":${p.x},\"y\":${p.y}}"
    }
    return "{\"type\":\"${type.name}\"," +
        "\"tag\":\"${tag.name}\"," +
        "\"direction\":\"${direction.jsonValue}\"," +
        "\"start\":$startTimestamp," +
        "\"end\":$endTimestamp," +
        "\"count\":${path.size}," +
        "\"path\":$pathJson}\n"
}
