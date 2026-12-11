package org.bavc.kpm.core.data.locale

import java.util.Locale

actual fun getAppLanguageTag(): String = Locale.getDefault().toLanguageTag()
