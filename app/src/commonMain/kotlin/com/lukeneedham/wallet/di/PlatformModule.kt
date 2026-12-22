package com.lukeneedham.wallet.di

import org.koin.core.module.Module

/** The bindings that only the platform can make: the database, the files, the PDF renderer, the text recognition. */
expect fun platformModule(): Module
