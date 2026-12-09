package com.example.bluetoothtest

internal fun ByteArray.toHexKey(): String = joinToString("") { "%02x".format(it) }
