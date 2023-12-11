package ir.vidzy.app.view.widget

import android.content.Context
import android.net.Uri
import androidx.annotation.VisibleForTesting
import com.google.android.exoplayer2.C
import com.google.android.exoplayer2.PlaybackException
import com.google.android.exoplayer2.upstream.BaseDataSource
import com.google.android.exoplayer2.upstream.DataSourceException
import com.google.android.exoplayer2.upstream.DataSpec
import com.google.android.exoplayer2.upstream.HttpDataSource
import com.google.android.exoplayer2.upstream.HttpDataSource.HttpDataSourceException
import com.google.android.exoplayer2.upstream.HttpDataSource.InvalidContentTypeException
import com.google.android.exoplayer2.upstream.HttpDataSource.InvalidResponseCodeException
import com.google.android.exoplayer2.upstream.HttpDataSource.RequestProperties
import com.google.android.exoplayer2.upstream.HttpUtil
import com.google.android.exoplayer2.upstream.TransferListener
import com.google.android.exoplayer2.util.Assertions
import com.google.android.exoplayer2.util.Log
import com.google.android.exoplayer2.util.Util
import com.google.common.base.Predicate
import com.google.common.net.HttpHeaders
import ir.kidzy.logger.Logger
import ir.vidzy.app.BuildConfig
import ir.vidzy.data.api.RefreshTokenApiService
import ir.vidzy.data.preferences.VidzyPreferences
import ir.vidzy.data.util.TokenRefresher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.runBlocking
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.io.IOException
import java.io.InputStream
import java.io.InterruptedIOException
import java.net.HttpURLConnection
import java.net.MalformedURLException
import java.net.NoRouteToHostException
import java.net.URL
import java.util.concurrent.TimeUnit
import java.util.zip.GZIPInputStream

/**
 * An [HttpDataSource] that uses Android's [HttpURLConnection].
 *
 *
 * By default this implementation will not follow cross-protocol redirects (i.e. redirects from
 * HTTP to HTTPS or vice versa). Cross-protocol redirects can be enabled by passing `true` to
 * [DefaultHttpDataSource.Factory.setAllowCrossProtocolRedirects].
 *
 *
 * Note: HTTP request headers will be set using all parameters passed via (in order of decreasing
 * priority) the `dataSpec`, [.setRequestProperty] and the default properties that can
 * be passed to [HttpDataSource.Factory.setDefaultRequestProperties].
 */
class ExoHttpDataSource private constructor(
    val tokenRefresher: TokenRefresher?,
    private val userAgent: String?,
    private val connectTimeoutMillis: Int,
    private val readTimeoutMillis: Int,
    private val allowCrossProtocolRedirects: Boolean,
    private val defaultRequestProperties: RequestProperties?,
    private var contentTypePredicate: Predicate<String>?,
    keepPostFor302Redirects: Boolean
) : BaseDataSource( /* isNetwork= */true),
    HttpDataSource {
    /** [DataSource.Factory] for [DefaultHttpDataSource] instances.  */

//    lateinit var tokenRefresher: TokenRefresher

    init {

        /*        val okHttpClient = OkHttpClient.Builder()
                    .addInterceptor(HttpLoggingInterceptor().setLevel(HttpLoggingInterceptor.Level.BODY))
                    .connectTimeout(30, TimeUnit.SECONDS)
                    .readTimeout(60, TimeUnit.SECONDS)
                    .build()

                val retrofit = Retrofit.Builder()
                    .addConverterFactory(GsonConverterFactory.create())
                    .baseUrl(BuildConfig.BASE_URL)
                    .client(okHttpClient)
                    .build()

                val apiService = retrofit.create(RefreshTokenApiService::class.java)


                val preferences = context?.getSharedPreferences("VidzyPreferences", Context.MODE_PRIVATE)
                val vidzyPreferences = VidzyPreferences(preferences!!)

                tokenRefresher = TokenRefresher(apiService, vidzyPreferences)*/
    }

    class Factory(tokenRefresher: TokenRefresher?) : HttpDataSource.Factory {
        private var tokenRefresher: TokenRefresher? = null
        private val defaultRequestProperties: RequestProperties
        private var transferListener: TransferListener? = null
        private var contentTypePredicate: Predicate<String>? = null
        private var userAgent: String? = null
        private var connectTimeoutMs: Int
        private var readTimeoutMs: Int
        private var allowCrossProtocolRedirects = false
        private var keepPostFor302Redirects = false

        /** Creates an instance.  */
        init {
            this.tokenRefresher = tokenRefresher
            defaultRequestProperties = RequestProperties()
            connectTimeoutMs = DEFAULT_CONNECT_TIMEOUT_MILLIS
            readTimeoutMs = DEFAULT_READ_TIMEOUT_MILLIS
        }

        @Deprecated("Use {@link #setDefaultRequestProperties(Map)} instead. ")
        override fun getDefaultRequestProperties(): RequestProperties {
            return defaultRequestProperties
        }

        override fun setDefaultRequestProperties(defaultRequestProperties: Map<String, String>): Factory {
            this.defaultRequestProperties.clearAndSet(defaultRequestProperties)
            return this
        }

        /**
         * Sets the user agent that will be used.
         *
         *
         * The default is `null`, which causes the default user agent of the underlying
         * platform to be used.
         *
         * @param userAgent The user agent that will be used, or `null` to use the default user
         * agent of the underlying platform.
         * @return This factory.
         */
        fun setUserAgent(userAgent: String?): Factory {
            this.userAgent = userAgent
            return this
        }

        /**
         * Sets the connect timeout, in milliseconds.
         *
         *
         * The default is [DefaultHttpDataSource.DEFAULT_CONNECT_TIMEOUT_MILLIS].
         *
         * @param connectTimeoutMs The connect timeout, in milliseconds, that will be used.
         * @return This factory.
         */
        fun setConnectTimeoutMs(connectTimeoutMs: Int): Factory {
            this.connectTimeoutMs = connectTimeoutMs
            return this
        }

        /**
         * Sets the read timeout, in milliseconds.
         *
         *
         * The default is [DefaultHttpDataSource.DEFAULT_READ_TIMEOUT_MILLIS].
         *
         * @param readTimeoutMs The connect timeout, in milliseconds, that will be used.
         * @return This factory.
         */
        fun setReadTimeoutMs(readTimeoutMs: Int): Factory {
            this.readTimeoutMs = readTimeoutMs
            return this
        }

        /**
         * Sets whether to allow cross protocol redirects.
         *
         *
         * The default is `false`.
         *
         * @param allowCrossProtocolRedirects Whether to allow cross protocol redirects.
         * @return This factory.
         */
        fun setAllowCrossProtocolRedirects(allowCrossProtocolRedirects: Boolean): Factory {
            this.allowCrossProtocolRedirects = allowCrossProtocolRedirects
            return this
        }

        /**
         * Sets a content type [Predicate]. If a content type is rejected by the predicate then a
         * [HttpDataSource.InvalidContentTypeException] is thrown from [ ][DefaultHttpDataSource.open].
         *
         *
         * The default is `null`.
         *
         * @param contentTypePredicate The content type [Predicate], or `null` to clear a
         * predicate that was previously set.
         * @return This factory.
         */
        fun setContentTypePredicate(contentTypePredicate: Predicate<String>?): Factory {
            this.contentTypePredicate = contentTypePredicate
            return this
        }

        /**
         * Sets the [TransferListener] that will be used.
         *
         *
         * The default is `null`.
         *
         *
         * See [DataSource.addTransferListener].
         *
         * @param transferListener The listener that will be used.
         * @return This factory.
         */
        fun setTransferListener(transferListener: TransferListener?): Factory {
            this.transferListener = transferListener
            return this
        }

        /**
         * Sets whether we should keep the POST method and body when we have HTTP 302 redirects for a
         * POST request.
         */
        fun setKeepPostFor302Redirects(keepPostFor302Redirects: Boolean): Factory {
            this.keepPostFor302Redirects = keepPostFor302Redirects
            return this
        }

        override fun createDataSource(): ExoHttpDataSource {
            val dataSource = ExoHttpDataSource(
                tokenRefresher,
                userAgent,
                connectTimeoutMs,
                readTimeoutMs,
                allowCrossProtocolRedirects,
                defaultRequestProperties,
                contentTypePredicate,
                keepPostFor302Redirects
            )
            if (transferListener != null) {
                dataSource.addTransferListener(transferListener!!)
            }
            return dataSource
        }
    }

    private val requestProperties: RequestProperties
    private val keepPostFor302Redirects: Boolean
    private var dataSpec: DataSpec? = null
    private var connection: HttpURLConnection? = null
    private var inputStream: InputStream? = null
    private var opened = false
    private var responseCode = 0
    private var bytesToRead: Long = 0
    private var bytesRead: Long = 0

    @Suppress("deprecation")
    @Deprecated("Use {@link DefaultHttpDataSource.Factory} instead. ")
    constructor(
        tokenRefresher: TokenRefresher
    ) : this( /* userAgent= */tokenRefresher, null,
        DEFAULT_CONNECT_TIMEOUT_MILLIS,
        DEFAULT_READ_TIMEOUT_MILLIS
    )

    @Suppress("deprecation")
    @Deprecated("Use {@link DefaultHttpDataSource.Factory} instead. ")
    constructor(
        tokenRefresher: TokenRefresher,
        userAgent: String?
    ) : this(
        tokenRefresher,
        userAgent,
        DEFAULT_CONNECT_TIMEOUT_MILLIS,
        DEFAULT_READ_TIMEOUT_MILLIS
    )

    @Suppress("deprecation")
    @Deprecated("Use {@link DefaultHttpDataSource.Factory} instead. ")
    constructor(
        tokenRefresher: TokenRefresher,
        userAgent: String?, connectTimeoutMillis: Int, readTimeoutMillis: Int
    ) : this(
        tokenRefresher,
        userAgent,
        connectTimeoutMillis,
        readTimeoutMillis,  /* allowCrossProtocolRedirects= */
        false,  /* defaultRequestProperties= */
        null
    )

    @Deprecated("Use {@link DefaultHttpDataSource.Factory} instead. ")
    constructor(
        tokenRefresher: TokenRefresher,
        userAgent: String?,
        connectTimeoutMillis: Int,
        readTimeoutMillis: Int,
        allowCrossProtocolRedirects: Boolean,
        defaultRequestProperties: RequestProperties?
    ) : this(
        tokenRefresher,
        userAgent,
        connectTimeoutMillis,
        readTimeoutMillis,
        allowCrossProtocolRedirects,
        defaultRequestProperties,  /* contentTypePredicate= */
        null,  /* keepPostFor302Redirects= */
        false
    )

    init {
        requestProperties = RequestProperties()
        this.keepPostFor302Redirects = keepPostFor302Redirects
    }

    @Deprecated("Use {@link DefaultHttpDataSource.Factory#setContentTypePredicate(Predicate)}\n" + "        instead.")
    fun setContentTypePredicate(contentTypePredicate: Predicate<String>?) {
        this.contentTypePredicate = contentTypePredicate
    }

    override fun getUri(): Uri? {
        return if (connection == null) null else Uri.parse(connection!!.url.toString())
    }

    override fun getResponseCode(): Int {
        return if (connection == null || responseCode <= 0) -1 else responseCode
    }

    override fun getResponseHeaders(): Map<String, List<String>> {
        return if (connection == null) emptyMap() else connection!!.headerFields
    }

    override fun setRequestProperty(name: String, value: String) {
        Assertions.checkNotNull(name)
        Assertions.checkNotNull(value)
        requestProperties[name] = value
    }

    override fun clearRequestProperty(name: String) {
        Assertions.checkNotNull(name)
        requestProperties.remove(name)
    }

    override fun clearAllRequestProperties() {
        requestProperties.clear()
    }

    /** Opens the source to read the specified data.  */
    @Throws(HttpDataSourceException::class)
    override fun open(dataSpec: DataSpec): Long {
        this.dataSpec = dataSpec
        bytesRead = 0
        bytesToRead = 0
        transferInitializing(dataSpec)
        val responseMessage: String
        val connection: HttpURLConnection?
        try {
            this.connection = makeConnection(dataSpec)
            connection = this.connection
            responseCode = connection!!.responseCode
            responseMessage = connection.responseMessage
        } catch (e: IOException) {
            closeConnectionQuietly()
            throw HttpDataSourceException.createForIOException(
                e, dataSpec, HttpDataSourceException.TYPE_OPEN
            )
        }

        // Check for a valid response code.
        if (responseCode < 200 || responseCode > 299) {
            val headers = connection.headerFields
            if (responseCode == 416) {
                val documentSize =
                    HttpUtil.getDocumentSize(connection.getHeaderField(HttpHeaders.CONTENT_RANGE))
                if (dataSpec.position == documentSize) {
                    opened = true
                    transferStarted(dataSpec)
                    return if (dataSpec.length != C.LENGTH_UNSET.toLong()) dataSpec.length else 0
                }
            }

            Logger.d(
                "onPlayerError",
                " ExoPlayerDatasource   $responseCode and respose message : $responseMessage"
            )


            if (responseCode == 401) {
                runBlocking {
//                    closeConnectionQuietly()
                    tokenRefresher?.let {
                        val token =
                            CoroutineScope(Dispatchers.IO).async { tokenRefresher.refreshToken() }
                                .await()
                        Logger.d("onPlayerError", "is $token")
                        defaultRequestProperties?.set("Authorization", "Bearer $token")

                    }
                }
            }

            val errorStream = connection.errorStream
            var errorResponseBody: ByteArray
            try {
                errorResponseBody =
                    if (errorStream != null) Util.toByteArray(errorStream) else Util.EMPTY_BYTE_ARRAY
            } catch (e: IOException) {
                errorResponseBody = Util.EMPTY_BYTE_ARRAY
            }
            closeConnectionQuietly()
            val cause: IOException? =
                if (responseCode == 416) DataSourceException(PlaybackException.ERROR_CODE_IO_READ_POSITION_OUT_OF_RANGE) else null
            throw InvalidResponseCodeException(
                responseCode, responseMessage, cause, headers, dataSpec, errorResponseBody
            )
        }

        // Check for a valid content type.
        val contentType = connection.contentType
        if (contentTypePredicate != null && !contentTypePredicate!!.apply(contentType)) {
            closeConnectionQuietly()
            throw InvalidContentTypeException(contentType, dataSpec)
        }

        // If we requested a range starting from a non-zero position and received a 200 rather than a
        // 206, then the server does not support partial requests. We'll need to manually skip to the
        // requested position.
        val bytesToSkip =
            if (responseCode == 200 && dataSpec.position != 0L) dataSpec.position else 0

        // Determine the length of the data to be read, after skipping.
        val isCompressed = isCompressed(connection)
        if (!isCompressed) {
            if (dataSpec.length != C.LENGTH_UNSET.toLong()) {
                bytesToRead = dataSpec.length
            } else {
                val contentLength = HttpUtil.getContentLength(
                    connection.getHeaderField(HttpHeaders.CONTENT_LENGTH),
                    connection.getHeaderField(HttpHeaders.CONTENT_RANGE)
                )
                bytesToRead =
                    if (contentLength != C.LENGTH_UNSET.toLong()) contentLength - bytesToSkip else C.LENGTH_UNSET.toLong()
            }
        } else {
            // Gzip is enabled. If the server opts to use gzip then the content length in the response
            // will be that of the compressed data, which isn't what we want. Always use the dataSpec
            // length in this case.
            bytesToRead = dataSpec.length
        }
        try {
            inputStream = connection.inputStream
            if (isCompressed) {
                inputStream = GZIPInputStream(inputStream)
            }
        } catch (e: IOException) {
            closeConnectionQuietly()
            throw HttpDataSourceException(
                e,
                dataSpec,
                PlaybackException.ERROR_CODE_IO_UNSPECIFIED,
                HttpDataSourceException.TYPE_OPEN
            )
        }
        opened = true
        transferStarted(dataSpec)
        try {
            skipFully(bytesToSkip, dataSpec)
        } catch (e: IOException) {
            closeConnectionQuietly()
            if (e is HttpDataSourceException) {
                throw e
            }
            throw HttpDataSourceException(
                e,
                dataSpec,
                PlaybackException.ERROR_CODE_IO_UNSPECIFIED,
                HttpDataSourceException.TYPE_OPEN
            )
        }
        return bytesToRead
    }

    @Throws(HttpDataSourceException::class)
    override fun read(buffer: ByteArray, offset: Int, length: Int): Int {
        try {
            return readInternal(buffer, offset, length)
        } catch (e: IOException) {
            throw HttpDataSourceException.createForIOException(
                e, Util.castNonNull(dataSpec), HttpDataSourceException.TYPE_READ
            )
        }
    }

    @Throws(HttpDataSourceException::class)
    override fun close() {
        try {
            val inputStream = inputStream
            if (inputStream != null) {
                val bytesRemaining =
                    if (bytesToRead == C.LENGTH_UNSET.toLong()) C.LENGTH_UNSET.toLong() else bytesToRead - bytesRead
                maybeTerminateInputStream(connection, bytesRemaining)
                try {
                    inputStream.close()
                } catch (e: IOException) {
                    throw HttpDataSourceException(
                        e,
                        Util.castNonNull(dataSpec),
                        PlaybackException.ERROR_CODE_IO_UNSPECIFIED,
                        HttpDataSourceException.TYPE_CLOSE
                    )
                }
            }
        } finally {
            inputStream = null
            closeConnectionQuietly()
            if (opened) {
                opened = false
                transferEnded()
            }
        }
    }

    /** Establishes a connection, following redirects to do so where permitted.  */
    @Throws(IOException::class)
    private fun makeConnection(dataSpec: DataSpec): HttpURLConnection {
        var url = URL(dataSpec.uri.toString())
        @DataSpec.HttpMethod var httpMethod = dataSpec.httpMethod
        var httpBody = dataSpec.httpBody
        val position = dataSpec.position
        val length = dataSpec.length
        val allowGzip = dataSpec.isFlagSet(DataSpec.FLAG_ALLOW_GZIP)
        if (!allowCrossProtocolRedirects && !keepPostFor302Redirects) {
            // HttpURLConnection disallows cross-protocol redirects, but otherwise performs redirection
            // automatically. This is the behavior we want, so use it.
            return makeConnection(
                url,
                httpMethod,
                httpBody,
                position,
                length,
                allowGzip,  /* followRedirects= */
                true,
                dataSpec.httpRequestHeaders
            )
        }

        // We need to handle redirects ourselves to allow cross-protocol redirects or to keep the POST
        // request method for 302.
        var redirectCount = 0
        while (redirectCount++ <= MAX_REDIRECTS) {
            val connection = makeConnection(
                url,
                httpMethod,
                httpBody,
                position,
                length,
                allowGzip,  /* followRedirects= */
                false,
                dataSpec.httpRequestHeaders
            )
            val responseCode = connection.responseCode
            val location = connection.getHeaderField("Location")
            if ((httpMethod == DataSpec.HTTP_METHOD_GET || httpMethod == DataSpec.HTTP_METHOD_HEAD)
                && (responseCode == HttpURLConnection.HTTP_MULT_CHOICE || responseCode == HttpURLConnection.HTTP_MOVED_PERM || responseCode == HttpURLConnection.HTTP_MOVED_TEMP || responseCode == HttpURLConnection.HTTP_SEE_OTHER || responseCode == HTTP_STATUS_TEMPORARY_REDIRECT || responseCode == HTTP_STATUS_PERMANENT_REDIRECT)
            ) {
                connection.disconnect()
                url = handleRedirect(url, location, dataSpec)
            } else if (httpMethod == DataSpec.HTTP_METHOD_POST
                && (responseCode == HttpURLConnection.HTTP_MULT_CHOICE || responseCode == HttpURLConnection.HTTP_MOVED_PERM || responseCode == HttpURLConnection.HTTP_MOVED_TEMP || responseCode == HttpURLConnection.HTTP_SEE_OTHER)
            ) {
                connection.disconnect()
                val shouldKeepPost =
                    keepPostFor302Redirects && responseCode == HttpURLConnection.HTTP_MOVED_TEMP
                if (!shouldKeepPost) {
                    // POST request follows the redirect and is transformed into a GET request.
                    httpMethod = DataSpec.HTTP_METHOD_GET
                    httpBody = null
                }
                url = handleRedirect(url, location, dataSpec)
            } else {
                return connection
            }
        }
        throw HttpDataSourceException(
            NoRouteToHostException("Too many redirects: $redirectCount"),
            dataSpec,
            PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_FAILED,
            HttpDataSourceException.TYPE_OPEN
        )
    }

    /**
     * Configures a connection and opens it.
     *
     * @param url The url to connect to.
     * @param httpMethod The http method.
     * @param httpBody The body data, or `null` if not required.
     * @param position The byte offset of the requested data.
     * @param length The length of the requested data, or [C.LENGTH_UNSET].
     * @param allowGzip Whether to allow the use of gzip.
     * @param followRedirects Whether to follow redirects.
     * @param requestParameters parameters (HTTP headers) to include in request.
     */
    @Throws(IOException::class)
    private fun makeConnection(
        url: URL,
        @DataSpec.HttpMethod httpMethod: Int,
        httpBody: ByteArray?,
        position: Long,
        length: Long,
        allowGzip: Boolean,
        followRedirects: Boolean,
        requestParameters: Map<String, String>
    ): HttpURLConnection {
        val connection = openConnection(url)
        connection.connectTimeout = connectTimeoutMillis
        connection.readTimeout = readTimeoutMillis
        val requestHeaders: MutableMap<String, String> = HashMap()
        if (defaultRequestProperties != null) {
            requestHeaders.putAll(defaultRequestProperties.snapshot)
        }
        requestHeaders.putAll(requestProperties.snapshot)
        requestHeaders.putAll(requestParameters)
        for (property: Map.Entry<String, String> in requestHeaders.entries) {
            connection.setRequestProperty(property.key, property.value)
        }
        val rangeHeader = HttpUtil.buildRangeRequestHeader(position, length)
        if (rangeHeader != null) {
            connection.setRequestProperty(HttpHeaders.RANGE, rangeHeader)
        }
        if (userAgent != null) {
            connection.setRequestProperty(HttpHeaders.USER_AGENT, userAgent)
        }
        connection.setRequestProperty(
            HttpHeaders.ACCEPT_ENCODING,
            if (allowGzip) "gzip" else "identity"
        )
        connection.instanceFollowRedirects = followRedirects
        connection.doOutput = httpBody != null
        connection.requestMethod = DataSpec.getStringForHttpMethod(httpMethod)
        if (httpBody != null) {
            connection.setFixedLengthStreamingMode(httpBody.size)
            connection.connect()
            val os = connection.outputStream
            os.write(httpBody)
            os.close()
        } else {
            connection.connect()
        }
        return connection
    }

    /** Creates an [HttpURLConnection] that is connected with the `url`.  */
    @VisibleForTesting
    @Throws(IOException::class)
    fun  /* package */openConnection(url: URL): HttpURLConnection {
        return url.openConnection() as HttpURLConnection
    }

    /**
     * Handles a redirect.
     *
     * @param originalUrl The original URL.
     * @param location The Location header in the response. May be `null`.
     * @param dataSpec The [DataSpec].
     * @return The next URL.
     * @throws HttpDataSourceException If redirection isn't possible.
     */
    @Throws(HttpDataSourceException::class)
    private fun handleRedirect(originalUrl: URL, location: String?, dataSpec: DataSpec): URL {
        if (location == null) {
            throw HttpDataSourceException(
                "Null location redirect",
                dataSpec,
                PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_FAILED,
                HttpDataSourceException.TYPE_OPEN
            )
        }
        // Form the new url.
        val url: URL
        try {
            url = URL(originalUrl, location)
        } catch (e: MalformedURLException) {
            throw HttpDataSourceException(
                e,
                dataSpec,
                PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_FAILED,
                HttpDataSourceException.TYPE_OPEN
            )
        }

        // Check that the protocol of the new url is supported.
        val protocol = url.protocol
        if ("https" != protocol && "http" != protocol) {
            throw HttpDataSourceException(
                "Unsupported protocol redirect: $protocol",
                dataSpec,
                PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_FAILED,
                HttpDataSourceException.TYPE_OPEN
            )
        }
        if (!allowCrossProtocolRedirects && protocol != originalUrl.protocol) {
            throw HttpDataSourceException(
                "Disallowed cross-protocol redirect ("
                        + originalUrl.protocol
                        + " to "
                        + protocol
                        + ")",
                dataSpec,
                PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_FAILED,
                HttpDataSourceException.TYPE_OPEN
            )
        }
        return url
    }

    /**
     * Attempts to skip the specified number of bytes in full.
     *
     * @param bytesToSkip The number of bytes to skip.
     * @param dataSpec The [DataSpec].
     * @throws IOException If the thread is interrupted during the operation, or if the data ended
     * before skipping the specified number of bytes.
     */
    @Throws(IOException::class)
    private fun skipFully(bytesToSkip: Long, dataSpec: DataSpec) {
        var bytesToSkip = bytesToSkip
        if (bytesToSkip == 0L) {
            return
        }
        val skipBuffer = ByteArray(4096)
        while (bytesToSkip > 0) {
            val readLength = Math.min(bytesToSkip, skipBuffer.size.toLong()).toInt()
            val read = Util.castNonNull(inputStream).read(skipBuffer, 0, readLength)
            if (Thread.currentThread().isInterrupted) {
                throw HttpDataSourceException(
                    InterruptedIOException(),
                    dataSpec,
                    PlaybackException.ERROR_CODE_IO_UNSPECIFIED,
                    HttpDataSourceException.TYPE_OPEN
                )
            }
            if (read == -1) {
                throw HttpDataSourceException(
                    dataSpec,
                    PlaybackException.ERROR_CODE_IO_READ_POSITION_OUT_OF_RANGE,
                    HttpDataSourceException.TYPE_OPEN
                )
            }
            bytesToSkip -= read.toLong()
            bytesTransferred(read)
        }
    }

    /**
     * Reads up to `length` bytes of data and stores them into `buffer`, starting at index
     * `offset`.
     *
     *
     * This method blocks until at least one byte of data can be read, the end of the opened range
     * is detected, or an exception is thrown.
     *
     * @param buffer The buffer into which the read data should be stored.
     * @param offset The start offset into `buffer` at which data should be written.
     * @param readLength The maximum number of bytes to read.
     * @return The number of bytes read, or [C.RESULT_END_OF_INPUT] if the end of the opened
     * range is reached.
     * @throws IOException If an error occurs reading from the source.
     */
    @Throws(IOException::class)
    private fun readInternal(buffer: ByteArray, offset: Int, readLength: Int): Int {
        var readLength = readLength
        if (readLength == 0) {
            return 0
        }
        if (bytesToRead != C.LENGTH_UNSET.toLong()) {
            val bytesRemaining = bytesToRead - bytesRead
            if (bytesRemaining == 0L) {
                return C.RESULT_END_OF_INPUT
            }
            readLength = Math.min(readLength.toLong(), bytesRemaining).toInt()
        }
        val read = Util.castNonNull(inputStream).read(buffer, offset, readLength)
        if (read == -1) {
            return C.RESULT_END_OF_INPUT
        }
        bytesRead += read.toLong()
        bytesTransferred(read)
        return read
    }

    /** Closes the current connection quietly, if there is one.  */
    private fun closeConnectionQuietly() {
        if (connection != null) {
            try {
                connection!!.disconnect()
            } catch (e: Exception) {
                Log.e(TAG, "Unexpected error while disconnecting", e)
            }
            connection = null
        }
    }

    companion object {
        /** The default connection timeout, in milliseconds.  */
        val DEFAULT_CONNECT_TIMEOUT_MILLIS = 8 * 1000

        /** The default read timeout, in milliseconds.  */
        val DEFAULT_READ_TIMEOUT_MILLIS = 8 * 1000
        private val TAG = "DefaultHttpDataSource"
        private val MAX_REDIRECTS = 20 // Same limit as okhttp.
        private val HTTP_STATUS_TEMPORARY_REDIRECT = 307
        private val HTTP_STATUS_PERMANENT_REDIRECT = 308
        private val MAX_BYTES_TO_DRAIN: Long = 2048

        /**
         * On platform API levels 19 and 20, okhttp's implementation of [InputStream.close] can
         * block for a long time if the stream has a lot of data remaining. Call this method before
         * closing the input stream to make a best effort to cause the input stream to encounter an
         * unexpected end of input, working around this issue. On other platform API levels, the method
         * does nothing.
         *
         * @param connection The connection whose [InputStream] should be terminated.
         * @param bytesRemaining The number of bytes remaining to be read from the input stream if its
         * length is known. [C.LENGTH_UNSET] otherwise.
         */
        private fun maybeTerminateInputStream(
            connection: HttpURLConnection?, bytesRemaining: Long
        ) {
            if ((connection == null) || (Util.SDK_INT < 19) || (Util.SDK_INT > 20)) {
                return
            }
            try {
                val inputStream = connection.inputStream
                if (bytesRemaining == C.LENGTH_UNSET.toLong()) {
                    // If the input stream has already ended, do nothing. The socket may be re-used.
                    if (inputStream.read() == -1) {
                        return
                    }
                } else if (bytesRemaining <= MAX_BYTES_TO_DRAIN) {
                    // There isn't much data left. Prefer to allow it to drain, which may allow the socket to be
                    // re-used.
                    return
                }
                val className = inputStream.javaClass.name
                if ((("com.android.okhttp.internal.http.HttpTransport\$ChunkedInputStream" == className) || ("com.android.okhttp.internal.http.HttpTransport\$FixedLengthInputStream"
                            == className))
                ) {
                    val superclass: Class<*> = inputStream.javaClass.superclass
                    val unexpectedEndOfInput = Assertions.checkNotNull(superclass)
                        .getDeclaredMethod("unexpectedEndOfInput")
                    unexpectedEndOfInput.isAccessible = true
                    unexpectedEndOfInput.invoke(inputStream)
                }
            } catch (e: Exception) {
                // If an IOException then the connection didn't ever have an input stream, or it was closed
                // already. If another type of exception then something went wrong, most likely the device
                // isn't using okhttp.
            }
        }

        private fun isCompressed(connection: HttpURLConnection?): Boolean {
            val contentEncoding = connection!!.getHeaderField("Content-Encoding")
            return "gzip".equals(contentEncoding, ignoreCase = true)
        }
    }
}