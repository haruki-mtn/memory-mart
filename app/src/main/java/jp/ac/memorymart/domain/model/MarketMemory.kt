package jp.ac.memorymart.domain.model


fun MarketPost.toMemory(): Memory = memory.copy(recorderProfile = seller.displayName)
