package com.example.mobile_dev_project.ui.screens

fun isNameValid(name:String): Boolean{
    //Only verifies that it's not blank for now
    return name.trim().isNotBlank()
}