package com.bilatchuk.auctionhouse.data.network

data class ApiConfig(val baseUrl: String) {
    companion object {
        /** Бекенд на Azure VM (HTTPS, API Gateway). Працює, лише коли VM увімкнена: `deploy/azure/vm.sh start` у репо AuctionHouse. */
        const val AZURE_BASE_URL = "https://auctionhouse-d79ca7.swedencentral.cloudapp.azure.com/"

        /** Локальний бекенд (Aspire AppHost на ноутбуці); на Android-пристрої — разом з `adb reverse tcp:5000 tcp:5000`. */
        const val LOCAL_BASE_URL = "http://localhost:5000/"

        val Default = ApiConfig(baseUrl = AZURE_BASE_URL)
    }
}
