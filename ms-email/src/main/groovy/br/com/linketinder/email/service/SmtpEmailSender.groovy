package br.com.linketinder.email.service

import io.micronaut.context.annotation.Value
import jakarta.inject.Singleton
import jakarta.mail.Authenticator
import jakarta.mail.Message
import jakarta.mail.PasswordAuthentication
import jakarta.mail.Session
import jakarta.mail.Transport
import jakarta.mail.internet.InternetAddress
import jakarta.mail.internet.MimeMessage
import org.slf4j.Logger
import org.slf4j.LoggerFactory

@Singleton
class SmtpEmailSender implements EmailSender {

    private static final Logger LOG = LoggerFactory.getLogger(SmtpEmailSender)

    private final String host
    private final int port
    private final String from
    private final String username
    private final String password
    private final boolean auth
    private final boolean starttls

    SmtpEmailSender(
            @Value('${mail.host:localhost}') String host,
            @Value('${mail.port:1025}') int port,
            @Value('${mail.from:no-reply@linketinder.com}') String from,
            @Value('${mail.username:}') String username,
            @Value('${mail.password:}') String password,
            @Value('${mail.auth:false}') boolean auth,
            @Value('${mail.starttls:false}') boolean starttls
    ) {
        this.host = host
        this.port = port
        this.from = from
        this.username = username
        this.password = password
        this.auth = auth
        this.starttls = starttls
    }

    @Override
    void enviar(String destinatario, String assunto, String corpo) {
        Properties props = new Properties()
        props.put("mail.smtp.host", host)
        props.put("mail.smtp.port", String.valueOf(port))
        props.put("mail.smtp.auth", String.valueOf(auth))
        props.put("mail.smtp.starttls.enable", String.valueOf(starttls))

        Session session = (auth && username)
                ? Session.getInstance(props, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(username, password)
            }
        })
                : Session.getInstance(props)

        MimeMessage message = new MimeMessage(session)
        message.setFrom(new InternetAddress(from))
        message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(destinatario))
        message.setSubject(assunto, "UTF-8")
        message.setText(corpo, "UTF-8")

        Transport.send(message)
        LOG.info("E-mail enviado para {} via {}:{}", destinatario, host, port)
    }
}
