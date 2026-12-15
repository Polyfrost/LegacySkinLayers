package org.polyfrost.skinlayers.config

import java.util.function.Predicate

class RangeValidator<T>(val min: T, val max: T, val step: T) : Predicate<T> where T : Number, T : Comparable<T> {
    override fun test(value: T) = value in min..max
}
