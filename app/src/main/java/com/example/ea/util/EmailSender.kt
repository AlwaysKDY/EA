package com.example.ea.util

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Properties
import javax.mail.Authenticator
import javax.mail.Message
import javax.mail.PasswordAuthentication
import javax.mail.Session
import javax.mail.Transport
import javax.mail.internet.InternetAddress
import javax.mail.internet.MimeMessage

object EmailSender {
    private const val senderEmail = "2711009113@qq.com"
    private const val authCode = "whmobnweqfljdcfc" // QQ邮箱开启SMTP后获取

    suspend fun sendCode(receiver: String, code: String): Boolean = withContext(Dispatchers.IO) {
        return@withContext try {
            val props = Properties()
            props["mail.smtp.auth"] = "true"
            props["mail.smtp.host"] = "smtp.qq.com"
            props["mail.smtp.port"] = "465"
            props["mail.smtp.socketFactory.class"] = "javax.net.ssl.SSLSocketFactory"

            val session = Session.getInstance(props, object : Authenticator() {
                override fun getPasswordAuthentication(): PasswordAuthentication {
                    return PasswordAuthentication(senderEmail, authCode)
                }
            })

            val msg = MimeMessage(session)
            msg.setFrom(InternetAddress(senderEmail))
            msg.setRecipient(Message.RecipientType.TO, InternetAddress(receiver))
            msg.subject = "【电解质分析仪】验证码"
            msg.setText("您的验证码为：$code，有效期3分钟")

            Transport.send(msg)
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
}
