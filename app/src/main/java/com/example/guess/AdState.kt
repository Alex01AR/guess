package com.example.guess

import com.google.android.gms.common.util.VisibleForTesting

/** A simple object to hold app-wide ad state. */
object AdState {
    var isShowingFullScreenAd = false

    @VisibleForTesting
    var lastFullScreenAdDismissTime: Long = 0
}
