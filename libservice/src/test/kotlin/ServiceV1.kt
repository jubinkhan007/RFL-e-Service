package com.salauddin.csese.libvwp

import com.prgmis.libservice.models.Common
import com.prgmis.libservice.models.Data
import com.prgmis.libservice.utils.Constant.USER_LOGIN
import com.prgmis.libservice.utils.Constant.VERSION_NO
import com.prgmis.libservice.utils.ServiceClient
import com.prgmis.libservice.utils.ServiceClient2
import com.prgmis.libservice.utils.ServiceClient3
import junit.framework.TestCase.assertNotNull
import kotlinx.coroutines.runBlocking
import org.junit.Test


class ServiceV1 {
    private val api = ServiceClient.api
    private val api2 = ServiceClient2.api
    private val api3 = ServiceClient3.api


    @Test
    fun checkAppVersionTest() = runBlocking {
        val response =
            api.checkAppVersion("1.0.0")
        assertNotNull(response)
    }

    @Test
    fun pkuPendingTest() = runBlocking {
        val response =
            api.pickupPending("309972")
        assertNotNull(response)
    }

    @Test
    fun userAuthTest() = runBlocking {
        // setup data
        val param = mutableListOf(
            Data("UserId", "123456"),
            Data("Paswd", "123456")
        )
        val common = Common("123456", VERSION_NO, USER_LOGIN, "Y", param)
        /*val response =
            api2.login(common)
        assertNotNull(response)*/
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
            api.assigned("244680", false, 2)
        assertNotNull(response)
    }

    // TODO: WARRANTY API
    @Test
    fun warrantyCheckTest() = runBlocking {
        val response =
            api3.checkWarranty("")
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