package com.danielfn.yarrand

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ServerUrlMatcherTest {

    // --- isInternal: internal (true) ---

    @Test
    fun sameOriginIsInternal() {
        assertTrue(ServerUrlMatcher.isInternal("http://host:7070/", "http://host:7070"))
    }

    @Test
    fun subpathIsInternal() {
        assertTrue(ServerUrlMatcher.isInternal("http://host:7070/api/status", "http://host:7070"))
    }

    @Test
    fun explicitHttps443EqualsDefault443() {
        assertTrue(ServerUrlMatcher.isInternal("https://feeds.example.com:443/a", "https://feeds.example.com"))
    }

    @Test
    fun explicitHttp80EqualsDefault80() {
        assertTrue(ServerUrlMatcher.isInternal("http://feeds.example.com:80/a", "http://feeds.example.com"))
    }

    @Test
    fun hostIsCaseInsensitive() {
        assertTrue(ServerUrlMatcher.isInternal("http://Feeds.Example.COM:8080/x", "http://feeds.example.com:8080"))
    }

    @Test
    fun ipv6LiteralIsInternal() {
        assertTrue(ServerUrlMatcher.isInternal("http://[::1]:7070/x", "http://[::1]:7070"))
    }

    // --- isInternal: external (false) ---

    @Test
    fun suffixTrickHostIsNotInternal() {
        // The classic prefix-attack the old startsWith() matcher allowed.
        assertFalse(ServerUrlMatcher.isInternal("http://host:7070.evil.com", "http://host:7070"))
    }

    @Test
    fun differentHostIsNotInternal() {
        assertFalse(ServerUrlMatcher.isInternal("http://evilhost:7070/x", "http://host:7070"))
    }

    @Test
    fun httpVsHttpsIsNotInternal() {
        assertFalse(ServerUrlMatcher.isInternal("http://feeds.example.com/a", "https://feeds.example.com"))
    }

    @Test
    fun differentPortIsNotInternal() {
        assertFalse(ServerUrlMatcher.isInternal("http://host:7071/x", "http://host:7070"))
    }

    @Test
    fun javascriptSchemeIsNotInternal() {
        assertFalse(ServerUrlMatcher.isInternal("javascript:alert(1)", "http://host:7070"))
    }

    @Test
    fun fileSchemeIsNotInternal() {
        assertFalse(ServerUrlMatcher.isInternal("file:///etc/passwd", "http://host:7070"))
    }

    @Test
    fun blankUrlIsNotInternal() {
        assertFalse(ServerUrlMatcher.isInternal("", "http://host:7070"))
    }

    @Test
    fun underscoreHostIsNotInternal() {
        // URI.host is null for hosts with underscores, so it can never match.
        assertFalse(ServerUrlMatcher.isInternal("http://my_host:7070/x", "http://my_host:7070"))
    }

    // --- isValid ---

    @Test
    fun bareSchemeIsInvalid() {
        assertFalse(ServerUrlMatcher.isValid("http://"))
    }

    @Test
    fun plainHttpsUrlIsValid() {
        assertTrue(ServerUrlMatcher.isValid("https://feeds.example.com"))
    }

    @Test
    fun whitespaceIsTrimmed() {
        assertTrue(ServerUrlMatcher.isValid("  https://feeds.example.com  "))
    }
}
