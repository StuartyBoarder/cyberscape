package com.sw.cyberscape.ext

import com.sw.cyberscape.model.LandscapeDataField

infix fun Double.validate(type: LandscapeDataField) {
    require(this >= type.min && this <= type.max) {
        type.fieldName + " must be between " + type.min + " and " + type.max + " but was " + this
    }
}

infix fun Int.validate(type: LandscapeDataField) {
    this.toDouble() validate type
}
