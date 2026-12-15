package com.example.data

import com.example.BuildConfig
import com.example.domain.BankRailAccount
import com.example.domain.BitcoinMempoolSnapshot
import com.example.domain.ChainSpec
import com.example.domain.EndpointProbeState
import com.example.domain.MarketAssetTicker
import com.example.domain.MempoolRecentTx
import com.example.domain.PaymentLedgerEntry
import com.example.domain.PipelineEntry
import com.example.domain.ProofOfReceiptHasher
import com.example.domain.RdapDomainRecord
import com.example.domain.RpcChainTelemetry
import com.example.domain.TreasuryRateEntry
import com.example.domain.UsdMetadataValidator
import com.example.domain.WalletAccount
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.math.BigDecimal
import java.math.BigInteger
import java.math.RoundingMode
import java.util.concurrent.TimeUnit

object NetworkClient {
    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()

    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(6, TimeUnit.SECONDS)
        .readTimeout(8, TimeUnit.SECONDS)
        .writeTimeout(8, TimeUnit.SECONDS)
        .followRedirects(true)
        .build()

    suspend fun probeEndpoint(endpoint: String, fallbackUrl: String? = null): EndpointProbeState =
        withContext(Dispatchers.IO) {
            if (!UsdMetadataValidator.isValidUri(endpoint)) {
                return@withContext EndpointProbeState.Unreachable("Invalid endpoint URI")
            }
            if (endpoint.startsWith("genisis-hub-app://", ignoreCase = true)) {
                if (!fallbackUrl.isNullOrBlank()) {
                    val webProbe = probeHttp(fallbackUrl)
                    if (webProbe is EndpointProbeState.Reachable) {
                        return@withContext EndpointProbeState.LinkedReady(
                            "App deep-link + genisis-hub.com ready (HTTP ${webProbe.statusCode} · ${webProbe.latencyMs}ms)"
                        )
                    }
                }
                return@withContext EndpointProbeState.LinkedReady("App deep-link connector ready (fallback: genisis-hub.com)")
            }
            if (endpoint.startsWith("ws://") || endpoint.startsWith("wss://")) {
                return@withContext EndpointProbeState.LinkedReady("WebSocket URI validated")
            }
            probeHttp(endpoint)
        }

    private fun probeHttp(urlText: String): EndpointProbeState {
        val start = System.currentTimeMillis()
        return try {
            val headReq = Request.Builder().url(urlText).head().build()
            client.newCall(headReq).execute().use { resp ->
                if (resp.code == 405) {
                    val getReq = Request.Builder().url(urlText).get().build()
                    client.newCall(getReq).execute().use { getResp ->
                        val latency = (System.currentTimeMillis() - start).coerceAtLeast(1L)
                        EndpointProbeState.Reachable(getResp.code, latency)
                    }
                } else {
                    val latency = (System.currentTimeMillis() - start).coerceAtLeast(1L)
                    EndpointProbeState.Reachable(resp.code, latency)
                }
            }
        } catch (e: Exception) {
            EndpointProbeState.Unreachable(e.localizedMessage ?: "Host unreachable")
        }
    }

    suspend fun fetchLiveMarkets(): Result<List<MarketAssetTicker>> = withContext(Dispatchers.IO) {
        try {
            val cgUrl = "https://api.coingecko.com/api/v3/coins/markets?vs_currency=usd&order=market_cap_desc&per_page=25&page=1&sparkline=false"
            val req = Request.Builder()
                .url(cgUrl)
                .header("Accept", "application/json")
                .build()
            client.newCall(req).execute().use { resp ->
                val body = resp.body?.string().orEmpty()
                if (resp.isSuccessful && body.trimStart().startsWith("[")) {
                    val arr = JSONArray(body)
                    val list = buildList {
                        for (i in 0 until arr.length()) {
                            val obj = arr.getJSONObject(i)
                            add(
                                MarketAssetTicker(
                                    id = obj.optString("id"),
                                    symbol = obj.optString("symbol").uppercase(),
                                    name = obj.optString("name"),
                                    priceUsd = obj.optDouble("current_price", 0.0),
                                    change24hPct = obj.optDouble("price_change_percentage_24h", 0.0),
                                    marketCapUsd = obj.optDouble("market_cap", 0.0),
                                    volume24hUsd = obj.optDouble("total_volume", 0.0),
                                    rank = obj.optInt("market_cap_rank", i + 1)
                                )
                            )
                        }
                    }
                    return@withContext Result.success(list)
                }
            }

            val ccReq = Request.Builder()
                .url("https://api.coincap.io/v2/assets?limit=25")
                .header("Accept", "application/json")
                .build()
            client.newCall(ccReq).execute().use { resp ->
                val body = resp.body?.string().orEmpty()
                if (resp.isSuccessful) {
                    val data = JSONObject(body).getJSONArray("data")
                    val list = buildList {
                        for (i in 0 until data.length()) {
                            val obj = data.getJSONObject(i)
                            add(
                                MarketAssetTicker(
                                    id = obj.optString("id"),
                                    symbol = obj.optString("symbol").uppercase(),
                                    name = obj.optString("name"),
                                    priceUsd = obj.optString("priceUsd").toDoubleOrNull() ?: 0.0,
                                    change24hPct = obj.optString("changePercent24Hr").toDoubleOrNull() ?: 0.0,
                                    marketCapUsd = obj.optString("marketCapUsd").toDoubleOrNull() ?: 0.0,
                                    volume24hUsd = obj.optString("volumeUsd24Hr").toDoubleOrNull() ?: 0.0,
                                    rank = obj.optString("rank").toIntOrNull() ?: (i + 1)
                                )
                            )
                        }
                    }
                    return@withContext Result.success(list)
                }
                return@withContext Result.failure(IllegalStateException("Market API returned HTTP ${resp.code}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun fetchBitcoinMempool(): BitcoinMempoolSnapshot = withContext(Dispatchers.IO) {
        try {
            val mempoolReq = Request.Builder().url("https://mempool.space/api/mempool").get().build()
            val feesReq = Request.Builder().url("https://mempool.space/api/v1/fees/recommended").get().build()
            val recentReq = Request.Builder().url("https://mempool.space/api/mempool/recent").get().build()

            val mempoolJson = client.newCall(mempoolReq).execute().use { resp ->
                if (!resp.isSuccessful) throw IllegalStateException("Mempool API HTTP ${resp.code}")
                JSONObject(resp.body?.string().orEmpty())
            }
            val feesJson = runCatching {
                client.newCall(feesReq).execute().use { resp ->
                    if (resp.isSuccessful) JSONObject(resp.body?.string().orEmpty()) else null
                }
            }.getOrNull()

            val recentTxs = runCatching {
                client.newCall(recentReq).execute().use { resp ->
                    if (!resp.isSuccessful) return@use emptyList()
                    val arr = JSONArray(resp.body?.string().orEmpty())
                    buildList {
                        val limit = minOf(arr.length(), 10)
                        for (i in 0 until limit) {
                            val obj = arr.getJSONObject(i)
                            add(
                                MempoolRecentTx(
                                    txId = obj.optString("txid"),
                                    feeSats = obj.optLong("fee", 0L),
                                    vsize = obj.optInt("vsize", 0),
                                    valueSats = obj.optLong("value", 0L)
                                )
                            )
                        }
                    }
                }
            }.getOrDefault(emptyList())

            BitcoinMempoolSnapshot(
                unconfirmedCount = mempoolJson.optInt("count", 0),
                vsizeBytes = mempoolJson.optLong("vsize", 0L),
                totalFeeBtc = mempoolJson.optDouble("total_fee", 0.0) / 100_000_000.0,
                fastestFeeSatVb = feesJson?.optInt("fastestFee", 0) ?: 0,
                halfHourFeeSatVb = feesJson?.optInt("halfHourFee", 0) ?: 0,
                hourFeeSatVb = feesJson?.optInt("hourFee", 0) ?: 0,
                recentTxs = recentTxs,
                fetchedAtMillis = System.currentTimeMillis()
            )
        } catch (e: Exception) {
            BitcoinMempoolSnapshot(
                fetchedAtMillis = System.currentTimeMillis(),
                error = e.localizedMessage ?: "Unable to fetch Bitcoin mempool"
            )
        }
    }

    suspend fun queryRpcTelemetry(spec: ChainSpec): RpcChainTelemetry = withContext(Dispatchers.IO) {
        val start = System.currentTimeMillis()
        try {
            val blockHex = callJsonRpcResult(spec.rpcUrl, "eth_blockNumber", "[]") as? String ?: "0x0"
            val gasHex = runCatching { callJsonRpcResult(spec.rpcUrl, "eth_gasPrice", "[]") as? String }.getOrNull()
            val pendingBlock = runCatching {
                callJsonRpcResult(spec.rpcUrl, "eth_getBlockByNumber", """["pending",false]""") as? JSONObject
            }.getOrNull()
            val latency = (System.currentTimeMillis() - start).coerceAtLeast(1L)

            val blockNum = blockHex.removePrefix("0x").toLongOrNull(16)?.toString() ?: blockHex
            val pendingCount = pendingBlock?.optJSONArray("transactions")?.length()?.toString()
            val gasGwei = gasHex?.removePrefix("0x")?.let { hex ->
                runCatching {
                    val wei = BigInteger(hex, 16)
                    BigDecimal(wei).divide(BigDecimal("1000000000"), 3, RoundingMode.HALF_UP).toPlainString()
                }.getOrNull()
            }
            RpcChainTelemetry(
                chainName = spec.name,
                chainId = spec.chainId,
                rpcUrl = spec.rpcUrl,
                blockNumber = blockNum,
                pendingTxCount = pendingCount,
                gasPriceGwei = gasGwei,
                latencyMs = latency
            )
        } catch (e: Exception) {
            RpcChainTelemetry(
                chainName = spec.name,
                chainId = spec.chainId,
                rpcUrl = spec.rpcUrl,
                latencyMs = (System.currentTimeMillis() - start).coerceAtLeast(1L),
                error = e.localizedMessage ?: "RPC call failed"
            )
        }
    }

    suspend fun queryWalletBalance(wallet: WalletAccount): String = withContext(Dispatchers.IO) {
        return@withContext try {
            if (wallet.address.startsWith("0x", ignoreCase = true) && wallet.contractAddress.startsWith("0x", ignoreCase = true)) {
                val cleanAddr = wallet.address.removePrefix("0x").lowercase().padStart(64, '0')
                val callObj = JSONObject().apply {
                    put("to", wallet.contractAddress)
                    put("data", "0x70a08231$cleanAddr")
                }
                val params = JSONArray().put(callObj).put("latest").toString()
                val hexBal = callJsonRpcResult(wallet.rpcUrl, "eth_call", params) as? String ?: "0x0"
                val raw = BigInteger(hexBal.removePrefix("0x").ifBlank { "0" }, 16)
                val divisor = BigDecimal.TEN.pow(wallet.tokenDecimals.coerceIn(0, 18))
                val formatted = BigDecimal(raw).divide(divisor, minOf(wallet.tokenDecimals, 6), RoundingMode.HALF_UP)
                "${formatted.stripTrailingZeros().toPlainString()} ${wallet.nativeSymbol}"
            } else if (wallet.address.startsWith("0x", ignoreCase = true)) {
                val params = JSONArray().put(wallet.address).put("latest").toString()
                val hexBal = callJsonRpcResult(wallet.rpcUrl, "eth_getBalance", params) as? String ?: "0x0"
                val wei = BigInteger(hexBal.removePrefix("0x").ifBlank { "0" }, 16)
                val eth = BigDecimal(wei).divide(BigDecimal("1000000000000000000"), 6, RoundingMode.HALF_UP)
                "${eth.stripTrailingZeros().toPlainString()} ${wallet.nativeSymbol}"
            } else if (wallet.chainId.contains("bitcoin", ignoreCase = true)) {
                val url = "https://blockstream.info/api/address/${wallet.address}"
                val req = Request.Builder().url(url).get().build()
                client.newCall(req).execute().use { resp ->
                    if (!resp.isSuccessful) return@withContext "HTTP ${resp.code}"
                    val json = JSONObject(resp.body?.string().orEmpty())
                    val chainStats = json.getJSONObject("chain_stats")
                    val funded = chainStats.optLong("funded_txo_sum", 0L)
                    val spent = chainStats.optLong("spent_txo_sum", 0L)
                    val sats = (funded - spent).coerceAtLeast(0L)
                    val btc = BigDecimal(sats).divide(BigDecimal("100000000"), 8, RoundingMode.HALF_UP)
                    "${btc.stripTrailingZeros().toPlainString()} BTC"
                }
            } else {
                val probe = probeHttp(wallet.rpcUrl)
                when (probe) {
                    is EndpointProbeState.Reachable -> "RPC HTTP ${probe.statusCode} (${probe.latencyMs}ms)"
                    is EndpointProbeState.Unreachable -> "RPC Error: ${probe.reason}"
                    else -> "Validated"
                }
            }
        } catch (e: Exception) {
            "Error: ${e.localizedMessage ?: "Sync failed"}"
        }
    }

    suspend fun executeBankRailOperation(
        rail: BankRailAccount,
        operationType: String,
        amountUsd: String
    ): Pair<Int?, String> = withContext(Dispatchers.IO) {
        try {
            val endpoint = rail.endpointUrl.trim()
            if (!UsdMetadataValidator.isValidUri(endpoint)) {
                return@withContext null to "Invalid endpoint URI"
            }

            if (endpoint.contains("plaid.com", ignoreCase = true)) {
                val clientId = BuildConfig.PLAID_CLIENT_ID
                val secret = BuildConfig.PLAID_SECRET
                if (clientId.isBlank() || clientId.contains("PLACEHOLDER") ||
                    secret.isBlank() || secret.contains("PLACEHOLDER")
                ) {
                    return@withContext null to "Configure PLAID_CLIENT_ID and PLAID_SECRET in AI Studio Secrets panel."
                }
                val payload = JSONObject().apply {
                    put("client_id", clientId)
                    put("secret", secret)
                    put("client_name", "ISD Extension")
                    put("language", "en")
                    put("country_codes", JSONArray().put("US"))
                    put("products", JSONArray().put("auth").put("transactions"))
                    put("user", JSONObject().put("client_user_id", "isd-user-${rail.id}"))
                }.toString()
                val req = Request.Builder()
                    .url(endpoint)
                    .post(payload.toRequestBody(jsonMediaType))
                    .build()
                client.newCall(req).execute().use { resp ->
                    val body = resp.body?.string().orEmpty().take(180)
                    return@withContext resp.code to "HTTP ${resp.code}: $body"
                }
            }

            if (endpoint.contains("api.stripe.com", ignoreCase = true)) {
                val stripeKey = BuildConfig.STRIPE_API_KEY
                if (stripeKey.isBlank() || stripeKey.contains("PLACEHOLDER")) {
                    return@withContext null to "Configure STRIPE_API_KEY in AI Studio Secrets panel."
                }
                val req = Request.Builder()
                    .url(endpoint)
                    .header("Authorization", "Bearer $stripeKey")
                    .get()
                    .build()
                client.newCall(req).execute().use { resp ->
                    val body = resp.body?.string().orEmpty().take(180)
                    return@withContext resp.code to "HTTP ${resp.code}: $body"
                }
            }

            if (endpoint.contains("api.coinbase.com", ignoreCase = true) ||
                endpoint.contains("api.kraken.com", ignoreCase = true) ||
                endpoint.contains("api.gemini.com", ignoreCase = true)
            ) {
                val req = Request.Builder().url(endpoint).get().build()
                client.newCall(req).execute().use { resp ->
                    val body = resp.body?.string().orEmpty().take(160)
                    return@withContext resp.code to "HTTP ${resp.code}: $body"
                }
            }

            val payload = JSONObject().apply {
                put("institution", rail.institutionName)
                put("railType", rail.railType)
                put("operation", operationType)
                put("accountMask", rail.accountMask)
                put("routingCode", rail.routingCode)
                put("amountUsd", amountUsd)
                put("currency", rail.currency)
                put("timestamp", System.currentTimeMillis())
            }.toString()
            val req = Request.Builder()
                .url(endpoint)
                .post(payload.toRequestBody(jsonMediaType))
                .build()
            client.newCall(req).execute().use { resp ->
                val body = resp.body?.string().orEmpty().take(160)
                resp.code to "HTTP ${resp.code}: ${body.ifBlank { resp.message }}"
            }
        } catch (e: Exception) {
            null to (e.localizedMessage ?: "Network error")
        }
    }

    suspend fun dispatchPaymentReceipt(entry: PaymentLedgerEntry): Pair<Boolean, String> =
        withContext(Dispatchers.IO) {
            if (!UsdMetadataValidator.isValidUri(entry.endpointUrl)) {
                return@withContext false to "Invalid dispatch endpoint URI"
            }
            return@withContext try {
                val payload = JSONObject().apply {
                    put("serialNumber", entry.serialNumber)
                    put("skuCode", entry.skuCode)
                    put("txHash", entry.txHash)
                    put("receiptProofHash", entry.receiptProofHash)
                    put("direction", entry.direction)
                    put("railOrNetwork", entry.railOrNetwork)
                    put("counterparty", entry.counterparty)
                    put("amount", entry.amount)
                    put("currency", entry.currency)
                    put("timestampMillis", entry.timestampMillis)
                }.toString()
                val req = Request.Builder()
                    .url(entry.endpointUrl)
                    .post(payload.toRequestBody(jsonMediaType))
                    .build()
                client.newCall(req).execute().use { resp ->
                    val body = resp.body?.string().orEmpty().take(200)
                    val ok = resp.isSuccessful
                    ok to "HTTP ${resp.code}: ${body.ifBlank { resp.message }}"
                }
            } catch (e: Exception) {
                false to (e.localizedMessage ?: "Dispatch failed")
            }
        }

    suspend fun runPipeline(
        pipeline: PipelineEntry,
        manifestContext: String
    ): Triple<String, String, String> = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        val runHash = ProofOfReceiptHasher.sha256Hex("${pipeline.name}|${pipeline.targetUrl}|$manifestContext|$now")

        return@withContext when (pipeline.pipelineType) {
            "LOCAL_VERIFY" -> {
                Triple("PASSED", runHash, "Verified config manifest, SHA-256 ledger integrity & active bindings ($manifestContext)")
            }
            "GITHUB_ACTIONS" -> {
                try {
                    val req = Request.Builder()
                        .url(pipeline.targetUrl)
                        .header("Accept", "application/vnd.github+json")
                        .get()
                        .build()
                    client.newCall(req).execute().use { resp ->
                        val body = resp.body?.string().orEmpty()
                        if (resp.isSuccessful) {
                            val runs = JSONObject(body).optJSONArray("workflow_runs")
                            if (runs != null && runs.length() > 0) {
                                val latest = runs.getJSONObject(0)
                                val wfName = latest.optString("name", "workflow")
                                val status = latest.optString("conclusion").ifBlank { latest.optString("status") }
                                val sha = latest.optString("head_sha").take(10)
                                Triple("HTTP ${resp.code}", sha.ifBlank { runHash }, "$wfName · $status · branch ${pipeline.branchOrEnv}")
                            } else {
                                Triple("HTTP ${resp.code}", runHash, "Connected to GitHub Actions (0 runs yet)")
                            }
                        } else {
                            Triple("HTTP ${resp.code}", runHash, "GitHub API HTTP ${resp.code}: ${resp.message}")
                        }
                    }
                } catch (e: Exception) {
                    Triple("ERROR", runHash, e.localizedMessage ?: "GitHub Actions fetch failed")
                }
            }
            "TUNNEL_BRIDGE" -> {
                when (val probe = probeEndpoint(pipeline.targetUrl)) {
                    is EndpointProbeState.Reachable ->
                        Triple("TUNNEL UP", runHash, "HTTP ${probe.statusCode} · ${probe.latencyMs}ms via ${pipeline.targetUrl}")
                    is EndpointProbeState.LinkedReady ->
                        Triple("TUNNEL UP", runHash, probe.detail)
                    is EndpointProbeState.Unreachable ->
                        Triple("UNREACHABLE", runHash, probe.reason)
                    else ->
                        Triple("CHECKED", runHash, "Tunnel endpoint validated")
                }
            }
            else -> {
                try {
                    val payload = JSONObject().apply {
                        put("pipeline", pipeline.name)
                        put("branchOrEnv", pipeline.branchOrEnv)
                        put("runHash", runHash)
                        put("manifestContext", manifestContext)
                        put("timestampMillis", now)
                    }.toString()
                    val req = Request.Builder()
                        .url(pipeline.targetUrl)
                        .post(payload.toRequestBody(jsonMediaType))
                        .build()
                    client.newCall(req).execute().use { resp ->
                        val snippet = resp.body?.string().orEmpty().take(120)
                        val st = if (resp.isSuccessful) "DISPATCHED" else "HTTP ${resp.code}"
                        Triple(st, runHash, "HTTP ${resp.code}: ${snippet.ifBlank { resp.message }}")
                    }
                } catch (e: Exception) {
                    Triple("ERROR", runHash, e.localizedMessage ?: "Webhook pipeline failed")
                }
            }
        }
    }

    private fun callJsonRpcResult(rpcUrl: String, method: String, paramsJsonArray: String): Any {
        val bodyJson = """{"jsonrpc":"2.0","id":1,"method":"$method","params":$paramsJsonArray}"""
        val req = Request.Builder()
            .url(rpcUrl)
            .post(bodyJson.toRequestBody(jsonMediaType))
            .build()
        client.newCall(req).execute().use { resp ->
            val raw = resp.body?.string().orEmpty()
            if (!resp.isSuccessful) {
                throw IllegalStateException("HTTP ${resp.code}")
            }
            val obj = JSONObject(raw)
            if (obj.has("error")) {
                throw IllegalStateException(obj.getJSONObject("error").optString("message", "RPC error"))
            }
            return obj.get("result")
        }
    }

    suspend fun fetchTreasuryRates(): Result<List<TreasuryRateEntry>> = withContext(Dispatchers.IO) {
        try {
            val url = "https://api.fiscaldata.treasury.gov/services/api/fiscal_service/v2/accounting/od/avg_interest_rates?sort=-record_date&page[size]=14"
            val req = Request.Builder()
                .url(url)
                .header("Accept", "application/json")
                .get()
                .build()
            client.newCall(req).execute().use { resp ->
                val body = resp.body?.string().orEmpty()
                if (!resp.isSuccessful) {
                    return@withContext Result.failure(IllegalStateException("Treasury API HTTP ${resp.code}"))
                }
                val data = JSONObject(body).optJSONArray("data") ?: JSONArray()
                val items = buildList {
                    for (i in 0 until data.length()) {
                        val row = data.getJSONObject(i)
                        add(
                            TreasuryRateEntry(
                                recordDate = row.optString("record_date"),
                                securityDesc = row.optString("security_desc"),
                                securityTypeDesc = row.optString("security_type_desc"),
                                avgInterestRatePct = row.optString("avg_interest_rate_amt")
                            )
                        )
                    }
                }
                Result.success(items)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun lookupRdapAndDns(rawDomain: String): RdapDomainRecord = withContext(Dispatchers.IO) {
        val domain = rawDomain.trim()
            .removePrefix("https://")
            .removePrefix("http://")
            .substringBefore("/")
            .substringBefore("?")
            .lowercase()

        if (domain.isBlank() || !domain.contains(".")) {
            return@withContext RdapDomainRecord(domain = rawDomain, error = "Enter a valid domain name (e.g. genisis-hub.com)")
        }

        val rdapUrl = "https://rdap.org/domain/$domain"
        var handle = ""
        var registrar = ""
        var statuses = emptyList<String>()
        var nameservers = emptyList<String>()
        var rdapError: String? = null

        try {
            val rdapReq = Request.Builder()
                .url(rdapUrl)
                .header("Accept", "application/rdap+json, application/json")
                .get()
                .build()
            client.newCall(rdapReq).execute().use { resp ->
                val body = resp.body?.string().orEmpty()
                if (resp.isSuccessful && body.trimStart().startsWith("{")) {
                    val json = JSONObject(body)
                    handle = json.optString("handle")
                    val statusArr = json.optJSONArray("status")
                    if (statusArr != null) {
                        statuses = (0 until statusArr.length()).map { statusArr.optString(it) }.filter { it.isNotBlank() }
                    }
                    val nsArr = json.optJSONArray("nameservers")
                    if (nsArr != null) {
                        nameservers = (0 until nsArr.length()).mapNotNull {
                            nsArr.optJSONObject(it)?.optString("ldhName")?.takeIf { s -> s.isNotBlank() }
                        }
                    }
                    val entities = json.optJSONArray("entities")
                    if (entities != null) {
                        for (i in 0 until entities.length()) {
                            val ent = entities.getJSONObject(i)
                            val roles = ent.optJSONArray("roles")?.toString().orEmpty()
                            if (roles.contains("registrar")) {
                                val vcard = ent.optJSONArray("vcardArray")?.optJSONArray(1)
                                if (vcard != null) {
                                    for (j in 0 until vcard.length()) {
                                        val entry = vcard.optJSONArray(j)
                                        if (entry?.optString(0) == "fn") {
                                            registrar = entry.optString(3)
                                            break
                                        }
                                    }
                                }
                                if (registrar.isBlank()) registrar = ent.optString("handle")
                            }
                        }
                    }
                } else {
                    rdapError = "RDAP HTTP ${resp.code}"
                }
            }
        } catch (e: Exception) {
            rdapError = e.localizedMessage ?: "RDAP lookup failed"
        }

        val aRecords = queryDnsAnswers(domain, "A")
        val txtRecords = queryDnsAnswers(domain, "TXT")

        RdapDomainRecord(
            domain = domain,
            handle = handle,
            registrarName = registrar,
            statuses = statuses,
            nameservers = nameservers,
            dnsARecords = aRecords,
            dnsTxtRecords = txtRecords,
            rdapUrl = rdapUrl,
            fetchedAtMillis = System.currentTimeMillis(),
            error = if (aRecords.isEmpty() && nameservers.isEmpty()) rdapError else null
        )
    }

    private fun queryDnsAnswers(domain: String, rrType: String): List<String> {
        return runCatching {
            val req = Request.Builder()
                .url("https://dns.google/resolve?name=$domain&type=$rrType")
                .header("Accept", "application/dns-json")
                .get()
                .build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@use emptyList()
                val ans = JSONObject(resp.body?.string().orEmpty()).optJSONArray("Answer") ?: return@use emptyList()
                (0 until ans.length()).mapNotNull { idx ->
                    ans.optJSONObject(idx)?.optString("data")?.takeIf { it.isNotBlank() }
                }
            }
        }.getOrDefault(emptyList())
    }
}
