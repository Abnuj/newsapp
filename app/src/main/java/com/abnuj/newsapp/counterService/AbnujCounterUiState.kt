package com.abnuj.newsapp.counterService

sealed class AbnujCounterUiState(){
    class counterValue(val value: Int) : AbnujCounterUiState()
}