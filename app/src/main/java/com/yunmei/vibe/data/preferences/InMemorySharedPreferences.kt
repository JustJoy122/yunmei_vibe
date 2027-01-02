package com.yunmei.vibe.data.preferences

import android.content.SharedPreferences
import android.os.Handler
import android.os.Looper
import java.util.concurrent.CopyOnWriteArraySet

/**
 * 进程内存版 [SharedPreferences]，**仅演示模式**使用。
 *
 * 不落盘、不创建任何文件：演示构建里的主题/偏好读写全部落在这里，进程结束即消失，
 * 不会污染同一台设备上真实版本（普通 debug / release）的 `settings` 文件。
 *
 * 行为尽量与 Android 自带实现一致：
 *  - 读写在同一个锁内，[getAll] / [getStringSet] 返回副本，外部修改不影响内部状态；
 *  - `putXxx(key, null)` 等价于 `remove(key)`；
 *  - [Editor.apply] / [Editor.commit] 立即生效（内存操作没有异步落盘）；
 *  - 变更回调按主线程派发，`clear()` 以 `key == null` 通知监听者。
 */
internal class InMemorySharedPreferences : SharedPreferences {

    private val lock = Any()
    private val values = HashMap<String, Any>()
    private val listeners = CopyOnWriteArraySet<SharedPreferences.OnSharedPreferenceChangeListener>()
    private val mainHandler: Handler by lazy { Handler(Looper.getMainLooper()) }

    override fun getAll(): MutableMap<String, *> = synchronized(lock) { HashMap(values) }

    override fun getString(key: String?, defValue: String?): String? =
        synchronized(lock) { values[key] as? String } ?: defValue

    override fun getStringSet(key: String?, defValues: MutableSet<String>?): MutableSet<String>? =
        synchronized(lock) {
            (values[key] as? Set<*>)?.filterIsInstance<String>()?.toMutableSet()
        } ?: defValues

    override fun getInt(key: String?, defValue: Int): Int =
        synchronized(lock) { values[key] as? Int } ?: defValue

    override fun getLong(key: String?, defValue: Long): Long =
        synchronized(lock) { values[key] as? Long } ?: defValue

    override fun getFloat(key: String?, defValue: Float): Float =
        synchronized(lock) { values[key] as? Float } ?: defValue

    override fun getBoolean(key: String?, defValue: Boolean): Boolean =
        synchronized(lock) { values[key] as? Boolean } ?: defValue

    override fun contains(key: String?): Boolean = synchronized(lock) { values.containsKey(key) }

    override fun edit(): SharedPreferences.Editor = Editor()

    override fun registerOnSharedPreferenceChangeListener(
        listener: SharedPreferences.OnSharedPreferenceChangeListener?,
    ) {
        if (listener != null) listeners.add(listener)
    }

    override fun unregisterOnSharedPreferenceChangeListener(
        listener: SharedPreferences.OnSharedPreferenceChangeListener?,
    ) {
        if (listener != null) listeners.remove(listener)
    }

    private inner class Editor : SharedPreferences.Editor {
        private val modified = LinkedHashMap<String, Any?>()
        private var clear = false

        override fun putString(key: String?, value: String?): SharedPreferences.Editor = put(key, value)

        override fun putStringSet(
            key: String?,
            values: MutableSet<String>?,
        ): SharedPreferences.Editor = put(key, values?.let { HashSet(it) })

        override fun putInt(key: String?, value: Int): SharedPreferences.Editor = put(key, value)

        override fun putLong(key: String?, value: Long): SharedPreferences.Editor = put(key, value)

        override fun putFloat(key: String?, value: Float): SharedPreferences.Editor = put(key, value)

        override fun putBoolean(key: String?, value: Boolean): SharedPreferences.Editor = put(key, value)

        override fun remove(key: String?): SharedPreferences.Editor = put(key, REMOVED)

        override fun clear(): SharedPreferences.Editor {
            clear = true
            return this
        }

        override fun commit(): Boolean {
            applyChanges()
            return true
        }

        override fun apply() {
            applyChanges()
        }

        private fun put(key: String?, value: Any?): SharedPreferences.Editor {
            if (key != null) modified[key] = value ?: REMOVED
            return this
        }

        private fun applyChanges() {
            val snapshot = listeners.toList()
            val changedKeys = LinkedHashSet<String>()
            var cleared = false
            synchronized(lock) {
                if (clear && values.isNotEmpty()) {
                    values.clear()
                    cleared = true
                }
                for ((key, value) in modified) {
                    if (value === REMOVED) {
                        if (values.remove(key) != null) changedKeys.add(key)
                    } else if (value != null) {
                        val old = values.put(key, value)
                        if (old != value) changedKeys.add(key)
                    }
                }
            }
            if (snapshot.isEmpty() || (!cleared && changedKeys.isEmpty())) return
            val dispatch = Runnable {
                if (cleared) {
                    snapshot.forEach {
                        it.onSharedPreferenceChanged(this@InMemorySharedPreferences, null)
                    }
                }
                for (key in changedKeys) {
                    snapshot.forEach {
                        it.onSharedPreferenceChanged(this@InMemorySharedPreferences, key)
                    }
                }
            }
            if (Looper.myLooper() == Looper.getMainLooper()) {
                dispatch.run()
            } else {
                mainHandler.post(dispatch)
            }
        }
    }

    private companion object {
        /** 删除标记：与“值为 null 视为删除”的 SharedPreferences 语义保持一致。 */
        val REMOVED = Any()
    }
}
