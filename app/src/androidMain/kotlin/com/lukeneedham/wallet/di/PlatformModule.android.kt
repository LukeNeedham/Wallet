package com.lukeneedham.wallet.di

import org.koin.core.module.Module

actual fun platformModule(): Module = AndroidModule.bindings
