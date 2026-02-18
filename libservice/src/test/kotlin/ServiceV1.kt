package com.salauddin.csese.libvwp

import com.prgmis.libservice.utils.Constant.PLUMBER_BASE_URL
import com.prgmis.libservice.utils.ServiceClient
import com.prgmis.libservice.utils.ServiceClientMain
import junit.framework.TestCase.assertNotNull
import kotlinx.coroutines.runBlocking
import org.junit.Test


class ServiceV1 {
    private val api = ServiceClient.api
    private val api2 = ServiceClientMain.create(PLUMBER_BASE_URL).api
    private val api3 = ServiceClientMain.create("https://www.jsonkeeper.com/b/").api

    @Test
    fun checkAppVersionTest() = runBlocking {
        val response =
            api2.checkAppVersion()
        assertNotNull(response)
    }

    @Test
    fun pkuPendingTest() = runBlocking {
        val response =
            api.pickupPending("309972", "8")
        assertNotNull(response)
    }

    @Test
    fun counterTest() = runBlocking {
        val response =
            api.counter("309972", "Pending", "8")
        assertNotNull(response)
    }

    @Test
    fun assignTest() = runBlocking {
        val response =
            api.assigned("244680", false, 2, "8", "3")
        assertNotNull(response)
    }

    // TODO: WARRANTY API
    @Test
    fun checkWarrantyTest() = runBlocking {
        val response =
            api3.checkWarranty("244680", "8")
        assertNotNull(response)
    }

    // TODO: BILL INFO
    @Test
    fun billInfoTest() = runBlocking {
        val response =
            api.billInfo("2072524", "7")
        assertNotNull(response)
    }
}