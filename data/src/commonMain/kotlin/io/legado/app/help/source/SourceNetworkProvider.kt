package io.legado.app.help.source

import kotlin.concurrent.Volatile

object SourceNetworkProviders {
    @Volatile var impl: SourceNetworkProvider? = null
}

interface SourceNetworkProvider {
    fun getCookie(tag: String): String
    fun replaceCookie(tag: String, cookie: String)
    fun removeCookie(tag: String)
    /** 返回用于 JS 绑定的底层对象（保留原 @JsApi 分派表） */
    fun asBinding(): Any = this

    /**
     * JS 里 `cookie.setCookie(tag, cookie)` 的落点。
     *
     * Android 端 cookie 绑定返回的是 @JsApi 的 CookieStore 单例 (Java 反射可见全部公开方法:
     * setCookie/getKey/clear/cookieToMap/mapToCookie), 这里给同一接口补上默认实现委托
     * CookieStoreProviders, 让 desktop/原生手写桥接也有同名方法面。
     */
    fun setCookie(tag: String, cookie: String) {
        io.legado.app.help.http.CookieStoreProviders.get()?.setCookie(tag, cookie)
    }

    /** JS 里 `cookie.getKey(tag, key)` 的落点 (对应 CookieStore.getKey)。 */
    fun getKey(tag: String, key: String): String =
        io.legado.app.help.http.CookieStoreProviders.get()?.getKey(tag, key) ?: ""

    /** JS 里 `cookie.clear()` 的落点 (对应 CookieStore.clear)。 */
    fun clear() {
        io.legado.app.help.http.CookieStoreProviders.get()?.clear()
    }

    /**
     * JS 里 `cookie.removeCookie(tag, key)` (CookieManager 语义, 仅删某 key) 的落点。
     * 覆盖 Android CookieStore 的同名重载。
     */
    fun removeCookie(tag: String, key: String) {
        io.legado.app.help.http.CookieStoreProviders.get()?.removeCookie(tag, key)
    }
}
