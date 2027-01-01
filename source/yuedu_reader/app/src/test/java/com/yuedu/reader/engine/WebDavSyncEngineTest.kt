package com.yuedu.reader.engine

import com.yuedu.reader.R
import kotlinx.coroutines.runBlocking
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class WebDavSyncEngineTest {
    private lateinit var server: MockWebServer
    private lateinit var engine: WebDavSyncEngine

    @Before
    fun setUp() {
        server = MockWebServer()
        server.start()
        engine = WebDavSyncEngine(requireHttps = false)
    }

    @After
    fun tearDown() {
        server.shutdown()
    }

    @Test
    fun testWebDavAccepts207MultiStatus() = runBlocking {
        server.enqueue(
            MockResponse()
                .setResponseCode(207)
                .setBody("<multistatus xmlns=\"DAV:\"/>")
        )
        val url = server.url("/dav").toString()
        val result = engine.testWebDav(url, "alice", "secret")
        assertTrue(result.isSuccess)
    }

    @Test
    fun testWebDavMaps401ToInvalidCredentials() = runBlocking {
        server.enqueue(MockResponse().setResponseCode(401))
        val url = server.url("/dav").toString()
        val result = engine.testWebDav(url, "alice", "wrong")
        assertTrue(result.isFailure)
        val err = result.exceptionOrNull() as? LocalizedEngineException
        assertEquals(R.string.error_credentials_invalid, err?.messageRes)
    }

    @Test
    fun testWebDavMaps404ToInvalidPath() = runBlocking {
        server.enqueue(MockResponse().setResponseCode(404))
        val url = server.url("/missing").toString()
        val result = engine.testWebDav(url, "alice", "secret")
        assertTrue(result.isFailure)
        val err = result.exceptionOrNull() as? LocalizedEngineException
        assertEquals(R.string.error_webdav_path_invalid, err?.messageRes)
    }

    @Test
    fun testWebDavFollows301RedirectTo207() = runBlocking {
        val targetUrl = server.url("/dav/").toString()
        server.enqueue(
            MockResponse()
                .setResponseCode(301)
                .setHeader("Location", targetUrl)
        )
        server.enqueue(
            MockResponse()
                .setResponseCode(207)
                .setBody("<multistatus xmlns=\"DAV:\"/>")
        )
        val url = server.url("/dav").toString()
        val result = engine.testWebDav(url, "alice", "secret")
        assertTrue(result.isSuccess)
        assertEquals(2, server.requestCount)
    }

    @Test
    fun syncSnapshotOmitsWeakEtagFromIfMatch() = runBlocking {
        // MKCOL yuedu, MKCOL yuedu/books
        server.enqueue(MockResponse().setResponseCode(201))
        server.enqueue(MockResponse().setResponseCode(201))
        // GET returns weak ETag W/"weak-1"
        server.enqueue(
            MockResponse()
                .setResponseCode(200)
                .setHeader("ETag", "W/\"weak-1\"")
                .setBody("{\"schemaVersion\":3,\"updatedAt\":100,\"books\":[],\"notes\":[]}")
        )
        // PUT succeeds
        server.enqueue(
            MockResponse()
                .setResponseCode(200)
                .setHeader("ETag", "W/\"weak-2\"")
        )
        val cfg = WebDavConfig(server.url("/dav").toString(), "alice", "secret")
        val res = engine.syncSnapshot(cfg, SyncSnapshot(), knownEtag = "W/\"old\"", conflictTag = "【冲突保留】")
        assertTrue(res is WebDavSyncResult.Success)
        // Drain MKCOL + GET + PUT and inspect PUT headers
        repeat(3) { server.takeRequest() }
        val putReq = server.takeRequest()
        assertEquals("PUT", putReq.method)
        assertEquals(null, putReq.getHeader("If-Match"))
    }

    @Test
    fun syncSnapshotDoesNotSendStaleEtagWhenRemoteIs404() = runBlocking {
        server.enqueue(MockResponse().setResponseCode(201))
        server.enqueue(MockResponse().setResponseCode(201))
        server.enqueue(MockResponse().setResponseCode(404))
        server.enqueue(MockResponse().setResponseCode(201).setHeader("ETag", "\"new-1\""))

        val cfg = WebDavConfig(server.url("/dav").toString(), "alice", "secret")
        val res = engine.syncSnapshot(cfg, SyncSnapshot(), knownEtag = "\"stale-etag\"", conflictTag = "【冲突保留】")
        assertTrue(res is WebDavSyncResult.Success)
        repeat(3) { server.takeRequest() }
        val putReq = server.takeRequest()
        assertEquals("PUT", putReq.method)
        assertEquals(null, putReq.getHeader("If-Match"))
        assertEquals("*", putReq.getHeader("If-None-Match"))
    }

    @Test
    fun syncSnapshotFallsBackWithoutIfMatchWhenSameEtagReturns412() = runBlocking {
        server.enqueue(MockResponse().setResponseCode(201))
        server.enqueue(MockResponse().setResponseCode(201))
        // Attempt 1: GET returns "v1", PUT with If-Match: "v1" returns 412
        server.enqueue(
            MockResponse().setResponseCode(200).setHeader("ETag", "\"v1\"")
                .setBody("{\"schemaVersion\":3,\"updatedAt\":100,\"books\":[],\"notes\":[]}")
        )
        server.enqueue(MockResponse().setResponseCode(412))
        // Attempt 2: GET still returns exact same "v1" -> backup PUT + fallback PUT without If-Match -> 200
        server.enqueue(
            MockResponse().setResponseCode(200).setHeader("ETag", "\"v1\"")
                .setBody("{\"schemaVersion\":3,\"updatedAt\":100,\"books\":[],\"notes\":[]}")
        )
        server.enqueue(MockResponse().setResponseCode(201)) // remote backup snapshot before fallback
        server.enqueue(MockResponse().setResponseCode(200).setHeader("ETag", "\"v2\""))

        val cfg = WebDavConfig(server.url("/dav").toString(), "alice", "secret")
        val res = engine.syncSnapshot(cfg, SyncSnapshot(), knownEtag = "\"v1\"", conflictTag = "【冲突保留】")
        assertTrue(res is WebDavSyncResult.Success)
    }

    @Test
    fun snapshotJsonRoundTripsProgressUpdatedAt() {
        val snap = SyncSnapshot(
            books = listOf(
                SyncBookItem(
                    id = "sha-p1",
                    sha256 = "sha-p1",
                    title = "进度测试书",
                    author = "作者",
                    description = "",
                    sizeText = "1MB",
                    remoteFileName = "sha-p1.epub",
                    progressPct = 37,
                    status = com.yuedu.reader.data.BookReadingStatus.IN_PROGRESS,
                    locator = null,
                    updatedAt = 5000L,
                    addedAt = 1000L,
                    progressUpdatedAt = 3200L
                )
            )
        )
        val json = WebDavSyncEngine.serializeSnapshot(snap)
        val parsed = WebDavSyncEngine.deserializeSnapshot(json)
        assertEquals(3200L, parsed.books.first().progressUpdatedAt)
    }
}
