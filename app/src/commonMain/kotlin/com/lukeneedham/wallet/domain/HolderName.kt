package com.lukeneedham.wallet.domain

/** The name of a person that a ticket is for, and where it is written on the page. */
data class HolderName(
    val name: String,
    val box: PageBox,
)
