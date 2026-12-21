package com.example.modtemplate.command

interface CommandSenderAdapter {
	fun isConsole(): Boolean

	fun hasPermission(node: String, opLevel: Int): Boolean

	fun sendMessage(message: String)

	fun sendClickableUrl(text: String, url: String)

	fun sendCopyableText(text: String, copyValue: String)
}
