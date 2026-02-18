package com.prgmis.libservice.models

data class ApiState<out T>(val status: Status, val data: T?, val message: String?) {
    companion object {
        fun <T> success(data: T?): ApiState<T> {
            return ApiState(Status.SUCCESS, data, null)
        }

        fun <T> error(msg: String, data: T?): ApiState<T> {
            return ApiState(Status.ERROR, data, msg)
        }

        fun <T> loading(data: T?): ApiState<T> {
            return ApiState(Status.LOADING, data, null)
        }

        fun <T> empty(data: T?): ApiState<T> {
            return ApiState(Status.EMPTY, data, null)
        }
    }

    enum class Status {
        SUCCESS,
        ERROR,
        LOADING,
        EMPTY
    }
}

