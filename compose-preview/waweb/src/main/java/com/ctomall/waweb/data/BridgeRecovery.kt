package com.ctomall.waweb.data

/**
 * Errors from the native connect_client that mean the runtime must be
 * reinitialized (initClient) before a fresh QR can be requested. In particular
 * `terminal_stop` is set after a server verdict (LoggedOut / TemporaryBan /
 * ClientOutdated / non-reconnectable ConnectFailure) and is reset only by init.
 */
internal fun isTerminalBridgeConnectError(message: String): Boolean =
    message.contains("session halted", ignoreCase = true) ||
        message.contains("runner exited", ignoreCase = true) ||
        message.contains("not initialized", ignoreCase = true)
