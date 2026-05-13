package com.example.acips.core.constants

object AppRoutes {
    const val SPLASH         = "splash"
    const val ONBOARDING     = "onboarding"
    const val LOGIN          = "login"
    const val HOME           = "home"
    const val DIAGNOSIS      = "diagnosis"
    const val RESULTS        = "results"
    const val PROGRAM_DETAIL = "program_detail/{programId}"
    const val SCANNER        = "scanner"
    const val VALIDATION     = "validation"
    const val CHECKLIST      = "checklist/{programId}"
    const val PREPARE_VISIT  = "prepare_visit/{programId}"
    const val CHATBOT        = "chatbot"
    const val TRAMITE        = "tramite/{tramiteId}"
    const val TRAMITES       = "tramites"
    const val WALLET         = "wallet"
    const val MAP            = "map"
    const val PROFILE        = "profile"

    fun programDetail(programId: String) = "program_detail/$programId"
    fun checklist(programId: String)     = "checklist/$programId"
    fun prepareVisit(programId: String)  = "prepare_visit/$programId"
    fun tramite(tramiteId: String)       = "tramite/$tramiteId"
}
