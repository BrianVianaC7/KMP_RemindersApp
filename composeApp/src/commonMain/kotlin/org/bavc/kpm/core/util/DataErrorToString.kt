package org.bavc.kpm.core.util

import org.bavc.kpm.resources.Res
import org.bavc.kpm.resources.error_disk_full
import org.bavc.kpm.resources.error_insufficient_balance
import org.bavc.kpm.resources.error_no_internet
import org.bavc.kpm.resources.error_request_timeout
import org.bavc.kpm.resources.error_serialization
import org.bavc.kpm.resources.error_too_many_requests
import org.bavc.kpm.resources.error_unknown
import org.bavc.kpm.core.domain.error.DataError
import org.jetbrains.compose.resources.StringResource

fun DataError.toUiText(): StringResource {
    val stringRes = when (this) {
        DataError.Local.DISK_FULL -> Res.string.error_disk_full
        DataError.Local.UNKNOWN -> Res.string.error_unknown
        DataError.Remote.REQUEST_TIMEOUT -> Res.string.error_request_timeout
        DataError.Remote.TOO_MANY_REQUESTS -> Res.string.error_too_many_requests
        DataError.Remote.NO_INTERNET -> Res.string.error_no_internet
        DataError.Remote.SERVER -> Res.string.error_unknown
        DataError.Remote.SERIALIZATION -> Res.string.error_serialization
        DataError.Remote.UNKNOWN -> Res.string.error_unknown
        DataError.Local.INSUFFICIENT_FUNDS -> Res.string.error_insufficient_balance
    }
    return stringRes
}