package com.rayxaus.geogallery.ui.fake

import com.rayxaus.geogallery.domain.common.service.Clock
import java.time.Instant

class FakeClock(var now: Instant) : Clock {
    override fun getCurrentTime(): Instant = now
}
