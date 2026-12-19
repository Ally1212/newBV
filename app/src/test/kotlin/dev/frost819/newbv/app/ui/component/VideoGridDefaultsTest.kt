package dev.frost819.newbv.app.ui.component

import com.google.common.truth.Truth.assertThat
import org.junit.jupiter.api.Test

class VideoGridDefaultsTest {
    @Test
    fun `video grids use three columns`() {
        assertThat(VIDEO_GRID_COLUMNS).isEqualTo(3)
    }
}
