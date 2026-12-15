package com.eternity.fisherria.physicsObjects.entities.humans

import com.eternity.fisherria.physicsObjects.entities.Entity

abstract class Human: Entity() {
    protected var luck: Double = 0.0
    protected var mastery: Double = 0.0
}
