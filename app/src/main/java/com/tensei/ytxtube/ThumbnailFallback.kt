package com.tensei.ytxtube

import coil.intercept.Interceptor
import coil.request.ErrorResult
import coil.request.ImageResult
import coil.request.SuccessResult

/**
 * YouTube does not generate every thumbnail size for every video: maxresdefault.jpg and hq720.jpg
 * return 404 for many uploads (older videos, music art tracks, new uploads), which showed up as an
 * empty box even though the video itself played fine. When an i.ytimg.com thumbnail fails, this
 * walks down to the next size that does exist, and retries once on a transient network error.
 */
class ThumbnailFallback : Interceptor {
    override suspend fun intercept(chain: Interceptor.Chain): ImageResult {
        val first = chain.proceed(chain.request)
        if (first !is ErrorResult) return first
        val url = chain.request.data as? String ?: return first
        if (!url.contains("ytimg.com/vi/") && !url.contains("ytimg.com/vi_webp/")) return first

        val name = Regex("/([a-z0-9]+)\\.(jpg|webp)").find(url.substringBefore('?'))?.groupValues?.getOrNull(1) ?: return first
        val ladder = when (name) {
            "maxresdefault" -> listOf("sddefault", "hq720", "hqdefault", "mqdefault")
            "hq720" -> listOf("hqdefault", "sddefault", "mqdefault")
            "sddefault" -> listOf("hqdefault", "mqdefault")
            "hqdefault" -> listOf("mqdefault", "default")
            else -> listOf("hqdefault", "mqdefault")
        }
        // Same URL once more first: a plain timeout is not a missing size.
        val statusIs404 = (first.throwable as? coil.network.HttpException)?.response?.code == 404
        if (!statusIs404) {
            val again = chain.proceed(chain.request)
            if (again is SuccessResult) return again
        }
        for (alt in ladder) {
            val next = url.replace("/$name.", "/$alt.")
            if (next == url) continue
            val res = chain.proceed(chain.request.newBuilder().data(next).build())
            if (res is SuccessResult) return res
        }
        return first
    }
}
