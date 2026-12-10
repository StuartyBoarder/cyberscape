package com.sw.cyberscape.ext

import kotlin.random.Random

fun Random.seed() = nextLong(0L, 1_000_000_000L)
