package com.globant.bwreader.internal

const val PERMISSIONS_REQUEST_ACCESS_COARSE_LOCATION = 1
const val REQUEST_BLUETOOTH_ENABLE = 5
const val DEVICE_NAME_FILTER = "MindWave"
const val DEVICE_NAME_FILTER_ENABLED = true
const val EMPTY_STRING = ""

const val DATABASE_NAME = "brain_wave"
const val SESSION_TABLE = "sessions"
const val WAVE_TABLE = "waves"
const val SELECT_ALL_FROM_WISH_WAVES = "SELECT * FROM $WAVE_TABLE WHERE sync = :sync"
const val DELETE_SYNC_FROM_WISH_WAVES = "DELETE FROM $WAVE_TABLE WHERE sync = :sync"

const val SELECT_CURRENT_SESSION = "SELECT * FROM $SESSION_TABLE LIMIT 1"
const val DELETE_ALL_SESSIONS = "DELETE FROM $SESSION_TABLE"