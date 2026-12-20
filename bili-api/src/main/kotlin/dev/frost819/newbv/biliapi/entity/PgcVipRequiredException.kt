package dev.frost819.newbv.biliapi.entity

/** 上游明确限制该剧集仅大会员完整观看，且未返回可用试看片源。 */
class PgcVipRequiredException(
    cause: Throwable? = null,
) : RuntimeException("PGC VIP required", cause)

internal const val PGC_VIP_EPISODE_STATUS = 13

internal fun String.isPgcVipDenial(): Boolean = contains("大会员") && VIP_RESTRICTION_PHRASES.any(::contains)

private val VIP_RESTRICTION_PHRASES =
    listOf("开通大会员", "需要大会员", "大会员专享", "大会员专属", "仅限大会员", "大会员才能观看", "大会员权益不足")
