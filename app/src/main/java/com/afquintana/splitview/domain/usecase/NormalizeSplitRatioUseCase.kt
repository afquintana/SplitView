package com.afquintana.splitview.domain.usecase

import javax.inject.Inject

class NormalizeSplitRatioUseCase @Inject constructor() {
    operator fun invoke(ratio: Float): Float = ratio.coerceIn(MinRatio, MaxRatio)

    private companion object {
        const val MinRatio = 0.25f
        const val MaxRatio = 0.75f
    }
}
