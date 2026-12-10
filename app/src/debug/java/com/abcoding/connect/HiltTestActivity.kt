package com.abcoding.connect

import androidx.activity.ComponentActivity
import dagger.hilt.android.AndroidEntryPoint

/**
 * An empty Hilt activity for UI tests to fill with `setContent`. MainActivity can't serve:
 * it sets its own content, and the Compose test rule won't replace it. Debug builds only.
 */
@AndroidEntryPoint
class HiltTestActivity : ComponentActivity()
