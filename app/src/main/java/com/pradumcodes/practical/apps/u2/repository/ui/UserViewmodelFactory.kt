package com.pradumcodes.practical.apps.u2.repository.ui

import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.pradumcodes.practical.apps.u2.repository.data.repository.UserRepositoryImpl

val userViewModelFactory = viewModelFactory {

    initializer {
        UserViewModel(
            repository = UserRepositoryImpl()
        )
    }
}