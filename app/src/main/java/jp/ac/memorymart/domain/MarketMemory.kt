package jp.ac.memorymart.domain

import jp.ac.memorymart.data.model.MarketPost
import jp.ac.memorymart.data.model.Memory

fun MarketPost.toMemory(): Memory = memory.copy(recorderProfile = seller.displayName)
