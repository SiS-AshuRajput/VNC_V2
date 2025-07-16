package com.sisindia.ai.android.features.uar.dialog


/**
 * Created by Ashu Rajput on 4/4/2020.
 */
interface DialogListener {
    fun onCrossButtonClick()
    fun onViewAllPOAClick()
    fun onYesButtonClicked()
    fun onNoButtonClicked()
    fun onHindiButtonClicked() {}
    fun onEnglishButtonClicked() {}
}